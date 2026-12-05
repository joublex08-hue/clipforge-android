package com.clipforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val colors = darkColorScheme(
                primary = Color(0xFFFF3030),
                background = Color(0xFF080808),
                surface = Color(0xFF151515),
                secondary = Color(0xFFFF5555)
            )

            MaterialTheme(colorScheme = colors) {
                Surface {
                    EditorScreen()
                }
            }
        }
    }
}