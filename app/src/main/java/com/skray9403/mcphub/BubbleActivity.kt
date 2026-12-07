package com.skray9403.mcphub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.skray9403.mcphub.ui.HubScreen
import com.skray9403.mcphub.ui.theme.McpHubTheme

class BubbleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            McpHubTheme {
                HubScreen(isBubbleMode = true)
            }
        }
    }
}
