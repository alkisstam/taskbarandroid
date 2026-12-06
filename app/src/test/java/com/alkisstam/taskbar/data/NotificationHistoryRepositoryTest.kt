package com.alkisstam.taskbar.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationHistoryRepositoryTest {

    @Test
    fun `records only when quick controls are on and the history control is enabled`() {
        assertTrue(NotificationHistoryRepository.isRecordingAllowed(true, emptySet()))
        assertTrue(NotificationHistoryRepository.isRecordingAllowed(true, setOf("torch")))
        assertFalse(NotificationHistoryRepository.isRecordingAllowed(true, setOf("notif_history")))
        assertFalse(NotificationHistoryRepository.isRecordingAllowed(false, emptySet()))
    }

    @Test
    fun `corrupt history is detected so it can be kept before the next write`() {
        val good = """{"id":"a","packageName":"p","appLabel":"P","title":"t","text":"x","timestamp":1}"""
        assertFalse(NotificationHistoryRepository.hasCorruptRecords("[$good]"))
        assertTrue(NotificationHistoryRepository.hasCorruptRecords("""[$good,{"id":"b"}]"""))
        assertTrue(NotificationHistoryRepository.hasCorruptRecords("not json"))
        assertFalse(NotificationHistoryRepository.hasCorruptRecords("[]"))
    }

    @Test
    fun `an older post of the same notification does not replace a newer one`() {
        fun entry(id: String, text: String, time: Long) = NotificationEntry(id, "p", "P", "t", text, time)
        val newer = entry("a", "two messages", 2)
        assertEquals(null, NotificationHistoryRepository.withEntry(listOf(newer), entry("a", "one message", 1)))
        val updated = NotificationHistoryRepository.withEntry(listOf(entry("b", "x", 0), newer), entry("a", "three", 3))
        assertEquals(listOf("three", "x"), updated?.map { it.text })
    }

    @Test
    fun `expanded text is used when the short text is blank`() {
        assertEquals("long", NotificationHistoryRepository.notificationText("", "long"))
        assertEquals("short", NotificationHistoryRepository.notificationText("short", "long"))
        assertEquals("", NotificationHistoryRepository.notificationText(null, null))
    }

    @Test
    fun `removal drops actions and reply but keeps the entry`() {
        val live = mapOf("a" to LiveNotif(actions = listOf(), reply = null), "b" to LiveNotif())
        val after = NotificationHistoryRepository.withoutActions(live, "a")
        assertTrue("a" in after)
        assertEquals(LiveNotif(), after["a"])
        assertEquals(live, NotificationHistoryRepository.withoutActions(live, "missing"))
    }

    @Test
    fun `rehydrate only fills notifications already in history`() {
        val active = mapOf("a" to LiveNotif(), "stranger" to LiveNotif())
        val merged = NotificationHistoryRepository.mergeActive(emptyMap(), setOf("a", "b"), active)
        assertEquals(setOf("a"), merged.keys)
    }

    @Test
    fun `stored conversations load, and records without messages still parse`() {
        val withMessages = """{"id":"a","packageName":"p","appLabel":"P","title":"t","text":"x","timestamp":1,"messages":[{"sender":"Ann","text":"hi"},{"sender":"","text":"yo"}]}"""
        val old = """{"id":"b","packageName":"p","appLabel":"P","title":"t","text":"x","timestamp":2}"""
        val entries = NotificationHistoryRepository.deserializeEntries("[$withMessages,$old]")
        assertEquals(listOf(NotificationMessage("Ann", "hi"), NotificationMessage("", "yo")), entries[0].messages)
        assertTrue(entries[1].messages.isEmpty())
    }
}
