package com.skray9403.mcphub.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.skray9403.mcphub.data.HubRepository
import com.skray9403.mcphub.model.HubEventParser
import com.skray9403.mcphub.notifications.BubbleNotifier
import com.skray9403.mcphub.tile.McpTileService

/**
 * Receives live status pushes from Termux (`am broadcast -a com.skray9403.mcphub.EVENT ...`).
 * Extras:
 *   --es title "Build green"
 *   --es message "spacetravel-link APK ready"
 *   --es kind "ci" | "job" | "mcp" | "control"
 *   --ez running true|false (optional)
 *   --ez control true|false (optional)
 */
class McpEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_EVENT) return
        val title = intent.getStringExtra("title") ?: "Termux Update"
        val message = intent.getStringExtra("message") ?: "Completed"
        val kind = HubEventParser.parseKind(intent.getStringExtra("kind"))
        val mcpRunning = if (intent.hasExtra("running")) intent.getBooleanExtra("running", false) else null
        val controlActive = if (intent.hasExtra("control")) intent.getBooleanExtra("control", false) else null

        HubRepository.recordEvent(
            title = title,
            message = message,
            kind = kind,
            mcpRunning = mcpRunning,
            controlActive = controlActive,
        )
        BubbleNotifier.postBubbleUpdate(
            context = context,
            senderName = kind.label,
            messageText = "$title — $message",
            autoExpand = false,
        )
        McpTileService.requestRefresh(context)
    }

    companion object {
        const val ACTION_EVENT = "com.skray9403.mcphub.EVENT"
    }
}
