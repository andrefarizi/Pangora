package com.pangora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pangora.app.core.designsystem.theme.PangoraTheme
import com.pangora.app.navigation.PangoraApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PangoraTheme(dynamicColor = false) {
                PangoraApp()
            }
        }
    }
}
