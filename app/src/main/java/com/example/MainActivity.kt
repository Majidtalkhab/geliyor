package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.notifications.NotificationChannels
import com.example.ui.theme.GeliYorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationChannels.ensureChannels(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val targetTab = intent?.getStringExtra(NotificationChannels.EXTRA_TARGET_TAB)
        setContent {
            GeliYorTheme {
                GeliYorApp(initialTargetTab = targetTab)
            }
        }
    }
}
