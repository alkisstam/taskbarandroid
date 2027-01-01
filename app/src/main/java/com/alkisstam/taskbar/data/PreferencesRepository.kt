package com.alkisstam.taskbar.data

import com.alkisstam.taskbar.R
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.emptyPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "taskbar_prefs",
    // Without this an unreadable file makes every later write throw, crashing the app on each save.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

// Light/dark preset pairs matched by index: in SYSTEM theme mode the dock swaps
// a selected preset for its counterpart when the device theme flips.
val LIGHT_TINT_PRESETS: List<Pair<Int, Long>> = listOf(
    R.string.color_auto to 0L,
    R.string.color_cream to 0xFFFFF8E7,
    R.string.color_sand to 0xFFFFF3E0,
    R.string.color_blush to 0xFFFFE4E1,
    R.string.color_sky to 0xFFE3F2FD,
    R.string.color_mint to 0xFFE8F5E9,
    R.string.color_lavender to 0xFFF3E5F5,
    R.string.color_pearl to 0xFFECEFF1
)

val DARK_TINT_PRESETS: List<Pair<Int, Long>> = listOf(
    R.string.color_auto to 0L,
    R.string.color_midnight to 0xFF1A1A2E,
    R.string.color_navy to 0xFF16213E,
    R.string.color_deep_purple to 0xFF2D1B69,
    R.string.color_slate to 0xFF2D3748,
    R.string.color_charcoal to 0xFF36454F,
    R.string.color_forest to 0xFF1B3A2F,
    R.string.color_espresso to 0xFF2C221B
)

// 0 = theme default (onBackground).
val PILL_COLOR_PRESETS: List<Pair<Int, Long>> = listOf(
    R.string.pill_icon_shape_default to 0L,
    R.string.color_white to 0xFFFFFFFF,
    R.string.color_black to 0xFF000000,
    R.string.color_blue to 0xFF2196F3,
    R.string.color_green to 0xFF4CAF50,
    R.string.color_orange to 0xFFFF9800,
    R.string.color_pink to 0xFFE91E63
)

enum class GestureAction {
    SHOW_DOCK, SHOW_NOTIFICATIONS, SHOW_QUICK_SETTINGS, POWER_MENU, DISABLED,
    TAKE_SCREENSHOT, TOGGLE_FLASHLIGHT, LOCK_SCREEN, SHOW_APP_MENU, SHOW_SEARCH
}

internal fun String?.toGestureActionOrNull() = GestureAction.entries.firstOrNull { it.name == this }

private fun String?.toGestureAction() = toGestureActionOrNull() ?: GestureAction.SHOW_DOCK

enum class PillHoldDragAction { DISABLED, BRIGHTNESS, VOLUME }

private fun String?.toPillHoldDragAction() = when (this) {
    "BRIGHTNESS" -> PillHoldDragAction.BRIGHTNESS
    "VOLUME"     -> PillHoldDragAction.VOLUME
    else         -> PillHoldDragAction.DISABLED
}

enum class PillEdgePosition { BOTTOM, LEFT, RIGHT, BOTH }

enum class DockPadding { DEFAULT, SMALL, LARGE }

enum class AppMenuButtonSide { LEFT, RIGHT }

enum class IconShape { DEFAULT, SQUARE, SQUIRCLE, CIRCLE, COOKIE, CLOVER, PEBBLE, ARROW, PIXEL_CIRCLE, SUNNY }

enum class AppSortOrder { NAME, INSTALL_TIME, USAGE }

val DockPadding.bottomGapDp: Float
    get() = when (this) {
        DockPadding.DEFAULT -> 20f
        DockPadding.SMALL -> 28f
        DockPadding.LARGE -> 40f
    }

val DockPadding.widthFraction: Float
    get() = when (this) {
        DockPadding.DEFAULT -> 0.98f
        DockPadding.SMALL -> 0.94f
        DockPadding.LARGE -> 0.88f
    }

private fun String?.toPillEdgePosition() = when (this) {
    "LEFT"   -> PillEdgePosition.LEFT
    "RIGHT"  -> PillEdgePosition.RIGHT
    "BOTH"   -> PillEdgePosition.BOTH
    "BOTTOM" -> PillEdgePosition.BOTTOM
    else     -> PillEdgePosition.RIGHT
}

private fun String?.toIconShape() = when (this) {
    "SQUARE"   -> IconShape.SQUARE
    "SQUIRCLE" -> IconShape.SQUIRCLE
    "CIRCLE"   -> IconShape.CIRCLE
    "COOKIE"   -> IconShape.COOKIE
    "CLOVER"   -> IconShape.CLOVER
    "PEBBLE"   -> IconShape.PEBBLE
    "ARROW"    -> IconShape.ARROW
    "PIXEL_CIRCLE" -> IconShape.PIXEL_CIRCLE
    "SUNNY"    -> IconShape.SUNNY
    else       -> IconShape.DEFAULT
}

data class TaskbarSettings(
    val positionYDp: Float = 20f,
    val heightDp: Float = 60f,
    val showControlLabels: Boolean = false,
    val keepDockExpanded: Boolean = false,
    val pinnedIconSizeDp: Float = 42f,
    val pinnedIconPaddingDp: Float = 8f,
    val quickControlSizeDp: Float = 44f,
    val cornerRadiusDp: Float = 22f,
    val dockPadding: DockPadding = DockPadding.DEFAULT,
    val appMenuButtonSide: AppMenuButtonSide = AppMenuButtonSide.LEFT,
    val iconShape: IconShape = IconShape.DEFAULT,
    val hideAppMenuButton: Boolean = false,
    val hideInfoLine: Boolean = false
) {
    // The dock row pads its content by 8dp top and bottom, so grow past the Dock Height
    // setting when the icons or controls wouldn't fit.
    val dockHeightDp: Float get() = maxOf(heightDp, pinnedIconSizeDp + 16f, quickControlSizeDp + 16f)
}

data class PillSettings(
    val swipeUpAction: GestureAction = GestureAction.DISABLED,
    val swipeDownAction: GestureAction = GestureAction.SHOW_DOCK,
    val swipeInAction: GestureAction = GestureAction.DISABLED,
    val doubleTapAction: GestureAction = GestureAction.SHOW_DOCK,
    val holdDragAction: PillHoldDragAction = PillHoldDragAction.DISABLED,
    val widthDp: Float = 4f,
    val heightDp: Float = 100f,
    val alpha: Float = 0.30f,
    val positionYDp: Float = 2f,
    val positionXPct: Float = 50f,
    // Matches toPillEdgePosition(null): a fresh install puts the pill on the right edge.
    val edgePosition: PillEdgePosition = PillEdgePosition.RIGHT,
    val sidePositionPct: Float = 50f,
    val triggerAreaDp: Float = 22f,
    val restrictTriggerToPill: Boolean = true,
    val swipeThresholdDp: Float = 8f,
    val color: Long = 0L
) {
    // Swipe In needs the back-gesture exclusion, which is capped at 200dp, so it forces the pill-only area.
    val triggerOnWholeEdge: Boolean
        get() = edgePosition != PillEdgePosition.BOTTOM && swipeInAction == GestureAction.DISABLED && !restrictTriggerToPill
}

