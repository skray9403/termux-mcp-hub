package com.skray9403.mcphub.data

import com.skray9403.mcphub.model.EventKind
import com.skray9403.mcphub.model.HubEvent
import com.skray9403.mcphub.model.HubState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

object HubRepository {
    private val seq = AtomicLong(1L)
    private val _state = MutableStateFlow(HubState())
    val state: StateFlow<HubState> = _state.asStateFlow()

    fun recordEvent(
        title: String,
        message: String,
        kind: EventKind,
        mcpRunning: Boolean? = null,
        controlActive: Boolean? = null,
    ): HubEvent {
        val event = HubEvent(
            id = seq.getAndIncrement(),
            title = title,
            message = message,
            kind = kind,
            timestampMs = System.currentTimeMillis(),
        )
        _state.update { cur ->
            cur.copy(
                mcpRunning = mcpRunning ?: cur.mcpRunning,
                controlActive = controlActive ?: cur.controlActive,
                controlMessage = when {
                    controlActive == true -> message
                    controlActive == false -> ""
                    else -> cur.controlMessage
                },
                lastStatusText = "$title: $message",
                events = (listOf(event) + cur.events).take(60),
            )
        }
        return event
    }

    fun clearEvents() {
        _state.update { it.copy(events = emptyList()) }
    }
}
