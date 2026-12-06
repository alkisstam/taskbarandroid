package com.alkisstam.taskbar.viewmodel

import android.app.Notification
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alkisstam.taskbar.data.LiveNotif
import com.alkisstam.taskbar.data.NotificationEntry
import com.alkisstam.taskbar.data.NotificationHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Built by OverlayViewModelFactory inside the overlay service, not by Hilt.
class NotificationHistoryViewModel(
    private val repository: NotificationHistoryRepository
) : ViewModel() {

    val notifications: StateFlow<List<NotificationEntry>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val live: StateFlow<Map<String, LiveNotif>> = repository.live

    val selectedPackage = MutableStateFlow<String?>(null)

    fun sendAction(id: String, action: Notification.Action) = repository.sendAction(id, action)

    fun sendReply(id: String, text: String): Boolean = repository.sendReply(id, text)

    fun open(id: String): Boolean = repository.open(id)

    fun remove(id: String) {
        viewModelScope.launch { repository.remove(id) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }
}
