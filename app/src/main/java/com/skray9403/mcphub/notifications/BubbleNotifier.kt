package com.skray9403.mcphub.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.skray9403.mcphub.BubbleActivity
import com.skray9403.mcphub.MainActivity
import com.skray9403.mcphub.R
import com.skray9403.mcphub.data.HubRepository

object BubbleNotifier {
    const val CHANNEL_ID = "mcp_hub_bubbles"
    const val SHORTCUT_ID = "mcp_hub_feed"
    const val NOTIFICATION_ID = 9403

    fun ensureChannelAndShortcut(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val existing = nm.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MCP & CI Live Bubble",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Messaging-style bubble flyouts for Termux MCP, jobs, and GitHub CI"
                setAllowBubbles(true)
            }
            nm.createNotificationChannel(channel)
        }

        val icon = IconCompat.createWithResource(context, R.drawable.ic_tile_mcp)
        val person = Person.Builder()
            .setName("MCP Hub")
            .setIcon(icon)
            .setImportant(true)
            .build()

        val shortcut = ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel("MCP Hub")
            .setLongLabel("Termux MCP & CI Live Feed")
            .setIcon(icon)
            .setLongLived(true)
            .setPerson(person)
            .setIntent(
                Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                }
            )
            .build()
        ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
    }

    fun postBubbleUpdate(
        context: Context,
        senderName: String,
        messageText: String,
        autoExpand: Boolean = false,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannelAndShortcut(context)

        val bubbleIntent = Intent(context, BubbleActivity::class.java)
        val bubblePendingIntent = PendingIntent.getActivity(
            context,
            0,
            bubbleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val icon = IconCompat.createWithResource(context, R.drawable.ic_tile_mcp)
        val sender = Person.Builder()
            .setName(senderName)
            .setIcon(icon)
            .setImportant(true)
            .build()

        val style = NotificationCompat.MessagingStyle(sender)
            .setConversationTitle("Termux MCP Hub")

        val recent = HubRepository.state.value.events.take(4).reversed()
        if (recent.isEmpty()) {
            style.addMessage(messageText, System.currentTimeMillis(), sender)
        } else {
            recent.forEach { ev ->
                val p = Person.Builder().setName(ev.kind.label).setIcon(icon).build()
                style.addMessage("${ev.title}: ${ev.message}", ev.timestampMs, p)
            }
        }

        val bubbleMeta = NotificationCompat.BubbleMetadata.Builder(bubblePendingIntent, icon)
            .setDesiredHeight(520)
            .setAutoExpandBubble(autoExpand)
            .setSuppressNotification(false)
            .build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_mcp)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setShortcutId(SHORTCUT_ID)
            .setStyle(style)
            .setContentIntent(contentPendingIntent)
            .setBubbleMetadata(bubbleMeta)
            .setOnlyAlertOnce(false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
