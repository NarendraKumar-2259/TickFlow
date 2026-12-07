package com.tickflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.tickflow.app.ui.TickFlowApp
import com.tickflow.core.designsystem.theme.TickFlowTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single activity. Draws edge to edge with light (white) system-bar icons, because the app
 * is dark only; screens handle insets themselves.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            TickFlowTheme {
                TickFlowApp()
            }
        }
    }
}
