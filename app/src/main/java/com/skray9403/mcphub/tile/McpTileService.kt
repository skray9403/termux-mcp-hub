package com.skray9403.mcphub.tile

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.skray9403.mcphub.bridge.TermuxBridge
import com.skray9403.mcphub.data.HubRepository
import com.skray9403.mcphub.notifications.BubbleNotifier

class McpTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileUi()
    }

    override fun onClick() {
        super.onClick()
        val currentlyRunning = HubRepository.state.value.mcpRunning
        val action = if (currentlyRunning) "stop" else "start"
        TermuxBridge.sendMcpCtl(this, action)
        BubbleNotifier.postBubbleUpdate(
            context = this,
            senderName = "MCP Tile",
            messageText = if (action == "start") "Starting MCP server in Termux..." else "Stopping MCP server...",
            autoExpand = false,
        )
        syncTileUi()
    }

    private fun syncTileUi() {
        val tile = qsTile ?: return
        val s = HubRepository.state.value
        tile.state = if (s.mcpRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = when {
            s.controlActive -> "Gemini Active"
            s.mcpRunning -> "Running"
            else -> "Stopped"
        }
        tile.updateTile()
    }

    companion object {
        fun requestRefresh(context: Context) {
            requestListeningState(context, ComponentName(context, McpTileService::class.java))
        }
    }
}
