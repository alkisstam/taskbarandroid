package com.alkisstam.taskbar.service

import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class DockState(
    val running: Boolean = false,
    val visible: Boolean = false,
    val panelOpen: Boolean = false,
    val menuOpen: Boolean = false,
    val iconsPillVisible: Boolean = false
)

// The live dock, for MainActivity: its TaskbarViewModel is a separate instance from the service's.
@Singleton
class DockStatus @Inject constructor() {
    val state = MutableStateFlow(DockState())

    // Screen position of touches that an open dock takes from the app underneath.
    val touches = MutableSharedFlow<IntOffset>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
}