// What onboarding saves for an edge: a size that suits it, and the one gesture its hint names.
internal fun PillSettings.forOnboardingEdge(edge: PillEdgePosition): PillSettings {
    val bottom = edge == PillEdgePosition.BOTTOM
    return copy(
        edgePosition = edge,
        widthDp = if (bottom) 140f else 4f,
        heightDp = if (bottom) 12f else 90f,
        swipeUpAction = if (bottom) GestureAction.DISABLED else GestureAction.SHOW_DOCK,
        swipeDownAction = GestureAction.DISABLED,
        doubleTapAction = if (bottom) GestureAction.SHOW_DOCK else GestureAction.DISABLED
    )
}

data class AppGroup(
    val id: String,
    val name: String,
    val iconKey: String,
    val packages: List<String>,
    val enabled: Boolean = true,
    val hideIcon: Boolean = false
)

const val MAX_APP_GROUPS = 5
const val PILL_SIDE_MAX_WIDTH_DP = 20f

@Singleton
class PreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    // DataStore's .data Flow throws IOException on read/corruption; fall back to
    // defaults instead of crashing every collector across the app.
    private val safeData: Flow<Preferences> = context.dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun <T> pref(key: Preferences.Key<T>, default: T): Flow<T> = safeData.map { it[key] ?: default }

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }

    companion object {
        private val PINNED_APPS_KEY = stringPreferencesKey("pinned_apps")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val OVERLAY_ENABLED_KEY = booleanPreferencesKey("overlay_enabled")
        private val PILL_SWIPE_UP_ACTION_KEY = stringPreferencesKey("pill_swipe_up_action")
        private val PILL_SWIPE_DOWN_ACTION_KEY = stringPreferencesKey("pill_swipe_down_action")
        private val PILL_SWIPE_IN_ACTION_KEY = stringPreferencesKey("pill_swipe_in_action")
        private val PILL_DOUBLE_TAP_ACTION_KEY = stringPreferencesKey("pill_double_tap_action")
        private val PILL_HOLD_DRAG_ACTION_KEY = stringPreferencesKey("pill_hold_drag_action")
        private val PILL_WIDTH_KEY = floatPreferencesKey("pill_width")
        private val PILL_HEIGHT_KEY = floatPreferencesKey("pill_height")
        private val PILL_ALPHA_KEY = floatPreferencesKey("pill_alpha")
        private val PILL_POSITION_Y_KEY = floatPreferencesKey("pill_position_y")
        private val PILL_POSITION_X_PCT_KEY = floatPreferencesKey("pill_position_x_pct")
        private val PILL_EDGE_POSITION_KEY = stringPreferencesKey("pill_edge_position")
        private val PILL_SIDE_POSITION_PCT_KEY = floatPreferencesKey("pill_side_position_pct")
        private val TASKBAR_POSITION_Y_KEY = floatPreferencesKey("taskbar_position_y")
        private val TASKBAR_HEIGHT_KEY = floatPreferencesKey("taskbar_height_dp")
        private val TASKBAR_CONTROL_LABELS_KEY = booleanPreferencesKey("taskbar_control_labels")
        private val TASKBAR_KEEP_EXPANDED_KEY = booleanPreferencesKey("taskbar_keep_expanded")
        private val TASKBAR_HIDE_APP_MENU_BUTTON_KEY = booleanPreferencesKey("taskbar_hide_app_menu_button")
        private val TASKBAR_HIDE_INFO_LINE_KEY = booleanPreferencesKey("taskbar_hide_info_line")
        private val PINNED_ICON_SIZE_KEY = floatPreferencesKey("pinned_icon_size_dp")
        private val PINNED_ICON_PADDING_KEY = floatPreferencesKey("pinned_icon_padding_dp")
        private val QUICK_CONTROL_SIZE_KEY = floatPreferencesKey("quick_control_size_dp")
        private val TASKBAR_CORNER_RADIUS_KEY = floatPreferencesKey("taskbar_corner_radius_dp")
        private val TASKBAR_DOCK_PADDING_KEY = stringPreferencesKey("taskbar_dock_padding")
        private val TASKBAR_APP_MENU_SIDE_KEY = stringPreferencesKey("taskbar_app_menu_side")
        private val TASKBAR_ICON_SHAPE_KEY = stringPreferencesKey("taskbar_icon_shape")
        private val HIDDEN_APPS_KEY = stringPreferencesKey("hidden_apps")
        private val SURFACE_TINT_COLOR_KEY = stringPreferencesKey("surface_tint_color")
        private val AUTO_HIDE_FULLSCREEN_KEY = booleanPreferencesKey("auto_hide_fullscreen")
        private val AUTO_HIDE_LANDSCAPE_KEY = booleanPreferencesKey("auto_hide_landscape")
        private val A11Y_NOTICE_HIDDEN_KEY = booleanPreferencesKey("a11y_notice_hidden")
        private val DOCK_PINNED_KEY = booleanPreferencesKey("dock_always_visible")
        private val PIN_DOCK_CONTROL_ENABLED_KEY = booleanPreferencesKey("pin_dock_control_enabled")
        private val DISABLE_ON_LOCKSCREEN_KEY = booleanPreferencesKey("disable_on_lockscreen")
        private val QUICK_CONTROLS_ENABLED_KEY = booleanPreferencesKey("quick_controls_enabled")
        private val QUICK_CONTROLS_ICON_HIDDEN_KEY = booleanPreferencesKey("quick_controls_icon_hidden")
        private val QUICK_CONTROLS_PANEL_ICON_HIDDEN_KEY = booleanPreferencesKey("quick_controls_panel_icon_hidden")
        private val QUICK_SETTINGS_PANEL_ENABLED_KEY = booleanPreferencesKey("quick_settings_panel_enabled")
        private val CONTROLS_ORDER_KEY = stringPreferencesKey("controls_order")
        private val CONTROLS_DISABLED_KEY = stringPreferencesKey("controls_disabled_ids")
        private val TASKBAR_VISIBLE_KEY = booleanPreferencesKey("taskbar_visible")
        private val ONBOARDING_COMPLETE_KEY = booleanPreferencesKey("onboarding_complete")
        // Set by finishing onboarding, so users from before the tutorial never get it on their own.
        private val TUTORIAL_PENDING_KEY = booleanPreferencesKey("tutorial_pending")
        private val LAST_SEEN_VERSION_CODE_KEY = intPreferencesKey("last_seen_version_code")
        private val MUSIC_PANEL_ENABLED_KEY = booleanPreferencesKey("music_panel_enabled")
        private val MUSIC_PANEL_OPEN_KEY = booleanPreferencesKey("music_panel_open")
        private val ALWAYS_SHOW_MUSIC_PANEL_KEY = booleanPreferencesKey("always_show_music_panel")
        private val MUSIC_ICON_HIDDEN_KEY = booleanPreferencesKey("music_icon_hidden")
        private val HAPTIC_FEEDBACK_KEY = booleanPreferencesKey("haptic_feedback")
        private val FLOATING_WINDOWS_KEY = booleanPreferencesKey("floating_windows_enabled")
        // App drawer and search. Before the dock got its own switch this covered the dock too, so the dock key falls back to it.
        private val FLOATING_ON_TAP_KEY = booleanPreferencesKey("floating_windows_on_tap")
        private val FLOATING_ON_TAP_DOCK_KEY = booleanPreferencesKey("floating_on_tap_dock")
        private val PANEL_OUTLINE_KEY = booleanPreferencesKey("panel_outline_enabled")
        private val APP_GRID_COLUMNS_KEY = intPreferencesKey("app_grid_columns")
        private val APP_GRID_ICON_SIZE_KEY = floatPreferencesKey("app_grid_icon_size")
        private val PILL_TRIGGER_AREA_KEY = floatPreferencesKey("pill_trigger_area")
        private val PILL_RESTRICT_TRIGGER_KEY = booleanPreferencesKey("pill_restrict_trigger")
        private val PILL_SWIPE_THRESHOLD_KEY = floatPreferencesKey("pill_swipe_threshold")
        private val PILL_COLOR_KEY = stringPreferencesKey("pill_color")
        private val TRANSLUCENT_MODE_KEY = booleanPreferencesKey("translucent_mode")
        private val TRANSLUCENT_ALPHA_KEY = floatPreferencesKey("translucent_alpha")
        private val GRAIN_ALPHA_KEY = floatPreferencesKey("grain_alpha")
        private val BLUR_RADIUS_KEY = floatPreferencesKey("blur_radius_dp")
        private val BLUR_TINT_KEY = booleanPreferencesKey("blur_tint")
        private val BLUR_TINT_ALPHA_KEY = floatPreferencesKey("blur_tint_alpha")
        private val FUZZY_SEARCH_ENABLED_KEY = booleanPreferencesKey("fuzzy_search_enabled")
        private val SHOW_RECENT_APPS_KEY = booleanPreferencesKey("show_recent_apps")
        private val SHOW_RECENT_APPS_ROW_KEY = booleanPreferencesKey("show_recent_apps_row")
        private val RECENT_OPENED_APPS_KEY = stringPreferencesKey("recent_opened_apps")
        private val CAFFEINE_ORIGINAL_TIMEOUT_KEY = intPreferencesKey("caffeine_original_timeout")
        private val APP_OPEN_COUNT_KEY = intPreferencesKey("app_open_count")
        private val REVIEW_PROMPTED_KEY = booleanPreferencesKey("review_prompted")
        private val ICON_PACK_KEY = stringPreferencesKey("icon_pack_package")
        private val APP_LANGUAGE_TAG_KEY = stringPreferencesKey("app_language_tag")
        private val APP_SORT_ORDER_KEY = stringPreferencesKey("app_sort_order")
        private val APP_LAUNCH_COUNTS_KEY = stringPreferencesKey("app_launch_counts")
        private val FLOATING_WINDOW_BOUNDS_KEY = stringPreferencesKey("floating_window_bounds")
        private val APP_GROUPS_KEY = stringPreferencesKey("app_groups")
        private val PILL_AUTO_HIDE_KEY = booleanPreferencesKey("icons_pill_auto_hide")
        private val PILL_CENTERED_KEY = booleanPreferencesKey("icons_pill_centered")

        val ALL_CONTROL_IDS = listOf("torch", "ringer", "rotate", "brightness_slider", "dnd", "qr", "power", "volume", "screenshot", "lockscreen", "caffeine", "clipboard", "calculator", "wifi", "bluetooth", "share", "notif_history", "notes")

        internal fun serializeStringList(list: List<String>): String = JSONArray(list).toString()
        internal fun deserializeStringList(stored: String): List<String> =
            try { val a = JSONArray(stored); List(a.length()) { a.getString(it) } }
            catch (e: JSONException) { emptyList() }

        internal fun serializePinnedApps(packages: List<String>): String =
            JSONArray(packages).toString()

        internal fun deserializePinnedApps(stored: String): List<String> {
            return try {
                val arr = JSONArray(stored)
                List(arr.length()) { arr.getString(it) }
            } catch (e: JSONException) {
                // Migrate from legacy "||"-delimited format
                stored.split("||").filter { it.isNotBlank() }
            }
        }

        internal fun serializeAppGroups(groups: List<AppGroup>): String =
            JSONArray(groups.map { g ->
                JSONObject()
                    .put("id", g.id)
                    .put("name", g.name)
                    .put("icon", g.iconKey)
                    .put("packages", JSONArray(g.packages))
                    .put("enabled", g.enabled)
                    .put("hideIcon", g.hideIcon)
            }).toString()

        internal fun deserializeAppGroups(stored: String): List<AppGroup> =
            try {
                val arr = JSONArray(stored)
                // Skip a malformed group instead of failing the list: the next save would
                // otherwise overwrite every group with an empty list.
                (0 until arr.length()).mapNotNull { i ->
                    try {
                        val o = arr.getJSONObject(i)
                        val pkgs = o.getJSONArray("packages")
                        AppGroup(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            iconKey = o.getString("icon"),
                            packages = List(pkgs.length()) { pkgs.getString(it) },
                            enabled = o.optBoolean("enabled", true),
                            hideIcon = o.optBoolean("hideIcon", false)
                        )
                    } catch (e: JSONException) {
                        null
                    }
                }
            } catch (e: JSONException) {
                emptyList()
            }

        internal fun serializeLaunchCounts(counts: Map<String, Int>): String =
            JSONObject().apply { counts.forEach { (k, v) -> put(k, v) } }.toString()

        internal fun deserializeLaunchCounts(stored: String): Map<String, Int> =
            try {
                val obj = JSONObject(stored)
                obj.keys().asSequence().associateWith { obj.getInt(it) }
            } catch (e: JSONException) {
                emptyMap()
            }

        private val BACKUP_STRING_KEYS = listOf(
            PINNED_APPS_KEY,
            THEME_MODE_KEY,
            PILL_SWIPE_UP_ACTION_KEY,
            PILL_SWIPE_DOWN_ACTION_KEY,
            PILL_SWIPE_IN_ACTION_KEY,
            PILL_DOUBLE_TAP_ACTION_KEY,
            PILL_HOLD_DRAG_ACTION_KEY,
            PILL_EDGE_POSITION_KEY,
            TASKBAR_DOCK_PADDING_KEY,
            TASKBAR_APP_MENU_SIDE_KEY,
            TASKBAR_ICON_SHAPE_KEY,
            HIDDEN_APPS_KEY,
            SURFACE_TINT_COLOR_KEY,
            PILL_COLOR_KEY,
            CONTROLS_ORDER_KEY,
            CONTROLS_DISABLED_KEY,
            ICON_PACK_KEY,
            APP_LANGUAGE_TAG_KEY,
            APP_SORT_ORDER_KEY,
            APP_GROUPS_KEY
        )
        // OVERLAY_ENABLED_KEY stays out: restoring it would desync the flag from the running service.
        private val BACKUP_BOOLEAN_KEYS = listOf(
            TASKBAR_CONTROL_LABELS_KEY,
            TASKBAR_KEEP_EXPANDED_KEY,
            TASKBAR_HIDE_APP_MENU_BUTTON_KEY,
            TASKBAR_HIDE_INFO_LINE_KEY,
            AUTO_HIDE_FULLSCREEN_KEY,
            AUTO_HIDE_LANDSCAPE_KEY,
            DOCK_PINNED_KEY,
            PIN_DOCK_CONTROL_ENABLED_KEY,
            DISABLE_ON_LOCKSCREEN_KEY,
            QUICK_CONTROLS_ENABLED_KEY,
            QUICK_CONTROLS_ICON_HIDDEN_KEY,
            QUICK_CONTROLS_PANEL_ICON_HIDDEN_KEY,
            QUICK_SETTINGS_PANEL_ENABLED_KEY,
            MUSIC_PANEL_ENABLED_KEY,
            ALWAYS_SHOW_MUSIC_PANEL_KEY,
            MUSIC_ICON_HIDDEN_KEY,
            HAPTIC_FEEDBACK_KEY,
            FLOATING_WINDOWS_KEY,
            FLOATING_ON_TAP_KEY,
            FLOATING_ON_TAP_DOCK_KEY,
            PANEL_OUTLINE_KEY,
            PILL_RESTRICT_TRIGGER_KEY,
            FUZZY_SEARCH_ENABLED_KEY,
            SHOW_RECENT_APPS_KEY,
            SHOW_RECENT_APPS_ROW_KEY,
            TRANSLUCENT_MODE_KEY,
            BLUR_TINT_KEY,
            PILL_AUTO_HIDE_KEY,
            PILL_CENTERED_KEY
        )
        private val BACKUP_FLOAT_KEYS = listOf(
            APP_GRID_ICON_SIZE_KEY,
            PILL_WIDTH_KEY,
            PILL_HEIGHT_KEY,
            PILL_ALPHA_KEY,
            PILL_POSITION_Y_KEY,
            PILL_POSITION_X_PCT_KEY,
            PILL_SIDE_POSITION_PCT_KEY,
            TASKBAR_POSITION_Y_KEY,
            TASKBAR_HEIGHT_KEY,
            PINNED_ICON_SIZE_KEY,
            PINNED_ICON_PADDING_KEY,
            QUICK_CONTROL_SIZE_KEY,
            TASKBAR_CORNER_RADIUS_KEY,
            PILL_TRIGGER_AREA_KEY,
            PILL_SWIPE_THRESHOLD_KEY,
            TRANSLUCENT_ALPHA_KEY,
            GRAIN_ALPHA_KEY,
            BLUR_RADIUS_KEY,
            BLUR_TINT_ALPHA_KEY
        )
        private val BACKUP_INT_KEYS = listOf(
            APP_GRID_COLUMNS_KEY
        )
        // Settings slider ranges; a restored value outside them can break the overlay layout.
        // Screen-dependent sliders (pill size/position, dock offset) get loose fixed bounds.
        private val BACKUP_FLOAT_RANGES = mapOf(
            APP_GRID_ICON_SIZE_KEY to 32f..120f,
            PILL_WIDTH_KEY to 2f..2000f,
            PILL_HEIGHT_KEY to 2f..1000f,
            PILL_ALPHA_KEY to 0f..1f,
            PILL_POSITION_Y_KEY to 0f..2000f,
            PILL_POSITION_X_PCT_KEY to 0f..100f,
            PILL_SIDE_POSITION_PCT_KEY to 0f..100f,
            TASKBAR_POSITION_Y_KEY to 0f..2000f,
            TASKBAR_HEIGHT_KEY to 40f..120f,
            PINNED_ICON_SIZE_KEY to 32f..120f,
            PINNED_ICON_PADDING_KEY to 2f..12f,
            QUICK_CONTROL_SIZE_KEY to 32f..120f,
            TASKBAR_CORNER_RADIUS_KEY to 0f..32f,
            PILL_TRIGGER_AREA_KEY to 8f..40f,
            PILL_SWIPE_THRESHOLD_KEY to 4f..40f,
            TRANSLUCENT_ALPHA_KEY to 0.3f..1f,
            GRAIN_ALPHA_KEY to 0f..0.3f,
            BLUR_RADIUS_KEY to 0f..48f,
            BLUR_TINT_ALPHA_KEY to 0f..1f
        )

        internal fun exportPrefs(prefs: Preferences): JSONObject = JSONObject().apply {
            BACKUP_STRING_KEYS.forEach { key -> prefs[key]?.let { put(key.name, it) } }
            BACKUP_BOOLEAN_KEYS.forEach { key -> prefs[key]?.let { put(key.name, it) } }
            BACKUP_FLOAT_KEYS.forEach { key -> prefs[key]?.let { put(key.name, it) } }
            BACKUP_INT_KEYS.forEach { key -> prefs[key]?.let { put(key.name, it) } }
        }

        internal fun resetPrefs(prefs: MutablePreferences) {
            val onboarding = prefs[ONBOARDING_COMPLETE_KEY]
            val tutorialPending = prefs[TUTORIAL_PENDING_KEY]
            // Clearing this while the service keeps running would leave the settings
            // screen showing "stopped" under a live dock.
            val overlayEnabled = prefs[OVERLAY_ENABLED_KEY]
            // The user's real screen timeout while caffeine is on; losing it leaves the timeout forced.
            val caffeineOriginal = prefs[CAFFEINE_ORIGINAL_TIMEOUT_KEY]
            prefs.clear()
            if (onboarding == true) prefs[ONBOARDING_COMPLETE_KEY] = true
            if (tutorialPending == true) prefs[TUTORIAL_PENDING_KEY] = true
            if (overlayEnabled == true) prefs[OVERLAY_ENABLED_KEY] = true
            if (caffeineOriginal != null) prefs[CAFFEINE_ORIGINAL_TIMEOUT_KEY] = caffeineOriginal
        }

        internal fun finishOnboarding(prefs: MutablePreferences) {
            prefs[ONBOARDING_COMPLETE_KEY] = true
            prefs[TUTORIAL_PENDING_KEY] = true
            // The dock would otherwise start open, and opening it is the first thing the tutorial teaches.
            prefs[TASKBAR_VISIBLE_KEY] = false
        }

        internal fun importPrefs(prefs: MutablePreferences, obj: JSONObject) {
            BACKUP_STRING_KEYS.forEach { if (obj.has(it.name)) prefs[it] = obj.getString(it.name) }
            BACKUP_BOOLEAN_KEYS.forEach { if (obj.has(it.name)) prefs[it] = obj.getBoolean(it.name) }
            // Backups from before the dock switch: the one switch covered the dock too.
            if (!obj.has(FLOATING_ON_TAP_DOCK_KEY.name) && obj.has(FLOATING_ON_TAP_KEY.name)) {
                prefs[FLOATING_ON_TAP_DOCK_KEY] = obj.getBoolean(FLOATING_ON_TAP_KEY.name)
            }
            BACKUP_FLOAT_KEYS.forEach { key ->
                if (!obj.has(key.name)) return@forEach
                val v = obj.getDouble(key.name).toFloat()
                if (v.isFinite()) prefs[key] = BACKUP_FLOAT_RANGES[key]?.let { v.coerceIn(it) } ?: v
            }
            if (obj.has(APP_GRID_COLUMNS_KEY.name)) prefs[APP_GRID_COLUMNS_KEY] = obj.getInt(APP_GRID_COLUMNS_KEY.name).coerceIn(3, 6)
        }
    }

    val pinnedApps: Flow<List<String>> = safeData.map { prefs ->
        prefs[PINNED_APPS_KEY]?.let { deserializePinnedApps(it) } ?: emptyList()
    }

    val themeMode: Flow<ThemeMode> = safeData.map { prefs ->
        when (prefs[THEME_MODE_KEY]) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val overlayEnabled: Flow<Boolean> = pref(OVERLAY_ENABLED_KEY, false)

    val iconPackPackage: Flow<String> = pref(ICON_PACK_KEY, "")
    suspend fun setIconPackPackage(packageName: String) = set(ICON_PACK_KEY, packageName)

    val appLanguageTag: Flow<String> = pref(APP_LANGUAGE_TAG_KEY, "")

    private fun applyLocale(tag: String) {
        val locales = if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList()
                      else LocaleListCompat.forLanguageTags(tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    suspend fun setAppLanguage(tag: String) {
        context.dataStore.edit { prefs ->
            prefs[APP_LANGUAGE_TAG_KEY] = tag
        }
        applyLocale(tag)
    }

    suspend fun savePinnedApps(packages: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[PINNED_APPS_KEY] = serializePinnedApps(packages)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.name
        }
    }

    suspend fun setOverlayEnabled(enabled: Boolean) = set(OVERLAY_ENABLED_KEY, enabled)

    suspend fun pinApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[PINNED_APPS_KEY]
                ?.let { deserializePinnedApps(it) }
                ?.toMutableList() ?: mutableListOf()
            if (!current.contains(packageName)) {
                current.add(packageName)
                prefs[PINNED_APPS_KEY] = serializePinnedApps(current)
            }
        }
    }

    suspend fun unpinApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[PINNED_APPS_KEY]
                ?.let { deserializePinnedApps(it) }
                ?.toMutableList() ?: mutableListOf()
            current.remove(packageName)
            prefs[PINNED_APPS_KEY] = serializePinnedApps(current)
        }
    }

    val hiddenApps: Flow<Set<String>> = safeData.map { prefs ->
        prefs[HIDDEN_APPS_KEY]?.let { deserializeStringList(it).toSet() } ?: emptySet()
    }

    suspend fun hideApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[HIDDEN_APPS_KEY]?.let { deserializeStringList(it).toSet() } ?: emptySet()
            prefs[HIDDEN_APPS_KEY] = serializeStringList((current + packageName).toList())
        }
    }

    suspend fun unhideApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[HIDDEN_APPS_KEY]?.let { deserializeStringList(it).toSet() } ?: emptySet()
            prefs[HIDDEN_APPS_KEY] = serializeStringList((current - packageName).toList())
        }
    }

    val appGroups: Flow<List<AppGroup>> = safeData.map { prefs ->
        prefs[APP_GROUPS_KEY]?.let { deserializeAppGroups(it) } ?: emptyList()
    }

    private suspend fun editAppGroups(transform: (List<AppGroup>) -> List<AppGroup>) {
        context.dataStore.edit { prefs ->
            val current = prefs[APP_GROUPS_KEY]?.let { deserializeAppGroups(it) } ?: emptyList()
            prefs[APP_GROUPS_KEY] = serializeAppGroups(transform(current))
        }
    }

    suspend fun saveAppGroup(group: AppGroup) = editAppGroups { groups ->
        when {
            groups.any { it.id == group.id } -> groups.map { if (it.id == group.id) group else it }
            groups.size >= MAX_APP_GROUPS -> groups
            else -> groups + group
        }
    }

    private suspend fun editAppGroup(id: String, transform: (AppGroup) -> AppGroup) = editAppGroups { groups ->
        groups.map { if (it.id == id) transform(it) else it }
    }

    suspend fun removeAppGroupPackage(id: String, packageName: String) = editAppGroup(id) {
        it.copy(packages = it.packages - packageName)
    }

    suspend fun deleteAppGroup(id: String) = editAppGroups { groups -> groups.filterNot { it.id == id } }

    val pillSettings: Flow<PillSettings> = safeData.map { prefs ->
        PillSettings(
            swipeUpAction    = prefs[PILL_SWIPE_UP_ACTION_KEY].toGestureActionOrNull() ?: GestureAction.DISABLED,
            swipeDownAction  = prefs[PILL_SWIPE_DOWN_ACTION_KEY].toGestureAction(),
            swipeInAction    = prefs[PILL_SWIPE_IN_ACTION_KEY].toGestureActionOrNull() ?: GestureAction.DISABLED,
            doubleTapAction  = prefs[PILL_DOUBLE_TAP_ACTION_KEY].toGestureAction(),
            holdDragAction   = prefs[PILL_HOLD_DRAG_ACTION_KEY].toPillHoldDragAction(),
            widthDp      = prefs[PILL_WIDTH_KEY]           ?: 4f,
            heightDp     = prefs[PILL_HEIGHT_KEY]          ?: 100f,
            alpha        = prefs[PILL_ALPHA_KEY]            ?: 0.30f,
            positionYDp      = prefs[PILL_POSITION_Y_KEY]         ?: 2f,
            positionXPct     = prefs[PILL_POSITION_X_PCT_KEY]     ?: 50f,
            edgePosition     = prefs[PILL_EDGE_POSITION_KEY].toPillEdgePosition(),
            sidePositionPct  = prefs[PILL_SIDE_POSITION_PCT_KEY]  ?: 50f,
            triggerAreaDp    = prefs[PILL_TRIGGER_AREA_KEY]       ?: 22f,
            restrictTriggerToPill = prefs[PILL_RESTRICT_TRIGGER_KEY] ?: true,
            swipeThresholdDp = prefs[PILL_SWIPE_THRESHOLD_KEY] ?: 8f,
            color            = prefs[PILL_COLOR_KEY]?.toLongOrNull() ?: 0L
        ).let {
            // Android honours at most 200dp of back-gesture exclusion per edge.
            if (it.edgePosition != PillEdgePosition.BOTTOM) {
                it.copy(heightDp = it.heightDp.coerceAtMost(200f), widthDp = it.widthDp.coerceAtMost(PILL_SIDE_MAX_WIDTH_DP))
            } else it
        }
    }

    val autoHideInFullscreen: Flow<Boolean> = pref(AUTO_HIDE_FULLSCREEN_KEY, false)
    suspend fun setAutoHideInFullscreen(enabled: Boolean) = set(AUTO_HIDE_FULLSCREEN_KEY, enabled)

    val a11yNoticeHidden: Flow<Boolean> = pref(A11Y_NOTICE_HIDDEN_KEY, false)

    suspend fun setA11yNoticeHidden() {
        context.dataStore.edit { prefs ->
            prefs[A11Y_NOTICE_HIDDEN_KEY] = true
        }
    }

    val autoHideInLandscape: Flow<Boolean> = pref(AUTO_HIDE_LANDSCAPE_KEY, false)
    suspend fun setAutoHideInLandscape(enabled: Boolean) = set(AUTO_HIDE_LANDSCAPE_KEY, enabled)

    val dockPinned: Flow<Boolean> = pref(DOCK_PINNED_KEY, false)
    suspend fun setDockPinned(enabled: Boolean) = set(DOCK_PINNED_KEY, enabled)

    val pinDockControlEnabled: Flow<Boolean> = pref(PIN_DOCK_CONTROL_ENABLED_KEY, true)

    suspend fun setPinDockControlEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PIN_DOCK_CONTROL_ENABLED_KEY] = enabled
            // A pin left behind would silently re-pin the dock when the tile comes back.
            if (!enabled) prefs[DOCK_PINNED_KEY] = false
        }
    }

    val disableOnLockscreen: Flow<Boolean> = pref(DISABLE_ON_LOCKSCREEN_KEY, false)
    suspend fun setDisableOnLockscreen(enabled: Boolean) = set(DISABLE_ON_LOCKSCREEN_KEY, enabled)

    val hapticFeedbackEnabled: Flow<Boolean> = pref(HAPTIC_FEEDBACK_KEY, false)
    suspend fun setHapticFeedbackEnabled(enabled: Boolean) = set(HAPTIC_FEEDBACK_KEY, enabled)

    val floatingWindowsEnabled: Flow<Boolean> = pref(FLOATING_WINDOWS_KEY, false)
    suspend fun setFloatingWindowsEnabled(enabled: Boolean) = set(FLOATING_WINDOWS_KEY, enabled)

    val floatingOnTapDrawer: Flow<Boolean> = pref(FLOATING_ON_TAP_KEY, false)
    suspend fun setFloatingOnTapDrawer(enabled: Boolean) = set(FLOATING_ON_TAP_KEY, enabled)

    val floatingOnTapDock: Flow<Boolean> = safeData.map { it[FLOATING_ON_TAP_DOCK_KEY] ?: it[FLOATING_ON_TAP_KEY] ?: false }
    suspend fun setFloatingOnTapDock(enabled: Boolean) = set(FLOATING_ON_TAP_DOCK_KEY, enabled)

    val quickControlsEnabled: Flow<Boolean> = pref(QUICK_CONTROLS_ENABLED_KEY, true)
    suspend fun setQuickControlsEnabled(enabled: Boolean) = set(QUICK_CONTROLS_ENABLED_KEY, enabled)

    val quickControlsIconHidden: Flow<Boolean> = pref(QUICK_CONTROLS_ICON_HIDDEN_KEY, false)
    suspend fun setQuickControlsIconHidden(hidden: Boolean) = set(QUICK_CONTROLS_ICON_HIDDEN_KEY, hidden)

    val quickControlsPanelIconHidden: Flow<Boolean> = pref(QUICK_CONTROLS_PANEL_ICON_HIDDEN_KEY, false)
    suspend fun setQuickControlsPanelIconHidden(hidden: Boolean) = set(QUICK_CONTROLS_PANEL_ICON_HIDDEN_KEY, hidden)

    val quickSettingsPanelEnabled: Flow<Boolean> = pref(QUICK_SETTINGS_PANEL_ENABLED_KEY, true)
    suspend fun setQuickSettingsPanelEnabled(enabled: Boolean) = set(QUICK_SETTINGS_PANEL_ENABLED_KEY, enabled)

    val surfaceTintColor: Flow<Long> = safeData.map { prefs ->
        prefs[SURFACE_TINT_COLOR_KEY]?.toLongOrNull() ?: 0L
    }

    suspend fun setSurfaceTintColor(color: Long) {
        context.dataStore.edit { prefs ->
            prefs[SURFACE_TINT_COLOR_KEY] = color.toString()
        }
    }

    val taskbarSettings: Flow<TaskbarSettings> = safeData.map { prefs ->
        TaskbarSettings(
            positionYDp        = prefs[TASKBAR_POSITION_Y_KEY]     ?: 20f,
            heightDp           = prefs[TASKBAR_HEIGHT_KEY]          ?: 60f,
            showControlLabels  = prefs[TASKBAR_CONTROL_LABELS_KEY]  ?: false,
            keepDockExpanded   = prefs[TASKBAR_KEEP_EXPANDED_KEY]   ?: false,
            pinnedIconSizeDp   = prefs[PINNED_ICON_SIZE_KEY]        ?: 42f,
            pinnedIconPaddingDp = prefs[PINNED_ICON_PADDING_KEY]    ?: 8f,
            quickControlSizeDp = prefs[QUICK_CONTROL_SIZE_KEY]      ?: 44f,
            cornerRadiusDp     = prefs[TASKBAR_CORNER_RADIUS_KEY]   ?: 22f,
            dockPadding        = prefs[TASKBAR_DOCK_PADDING_KEY]?.let { runCatching { DockPadding.valueOf(it) }.getOrNull() } ?: DockPadding.DEFAULT,
            appMenuButtonSide  = prefs[TASKBAR_APP_MENU_SIDE_KEY]?.let { runCatching { AppMenuButtonSide.valueOf(it) }.getOrNull() } ?: AppMenuButtonSide.LEFT,
            iconShape          = prefs[TASKBAR_ICON_SHAPE_KEY].toIconShape(),
            hideAppMenuButton  = prefs[TASKBAR_HIDE_APP_MENU_BUTTON_KEY] ?: false,
            hideInfoLine       = prefs[TASKBAR_HIDE_INFO_LINE_KEY]  ?: false
        )
    }

    suspend fun saveTaskbarSettings(settings: TaskbarSettings) {
        context.dataStore.edit { prefs ->
            prefs[TASKBAR_POSITION_Y_KEY]     = settings.positionYDp
            prefs[TASKBAR_HEIGHT_KEY]         = settings.heightDp
            prefs[TASKBAR_CONTROL_LABELS_KEY] = settings.showControlLabels
            prefs[TASKBAR_KEEP_EXPANDED_KEY]  = settings.keepDockExpanded
            prefs[PINNED_ICON_SIZE_KEY]       = settings.pinnedIconSizeDp
            prefs[PINNED_ICON_PADDING_KEY]    = settings.pinnedIconPaddingDp
            prefs[QUICK_CONTROL_SIZE_KEY]     = settings.quickControlSizeDp
            prefs[TASKBAR_CORNER_RADIUS_KEY]  = settings.cornerRadiusDp
            prefs[TASKBAR_DOCK_PADDING_KEY]   = settings.dockPadding.name
            prefs[TASKBAR_APP_MENU_SIDE_KEY]  = settings.appMenuButtonSide.name
            prefs[TASKBAR_ICON_SHAPE_KEY]     = settings.iconShape.name
            prefs[TASKBAR_HIDE_APP_MENU_BUTTON_KEY] = settings.hideAppMenuButton
            prefs[TASKBAR_HIDE_INFO_LINE_KEY] = settings.hideInfoLine
        }
    }

    suspend fun savePillSettings(settings: PillSettings) {
        context.dataStore.edit { prefs ->
            prefs[PILL_SWIPE_UP_ACTION_KEY]    = settings.swipeUpAction.name
            prefs[PILL_SWIPE_DOWN_ACTION_KEY]  = settings.swipeDownAction.name
            prefs[PILL_SWIPE_IN_ACTION_KEY]    = settings.swipeInAction.name
            prefs[PILL_DOUBLE_TAP_ACTION_KEY]  = settings.doubleTapAction.name
            prefs[PILL_HOLD_DRAG_ACTION_KEY]   = settings.holdDragAction.name
            prefs[PILL_WIDTH_KEY]          = settings.widthDp
            prefs[PILL_HEIGHT_KEY]         = settings.heightDp
            prefs[PILL_ALPHA_KEY]          = settings.alpha
            prefs[PILL_POSITION_Y_KEY]         = settings.positionYDp
            prefs[PILL_POSITION_X_PCT_KEY]     = settings.positionXPct
            prefs[PILL_EDGE_POSITION_KEY]      = settings.edgePosition.name
            prefs[PILL_SIDE_POSITION_PCT_KEY]  = settings.sidePositionPct
            prefs[PILL_TRIGGER_AREA_KEY]       = settings.triggerAreaDp
            prefs[PILL_RESTRICT_TRIGGER_KEY]   = settings.restrictTriggerToPill
            prefs[PILL_SWIPE_THRESHOLD_KEY]    = settings.swipeThresholdDp
            prefs[PILL_COLOR_KEY]              = settings.color.toString()
        }
    }

    val taskbarVisible: Flow<Boolean> = pref(TASKBAR_VISIBLE_KEY, true)
    suspend fun setTaskbarVisible(visible: Boolean) = set(TASKBAR_VISIBLE_KEY, visible)

    val controlsOrder: Flow<List<String>> = safeData.map { prefs ->
        val saved = prefs[CONTROLS_ORDER_KEY]
            ?.let { deserializeStringList(it) }
            ?.takeIf { it.isNotEmpty() }
        if (saved == null) {
            ALL_CONTROL_IDS
        } else {
            // Merge any new control IDs that were added in app updates, and persist the
            // merge immediately so it's not silently recomputed (and diverges) on every read.
            val newIds = ALL_CONTROL_IDS.filter { it !in saved }
            if (newIds.isNotEmpty()) {
                val merged = saved + newIds
                repositoryScope.launch { saveControlsOrder(merged) }
                merged
            } else saved
        }
    }

    suspend fun saveControlsOrder(order: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[CONTROLS_ORDER_KEY] = serializeStringList(order)
        }
    }

    val controlsDisabledIds: Flow<Set<String>> = safeData.map { prefs ->
        prefs[CONTROLS_DISABLED_KEY]
            ?.let { deserializeStringList(it).toSet() }
            ?: emptySet()
    }

    suspend fun saveControlsDisabledIds(ids: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[CONTROLS_DISABLED_KEY] = serializeStringList(ids.toList())
        }
    }

    val onboardingComplete: Flow<Boolean> = pref(ONBOARDING_COMPLETE_KEY, false)

    suspend fun setOnboardingComplete() {
        context.dataStore.edit { finishOnboarding(it) }
    }

    val tutorialPending: Flow<Boolean> = pref(TUTORIAL_PENDING_KEY, false)
    suspend fun setTutorialSeen() = set(TUTORIAL_PENDING_KEY, false)

    val lastSeenVersionCode: Flow<Int> = pref(LAST_SEEN_VERSION_CODE_KEY, 0)
    suspend fun setLastSeenVersionCode(code: Int) = set(LAST_SEEN_VERSION_CODE_KEY, code)

    suspend fun registerAppOpenAndShouldPromptReview(): Boolean {
        var shouldPrompt = false
        context.dataStore.edit { prefs ->
            val count = (prefs[APP_OPEN_COUNT_KEY] ?: 0) + 1
            prefs[APP_OPEN_COUNT_KEY] = count
            if (count >= 3 && prefs[REVIEW_PROMPTED_KEY] != true) {
                prefs[REVIEW_PROMPTED_KEY] = true
                shouldPrompt = true
            }
        }
        return shouldPrompt
    }

    val musicPanelEnabled: Flow<Boolean> = pref(MUSIC_PANEL_ENABLED_KEY, false)
    suspend fun setMusicPanelEnabled(enabled: Boolean) = set(MUSIC_PANEL_ENABLED_KEY, enabled)

    val alwaysShowMusicPanel: Flow<Boolean> = pref(ALWAYS_SHOW_MUSIC_PANEL_KEY, false)
    suspend fun setAlwaysShowMusicPanel(enabled: Boolean) = set(ALWAYS_SHOW_MUSIC_PANEL_KEY, enabled)

    val musicIconHidden: Flow<Boolean> = pref(MUSIC_ICON_HIDDEN_KEY, false)
    suspend fun setMusicIconHidden(hidden: Boolean) = set(MUSIC_ICON_HIDDEN_KEY, hidden)

    val iconsPillAutoHide: Flow<Boolean> = pref(PILL_AUTO_HIDE_KEY, false)
    suspend fun setIconsPillAutoHide(enabled: Boolean) = set(PILL_AUTO_HIDE_KEY, enabled)

    val iconsPillCentered: Flow<Boolean> = pref(PILL_CENTERED_KEY, false)
    suspend fun setIconsPillCentered(enabled: Boolean) = set(PILL_CENTERED_KEY, enabled)

    val musicPanelOpen: Flow<Boolean> = pref(MUSIC_PANEL_OPEN_KEY, false)
    suspend fun setMusicPanelOpen(value: Boolean) = set(MUSIC_PANEL_OPEN_KEY, value)

    val fuzzySearchEnabled: Flow<Boolean> = pref(FUZZY_SEARCH_ENABLED_KEY, false)
    suspend fun setFuzzySearchEnabled(enabled: Boolean) = set(FUZZY_SEARCH_ENABLED_KEY, enabled)

    val showRecentApps: Flow<Boolean> = pref(SHOW_RECENT_APPS_KEY, false)
    suspend fun setShowRecentApps(enabled: Boolean) = set(SHOW_RECENT_APPS_KEY, enabled)

    val showRecentAppsRow: Flow<Boolean> = pref(SHOW_RECENT_APPS_ROW_KEY, false)
    suspend fun setShowRecentAppsRow(enabled: Boolean) = set(SHOW_RECENT_APPS_ROW_KEY, enabled)

    val recentOpenedApps: Flow<List<String>> = safeData.map { prefs ->
        prefs[RECENT_OPENED_APPS_KEY]?.let { deserializeStringList(it) } ?: emptyList()
    }

    // One write per launch: each edit rewrites the whole prefs file and re-runs every collector.
    suspend fun recordLaunch(packageName: String) {
        context.dataStore.edit { prefs ->
            val recent = prefs[RECENT_OPENED_APPS_KEY]?.let { deserializeStringList(it) } ?: emptyList()
            prefs[RECENT_OPENED_APPS_KEY] = serializeStringList((listOf(packageName) + recent.filterNot { it == packageName }).take(5))
            val counts = prefs[APP_LAUNCH_COUNTS_KEY]?.let { deserializeLaunchCounts(it) } ?: emptyMap()
            prefs[APP_LAUNCH_COUNTS_KEY] = serializeLaunchCounts(counts + (packageName to ((counts[packageName] ?: 0) + 1)))
        }
    }

    val appSortOrder: Flow<AppSortOrder> = safeData.map { prefs ->
        prefs[APP_SORT_ORDER_KEY]?.let { runCatching { AppSortOrder.valueOf(it) }.getOrNull() } ?: AppSortOrder.NAME
    }

    suspend fun setAppSortOrder(order: AppSortOrder) {
        context.dataStore.edit { prefs ->
            prefs[APP_SORT_ORDER_KEY] = order.name
        }
    }

    val appLaunchCounts: Flow<Map<String, Int>> = safeData.map { prefs ->
        prefs[APP_LAUNCH_COUNTS_KEY]?.let { deserializeLaunchCounts(it) } ?: emptyMap()
    }.flowOn(Dispatchers.Default)

    // Package -> Rect.flattenToString() of the app's last floating window. Device-specific, so not backed up.
    val floatingWindowBounds: Flow<Map<String, String>> = safeData.map { prefs ->
        prefs[FLOATING_WINDOW_BOUNDS_KEY]?.let { stored ->
            try {
                val obj = JSONObject(stored)
                obj.keys().asSequence().associateWith { obj.getString(it) }
            } catch (e: JSONException) { emptyMap() }
        } ?: emptyMap()
    }

    suspend fun setFloatingWindowBounds(packageName: String, bounds: String) {
        context.dataStore.edit { prefs ->
            val obj = prefs[FLOATING_WINDOW_BOUNDS_KEY]?.let {
                try { JSONObject(it) } catch (e: JSONException) { null }
            } ?: JSONObject()
            prefs[FLOATING_WINDOW_BOUNDS_KEY] = obj.put(packageName, bounds).toString()
        }
    }

    // Non-null only while caffeine is active; survives process death so the user's real
    // screen timeout can be restored on the next start instead of staying forced.
    val caffeineOriginalTimeout: Flow<Int?> = safeData.map { prefs ->
        prefs[CAFFEINE_ORIGINAL_TIMEOUT_KEY]
    }

    suspend fun setCaffeineOriginalTimeout(ms: Int?) {
        context.dataStore.edit { prefs ->
            if (ms == null) prefs.remove(CAFFEINE_ORIGINAL_TIMEOUT_KEY)
            else prefs[CAFFEINE_ORIGINAL_TIMEOUT_KEY] = ms
        }
    }

    val panelOutlineEnabled: Flow<Boolean> = pref(PANEL_OUTLINE_KEY, false)
    suspend fun setPanelOutlineEnabled(enabled: Boolean) = set(PANEL_OUTLINE_KEY, enabled)

    val translucentMode: Flow<Boolean> = pref(TRANSLUCENT_MODE_KEY, true)
    suspend fun setTranslucentMode(enabled: Boolean) = set(TRANSLUCENT_MODE_KEY, enabled)

    val translucentAlpha: Flow<Float> = pref(TRANSLUCENT_ALPHA_KEY, 0.90f)
    suspend fun setTranslucentAlpha(value: Float) = set(TRANSLUCENT_ALPHA_KEY, value)

    val grainAlpha: Flow<Float> = pref(GRAIN_ALPHA_KEY, 0.02f)
    suspend fun setGrainAlpha(value: Float) = set(GRAIN_ALPHA_KEY, value)

    val blurRadiusDp: Flow<Float> = pref(BLUR_RADIUS_KEY, 24f)
    suspend fun setBlurRadiusDp(value: Float) = set(BLUR_RADIUS_KEY, value)

    val blurTint: Flow<Boolean> = pref(BLUR_TINT_KEY, true)
    suspend fun setBlurTint(enabled: Boolean) = set(BLUR_TINT_KEY, enabled)

    val blurTintAlpha: Flow<Float> = pref(BLUR_TINT_ALPHA_KEY, 0.80f)
    suspend fun setBlurTintAlpha(value: Float) = set(BLUR_TINT_ALPHA_KEY, value)

    val appGridColumns: Flow<Int> = safeData.map { prefs ->
        // Clamped to the slider range: restore accepts any number, and GridCells.Fixed(0) throws.
        prefs[APP_GRID_COLUMNS_KEY]?.coerceIn(3, 6) ?: 4
    }

    suspend fun setAppGridColumns(value: Int) = set(APP_GRID_COLUMNS_KEY, value)

    val appGridIconSize: Flow<Float> = pref(APP_GRID_ICON_SIZE_KEY, 48f)
    suspend fun setAppGridIconSize(value: Float) = set(APP_GRID_ICON_SIZE_KEY, value)

    suspend fun exportToJson(): String = exportPrefs(safeData.first()).toString()

    suspend fun importFromJson(json: String) {
        val obj = JSONObject(json)
        context.dataStore.edit { importPrefs(it, obj) }
        if (obj.has("app_language_tag")) applyLocale(obj.getString("app_language_tag"))
    }

    suspend fun resetAllSettings() {
        context.dataStore.edit { resetPrefs(it) }
    }

}
