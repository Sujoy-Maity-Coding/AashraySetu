package com.sujoy.aashraysetusuperadmin

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.sujoy.aashraysetusuperadmin.Presentation.Navigation.App
import com.sujoy.aashraysetusuperadmin.ui.theme.SuperAdminAashraySetuTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        setContent {
            SuperAdminAashraySetuTheme {
                val navController = rememberNavController()

                // No root Scaffold here. The old Scaffold added a status bar padding,
                // which left a light strip behind the clock and battery. Each screen
                // (HeroHeader, AppTopBar) already handles status bar and navigation
                // bar insets by itself, so the purple header now draws under the status bar.
                App(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    navController = navController
                )
            }
        }
    }
}