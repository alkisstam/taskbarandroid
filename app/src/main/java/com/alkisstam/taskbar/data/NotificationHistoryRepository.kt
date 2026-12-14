package com.alkisstam.taskbar.data

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.notificationHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "notification_history_prefs",
    // Without this an unreadable file makes every later write throw, crashing the app on each save.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class NotificationEntry(
    val id: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val messages: List<NotificationMessage> = emptyList()
)

data class NotificationMessage(val sender: String, val text: String)

data class LiveNotif(
    val actions: List<Notification.Action> = emptyList(),
    val reply: Notification.Action? = null,
    val contentIntent: PendingIntent? = null
)

@Singleton
class NotificationHistoryRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val prefsRepository: PreferencesRepository
) {
    companion object {
        private const val TAG = "NotificationHistoryRepo"
        private val NOTIFICATIONS_KEY = stringPreferencesKey("notifications")
        private val CORRUPT_BACKUP_KEY = stringPreferencesKey("notifications_corrupt_backup")
        private const val MAX_NOTIFICATIONS = 100
        private const val MAX_MESSAGES = 20

        internal fun isRecordingAllowed(quickControlsEnabled: Boolean, disabledIds: Set<String>): Boolean =
            quickControlsEnabled && "notif_history" !in disabledIds

        // Some apps post an empty EXTRA_TEXT and put the content only in EXTRA_BIG_TEXT.
        internal fun notificationText(text: String?, bigText: String?): String =
            text?.takeIf { it.isNotBlank() } ?: bigText.orEmpty()

        // The entry stays as history; only what acts on the live notification goes.
        internal fun withoutActions(live: Map<String, LiveNotif>, key: String): Map<String, LiveNotif> =
            live[key]?.let { live + (key to it.copy(actions = emptyList(), reply = null)) } ?: live

        internal fun mergeActive(
            live: Map<String, LiveNotif>,
            storedIds: Set<String>,
            active: Map<String, LiveNotif>
        ): Map<String, LiveNotif> = live + active.filterKeys { it in storedIds }

        // Records are written by concurrent jobs, so an older post of the same key can arrive
        // last; null means it is stale and the stored, newer entry stays.
        internal fun withEntry(current: List<NotificationEntry>, entry: NotificationEntry): List<NotificationEntry>? {
            if (current.any { it.id == entry.id && it.timestamp > entry.timestamp }) return null
            return (listOf(entry) + current.filter { it.id != entry.id }).take(MAX_NOTIFICATIONS)
        }

        internal fun hasCorruptRecords(json: String): Boolean = try {
            JSONArray(json).length() != deserializeEntries(json).size
        } catch (e: Exception) {
            true
        }

        internal fun deserializeEntries(json: String): List<NotificationEntry> = try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                try {
                    val obj = arr.getJSONObject(i)
                    NotificationEntry(
                        id = obj.getString("id"),
                        packageName = obj.getString("packageName"),
                        appLabel = obj.getString("appLabel"),
                        title = obj.getString("title"),
                        text = obj.getString("text"),
                        timestamp = obj.getLong("timestamp"),
                        messages = obj.optJSONArray("messages")?.let { m ->
                            (0 until m.length()).map { j ->
                                val msg = m.getJSONObject(j)
                                NotificationMessage(msg.getString("sender"), msg.getString("text"))
                            }
                        }.orEmpty()
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Skipping corrupt notification record at index $i: ${e.javaClass.simpleName}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse notifications JSON: ${e.javaClass.simpleName}")
            emptyList()
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val labelCache = mutableMapOf<String, String>()
    // PendingIntents can't be serialized, so actions, reply and tap target only exist for
    // notifications captured or still active during this process's lifetime.
    private val _live = MutableStateFlow<Map<String, LiveNotif>>(emptyMap())
    val live: StateFlow<Map<String, LiveNotif>> = _live.asStateFlow()

    private val safeData: Flow<Preferences> = context.notificationHistoryDataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val notifications: Flow<List<NotificationEntry>> = safeData.map { prefs ->
        prefs[NOTIFICATIONS_KEY]?.let { deserializeEntries(it) } ?: emptyList()
    }

    // Notification access may be granted only for the music panel; store nothing unless
    // the user can actually reach notification history.
    private val recordingAllowed: Flow<Boolean> =
        combine(prefsRepository.quickControlsEnabled, prefsRepository.controlsDisabledIds, ::isRecordingAllowed)
            .distinctUntilChanged()

    init {
        // Once the panel is unreachable its Clear button is too, so drop what was stored.
        scope.launch {
            recordingAllowed.collect { allowed ->
                if (!allowed) try { clearAll() } catch (e: Exception) { Log.w(TAG, "Failed to clear history", e) }
            }
        }
    }

    fun record(sbn: StatusBarNotification) {
        if (sbn.isOngoing) return
        val notification = sbn.notification ?: return
        if (notification.flags and Notification.FLAG_FOREGROUND_SERVICE != 0) return
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (sbn.packageName == context.packageName) return
        if (notification.category == Notification.CATEGORY_TRANSPORT) return
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().stripImageSpanChar()
        val text = notificationText(
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        ).stripImageSpanChar()
        if (title.isBlank() && text.isBlank()) return

        val liveNotif = liveOf(notification)
        val messages = messagesOf(notification)
        scope.launch {
            if (!recordingAllowed.first()) return@launch
            // resolveAppLabel does a binder IPC to the package manager; record() runs on
            // the listener's main thread, and that call stalling has caused ANRs.
            val entry = NotificationEntry(
                id = sbn.key,
                packageName = sbn.packageName,
                appLabel = resolveAppLabel(sbn.packageName),
                title = title,
                text = text,
                timestamp = sbn.postTime,
                messages = messages
            )
            try {
                context.notificationHistoryDataStore.edit { prefs ->
                    stashIfCorrupt(prefs)
                    val current = prefs[NOTIFICATIONS_KEY]?.let { deserializeEntries(it) } ?: emptyList()
                    val updated = withEntry(current, entry) ?: return@edit
                    prefs[NOTIFICATIONS_KEY] = serializeEntries(updated)
                    val ids = updated.map { it.id }.toSet()
                    _live.update { (it + (entry.id to liveNotif)).filterKeys { k -> k in ids } }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to record notification", e)
            }
        }
    }

    fun clearActions(key: String) {
        _live.update { withoutActions(it, key) }
    }

    fun rehydrate(active: Array<StatusBarNotification>) {
        val byKey = active.mapNotNull { sbn -> sbn.notification?.let { sbn.key to liveOf(it) } }.toMap()
        scope.launch {
            val ids = notifications.first().map { it.id }.toSet()
            _live.update { mergeActive(it, ids, byKey) }
        }
    }

    fun sendReply(id: String, text: String): Boolean {
        val reply = _live.value[id]?.reply ?: return false
        val inputs = reply.remoteInputs ?: return false
        val intent = Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
        val results = Bundle().apply { inputs.forEach { putCharSequence(it.resultKey, text) } }
        RemoteInput.addResultsToIntent(inputs, intent, results)
        return try {
            reply.actionIntent.send(context, 0, intent)
            true
        } catch (e: PendingIntent.CanceledException) {
            false
        }
    }

    fun open(id: String): Boolean {
        val intent = _live.value[id]?.contentIntent ?: return false
        return try {
            intent.send(context, 0, null, null, null, null, backgroundStartOptions())
            true
        } catch (e: PendingIntent.CanceledException) {
            false
        }
    }

    fun sendAction(id: String, action: Notification.Action) {
        try {
            action.actionIntent?.send(context, 0, null, null, null, null, backgroundStartOptions())
        } catch (e: PendingIntent.CanceledException) {
            // App cancelled the intent since the notification was captured; nothing to do.
        }
        // Apps that keep the notification after e.g. "Mark as read" never re-post it, so the
        // buttons would otherwise linger.
        clearActions(id)
    }

    // Started from a service, so opt in to the overlay's background-start privilege.
    // The tap comes from a visible overlay window, so ALLOW_IF_VISIBLE is enough on 36+.
    private fun backgroundStartOptions(): Bundle? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA -> ActivityOptions.makeBasic()
            .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_IF_VISIBLE)
            .toBundle()
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> @Suppress("DEPRECATION") ActivityOptions.makeBasic()
            .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
            .toBundle()
        else -> null
    }

    // Messaging apps re-post the same key with the whole recent conversation, so the
    // latest post already carries the history.
    private fun messagesOf(notification: Notification): List<NotificationMessage> = try {
        val style = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        style?.messages.orEmpty().mapNotNull { m ->
            val text = m.text?.toString()?.stripImageSpanChar().orEmpty()
            if (text.isBlank()) null
            else NotificationMessage((m.person?.name ?: style?.user?.name)?.toString().orEmpty(), text)
        }.takeLast(MAX_MESSAGES)
    } catch (e: Exception) {
        emptyList()
    }

    private fun liveOf(notification: Notification): LiveNotif {
        val actions = notification.actions.orEmpty().filter { it.actionIntent != null && !it.title.isNullOrBlank() }
        return LiveNotif(
            actions = actions.filter { it.remoteInputs.isNullOrEmpty() },
            reply = actions.firstOrNull { a -> a.remoteInputs?.any { it.allowFreeFormInput } == true },
            contentIntent = notification.contentIntent
        )
    }

    suspend fun remove(id: String) {
        context.notificationHistoryDataStore.edit { prefs ->
            stashIfCorrupt(prefs)
            val current = prefs[NOTIFICATIONS_KEY]?.let { deserializeEntries(it) } ?: emptyList()
            prefs[NOTIFICATIONS_KEY] = serializeEntries(current.filter { it.id != id })
        }
        _live.update { it - id }
    }

    suspend fun clearAll() {
        context.notificationHistoryDataStore.edit { prefs ->
            prefs[NOTIFICATIONS_KEY] = serializeEntries(emptyList())
            prefs.remove(CORRUPT_BACKUP_KEY)
        }
        _live.value = emptyMap()
    }

    // The next write would drop records that failed to parse; keep the first unreadable
    // payload so it is not lost for good.
    private fun stashIfCorrupt(prefs: MutablePreferences) {
        val raw = prefs[NOTIFICATIONS_KEY] ?: return
        if (prefs[CORRUPT_BACKUP_KEY] == null && hasCorruptRecords(raw)) prefs[CORRUPT_BACKUP_KEY] = raw
    }

    private fun String.stripImageSpanChar(): String = replace("￼", "").trim()

    private fun resolveAppLabel(packageName: String): String {
        synchronized(labelCache) { labelCache[packageName] }?.let { return it }
        val label = try {
            val pm = context.packageManager
            pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString()
        } catch (e: Exception) {
            packageName
        }
        synchronized(labelCache) { labelCache[packageName] = label }
        return label
    }

    internal fun serializeEntries(entries: List<NotificationEntry>): String {
        val arr = JSONArray()
        entries.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("packageName", item.packageName)
                put("appLabel", item.appLabel)
                put("title", item.title)
                put("text", item.text)
                put("timestamp", item.timestamp)
                if (item.messages.isNotEmpty()) put("messages", JSONArray().apply {
                    item.messages.forEach { m -> put(JSONObject().put("sender", m.sender).put("text", m.text)) }
                })
            })
        }
        return arr.toString()
    }
}
