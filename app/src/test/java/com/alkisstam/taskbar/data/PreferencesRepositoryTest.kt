package com.alkisstam.taskbar.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class PreferencesRepositoryTest {

    @Test
    fun `pinned apps JSON round-trip`() {
        val pkgs = listOf("com.a", "com.b", "com.c")
        assertEquals(pkgs, PreferencesRepository.deserializePinnedApps(PreferencesRepository.serializePinnedApps(pkgs)))
    }

    @Test
    fun `pinned apps legacy delimiter format migrates`() {
        assertEquals(listOf("com.a", "com.b"), PreferencesRepository.deserializePinnedApps("com.a||com.b"))
    }

    @Test
    fun `string list round-trip`() {
        val ids = listOf("torch", "ringer", "share")
        assertEquals(ids, PreferencesRepository.deserializeStringList(PreferencesRepository.serializeStringList(ids)))
    }

    @Test
    fun `corrupt string list yields empty`() {
        assertEquals(emptyList<String>(), PreferencesRepository.deserializeStringList("garbage"))
    }

    @Test
    fun `app groups JSON round-trip`() {
        val groups = listOf(
            AppGroup("g1", "Social", "social", listOf("com.a", "com.b")),
            AppGroup("g2", "Empty", "folder", emptyList(), hideIcon = true)
        )
        assertEquals(groups, PreferencesRepository.deserializeAppGroups(PreferencesRepository.serializeAppGroups(groups)))
    }

    @Test
    fun `one malformed app group is skipped, the rest are kept`() {
        val good = PreferencesRepository.serializeAppGroups(listOf(AppGroup("g1", "Social", "social", listOf("com.a"))))
        val mixed = good.dropLast(1) + ",{\"id\":\"g2\"}]"
        assertEquals(listOf("g1"), PreferencesRepository.deserializeAppGroups(mixed).map { it.id })
    }

    @Test
    fun `corrupt app groups yields empty`() {
        assertEquals(emptyList<AppGroup>(), PreferencesRepository.deserializeAppGroups("garbage"))
    }

    private fun fullBackup() = JSONObject().apply {
        put("pinned_apps", "[\"com.a\",\"com.b\"]")
        put("theme_mode", "DARK")
        put("pill_swipe_up_action", "SHOW_DOCK")
        put("pill_swipe_down_action", "POWER_MENU")
        put("pill_double_tap_action", "DISABLED")
        put("pill_hold_drag_action", "VOLUME")
        put("pill_width", 12.5)
        put("pill_height", 80.5)
        put("pill_alpha", 0.75)
        put("pill_position_y", 6.5)
        put("pill_position_x_pct", 30.5)
        put("pill_edge_position", "BOTH")
        put("pill_side_position_pct", 40.5)
        put("taskbar_position_y", 10.5)
        put("taskbar_height_dp", 64.5)
        put("taskbar_control_labels", true)
        put("taskbar_keep_expanded", true)
        put("pinned_icon_size_dp", 44.5)
        put("pinned_icon_padding_dp", 6.5)
        put("quick_control_size_dp", 40.5)
        put("taskbar_corner_radius_dp", 20.5)
        put("taskbar_dock_padding", "LARGE")
        put("taskbar_app_menu_side", "RIGHT")
        put("taskbar_icon_shape", "SQUIRCLE")
        put("hidden_apps", "[\"com.hidden\"]")
        put("surface_tint_color", "4282664004")
        put("pill_color", "4280391411")
        put("auto_hide_fullscreen", true)
        put("auto_hide_landscape", true)
        put("dock_always_visible", true)
        put("pin_dock_control_enabled", true)
        put("disable_on_lockscreen", true)
        put("quick_controls_enabled", true)
        put("quick_settings_panel_enabled", true)
        put("controls_order", "[\"torch\",\"dnd\"]")
        put("controls_disabled_ids", "[\"qr\"]")
        put("music_panel_enabled", true)
        put("always_show_music_panel", true)
        put("music_icon_hidden", true)
        put("quick_controls_icon_hidden", true)
        put("quick_controls_panel_icon_hidden", true)
        put("floating_windows_on_tap", true)
        put("floating_on_tap_dock", false)
        put("haptic_feedback", true)
        put("panel_outline_enabled", true)
        put("app_grid_columns", 5)
        put("app_grid_icon_size", 64.0)
        put("pill_trigger_area", 24.5)
        put("pill_swipe_threshold", 12.5)
        put("pill_restrict_trigger", true)
        put("fuzzy_search_enabled", true)
        put("show_recent_apps", true)
        put("show_recent_apps_row", true)
        put("translucent_mode", true)
        put("translucent_alpha", 0.5)
        put("grain_alpha", 0.125)
        put("blur_radius_dp", 24.5)
        put("blur_tint", true)
        put("icons_pill_auto_hide", true)
        put("blur_tint_alpha", 0.25)
        put("icon_pack_package", "com.iconpack")
        put("app_language_tag", "el")
        put("app_sort_order", "USAGE")
        put("app_groups", PreferencesRepository.serializeAppGroups(listOf(AppGroup("g1", "Tools", "tools", listOf("com.a")))))
    }

    private fun assertSameJson(expected: JSONObject, actual: JSONObject) {
        assertEquals(expected.keys().asSequence().toSet(), actual.keys().asSequence().toSet())
        expected.keys().forEach { key ->
            assertEquals(key, expected.get(key).toString(), actual.get(key).toString())
        }
    }

    @Test
    fun `backup round-trip restores every setting`() {
        val backup = fullBackup()
        val prefs = mutablePreferencesOf()
        PreferencesRepository.importPrefs(prefs, backup)
        assertSameJson(backup, PreferencesRepository.exportPrefs(prefs))
    }

    @Test
    fun `restored values are clamped to slider ranges and non-finite ones skipped`() {
        val prefs = mutablePreferencesOf()
        PreferencesRepository.importPrefs(prefs, JSONObject()
            .put("pill_alpha", 5.0)
            .put("pinned_icon_size_dp", 1000.0)
            .put("blur_radius_dp", -3.0)
            .put("app_grid_columns", 40)
            .put("taskbar_height_dp", "NaN"))
        val out = PreferencesRepository.exportPrefs(prefs)
        assertEquals(1.0, out.getDouble("pill_alpha"), 0.0)
        assertEquals(120.0, out.getDouble("pinned_icon_size_dp"), 0.0)
        assertEquals(0.0, out.getDouble("blur_radius_dp"), 0.0)
        assertEquals(6, out.getInt("app_grid_columns"))
        assertEquals(false, out.has("taskbar_height_dp"))
    }

    @Test
    fun `partial backup only overwrites present settings`() {
        val prefs = mutablePreferencesOf()
        PreferencesRepository.importPrefs(prefs, fullBackup())
        PreferencesRepository.importPrefs(prefs, JSONObject().put("theme_mode", "LIGHT").put("app_grid_columns", 3))
        val expected = fullBackup().put("theme_mode", "LIGHT").put("app_grid_columns", 3)
        assertSameJson(expected, PreferencesRepository.exportPrefs(prefs))
    }

    @Test
    fun `backup from before the dock switch gives the dock the old floating-on-tap value`() {
        val prefs = mutablePreferencesOf()
        PreferencesRepository.importPrefs(prefs, JSONObject().put("floating_windows_on_tap", true))
        val exported = PreferencesRepository.exportPrefs(prefs)
        assertEquals(true, exported.getBoolean("floating_on_tap_dock"))
        assertEquals(true, exported.getBoolean("floating_windows_on_tap"))
    }

    @Test
    fun `old backup with overlay state does not change it`() {
        val prefs = mutablePreferencesOf()
        PreferencesRepository.importPrefs(prefs, JSONObject().put("overlay_enabled", false))
        assertEquals(0, PreferencesRepository.exportPrefs(prefs).length())
        assertEquals(0, prefs.asMap().size)
    }

    @Test
    fun `empty prefs export empty backup`() {
        assertEquals(0, PreferencesRepository.exportPrefs(mutablePreferencesOf()).length())
    }

    @Test
    fun `reset keeps the saved caffeine timeout and clears other settings`() {
        val caffeine = intPreferencesKey("caffeine_original_timeout")
        val theme = stringPreferencesKey("theme_mode")
        val prefs = mutablePreferencesOf(caffeine to 30_000, theme to "DARK")
        PreferencesRepository.resetPrefs(prefs)
        assertEquals(30_000, prefs[caffeine])
        assertEquals(null, prefs[theme])
    }

    private val tutorialPending = booleanPreferencesKey("tutorial_pending")

    @Test
    fun `finishing onboarding queues the tutorial and starts the dock closed`() {
        val prefs = mutablePreferencesOf()
        PreferencesRepository.finishOnboarding(prefs)
        assertEquals(true, prefs[booleanPreferencesKey("onboarding_complete")])
        assertEquals(true, prefs[tutorialPending])
        assertEquals(false, prefs[booleanPreferencesKey("taskbar_visible")])
    }

    @Test
    fun `tutorial state stays out of backup and restore`() {
        val prefs = mutablePreferencesOf(tutorialPending to true)
        assertEquals(0, PreferencesRepository.exportPrefs(prefs).length())
        PreferencesRepository.importPrefs(prefs, JSONObject().put("tutorial_pending", false))
        assertEquals(true, prefs[tutorialPending])
    }

    @Test
    fun `reset never brings the tutorial back but keeps one not seen yet`() {
        listOf(null to null, false to null, true to true).forEach { (before, after) ->
            val prefs = mutablePreferencesOf()
            before?.let { prefs[tutorialPending] = it }
            PreferencesRepository.resetPrefs(prefs)
            assertEquals(after, prefs[tutorialPending])
        }
    }

    @Test
    fun `unknown gesture names map to null and the default pill edge is right`() {
        assertEquals(null, "BOGUS".toGestureActionOrNull())
        assertEquals(null, (null as String?).toGestureActionOrNull())
        assertEquals(GestureAction.POWER_MENU, "POWER_MENU".toGestureActionOrNull())
        assertEquals(PillEdgePosition.RIGHT, PillSettings().edgePosition)
    }
}
