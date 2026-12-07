package com.skray9403.mcphub.model

import androidx.compose.runtime.Immutable

enum class EventKind(val label: String) {
    MCP_STATUS("MCP"),
    CONTROL("Control"),
    JOB("Termux"),
    CI("GitHub CI"),
    INFO("Info"),
}

@Immutable
data class HubEvent(
    val id: Long,
    val title: String,
    val message: String,
    val kind: EventKind,
    val timestampMs: Long,
)

@Immutable
data class HubState(
    val mcpRunning: Boolean = false,
    val controlActive: Boolean = false,
    val controlMessage: String = "",
    val lastStatusText: String = "Tap Start or toggle the Quick Settings tile",
    val events: List<HubEvent> = emptyList(),
)

object HubEventParser {
    fun parseKind(raw: String?): EventKind = when (raw?.trim()?.lowercase()) {
        "mcp", "mcp_status", "server" -> EventKind.MCP_STATUS
        "control", "control_start", "control_stop", "indicator" -> EventKind.CONTROL
        "job", "job_done", "termux" -> EventKind.JOB
        "ci", "ci_status", "github" -> EventKind.CI
        else -> EventKind.INFO
    }
}
