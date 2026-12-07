package com.skray9403.mcphub.bridge

import android.content.Context
import android.content.Intent
import com.skray9403.mcphub.data.HubRepository
import com.skray9403.mcphub.model.EventKind

/**
 * Fires background commands to Termux via com.termux.RUN_COMMAND without bringing Termux to the foreground.
 * Requires `allow-external-apps = true` in ~/.termux/termux.properties and ~/bin/mcp-ctl installed.
 */
object TermuxBridge {
    private const val TERMUX_PACKAGE = "com.termux"
    private const val RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"
    private const val EXTRA_PATH = "com.termux.RUN_COMMAND_PATH"
    private const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    private const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
    private const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    private const val EXTRA_SESSION_ACTION = "com.termux.RUN_COMMAND_SESSION_ACTION"

    private const val MCP_CTL_PATH = "/data/data/com.termux/files/home/bin/mcp-ctl"
    private const val TERMUX_HOME = "/data/data/com.termux/files/home"

    fun sendMcpCtl(context: Context, action: String): Boolean {
        return try {
            val intent = Intent(ACTION_RUN_COMMAND).apply {
                setClassName(TERMUX_PACKAGE, RUN_COMMAND_SERVICE)
                putExtra(EXTRA_PATH, MCP_CTL_PATH)
                putExtra(EXTRA_ARGUMENTS, arrayOf(action))
                putExtra(EXTRA_WORKDIR, TERMUX_HOME)
                putExtra(EXTRA_BACKGROUND, true)
                putExtra(EXTRA_SESSION_ACTION, "0")
            }
            context.startService(intent)
            val runningHint = when (action) {
                "start", "restart" -> true
                "stop", "panic" -> false
                else -> null
            }
            val controlHint = if (action == "stop" || action == "panic") false else null
            HubRepository.recordEvent(
                title = "mcp-ctl $action",
                message = "Dispatched to Termux in background",
                kind = EventKind.MCP_STATUS,
                mcpRunning = runningHint,
                controlActive = controlHint,
            )
            true
        } catch (t: Throwable) {
            HubRepository.recordEvent(
                title = "Termux bridge error",
                message = t.message ?: "Enable allow-external-apps=true and grant RUN_COMMAND permission",
                kind = EventKind.MCP_STATUS,
            )
            false
        }
    }

    fun openGemini(context: Context): Boolean {
        val pm = context.packageManager
        val candidates = listOf(
            "com.google.android.apps.bard",
            "com.google.android.googlequicksearchbox",
        )
        for (pkg in candidates) {
            val launch = pm.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                return true
            }
        }
        return false
    }
}
