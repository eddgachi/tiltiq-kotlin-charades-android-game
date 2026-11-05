package com.example.tiltiq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.tiltiq.ui.navigation.TiltIQNavGraph
import com.example.tiltiq.ui.screens.splash.SplashScreen
import com.example.tiltiq.ui.theme.TiltIQTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiltIQTheme {
                var showBrandedSplash by remember { mutableStateOf(true) }
                if (showBrandedSplash) {
                    SplashScreen(onFinished = { showBrandedSplash = false })
                } else {
                    TiltIQNavGraph()
                }
            }
        }
    }
}
