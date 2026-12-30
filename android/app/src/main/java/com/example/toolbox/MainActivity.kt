package com.example.toolbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.toolbox.core.ToolboxTheme

/** The only activity. [screen] is "home", "settings" or a tool's id. */
class MainActivity : ComponentActivity() {
    private val updater get() = (application as App).updater

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToolboxTheme {
                var screen by rememberSaveable { mutableStateOf("home") }
                BackHandler(screen != "home") { screen = "home" }
                val tool = tools.find { it.id == screen }
                when {
                    tool != null -> tool.Screen(back = { screen = "home" })
                    screen == "settings" -> SettingsScreen(updater, back = { screen = "home" })
                    else -> HomeScreen(updater, open = { screen = it })
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        updater.checkIfDue()
    }

    override fun onResume() {
        super.onResume()
        updater.onResume()
    }
}
