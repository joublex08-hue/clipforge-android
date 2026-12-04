
package com.clipforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBg = Color(0xFF101014)
private val CardBg = Color(0xFF20202A)
private val Purple = Color(0xFF9B83FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ClipForgeApp()
        }
    }
}

@Composable
fun ClipForgeApp() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = DarkBg,
            surface = CardBg
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {

                // HEADER
                Text(
                    text = "CLIPFORGE",
                    color = Purple,
                    fontSize = 28.sp
                )

                Text(
                    text = "YOUR VIDEO CREATION STUDIO",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "Create something awesome",
                    color = Color.White,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // MANUAL EDITOR
                FeatureCard(
                    title = "Manual Editor",
                    description = "Potong, gabungkan, dan edit video.",
                    icon = "✂"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // AI AUTO CLIPPER
                FeatureCard(
                    title = "AI Auto Clipper",
                    description = "Temukan momen terbaik secara otomatis.",
                    icon = "✦"
                )

                Spacer(modifier = Modifier.height(28.dp))

                // RECENT PROJECTS
                Text(
                    text = "RECENT PROJECTS",
                    color = Purple,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            CardBg,
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada proyek video",
                        color = Color.LightGray
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "ClipForge v1.0",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }
        }
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                CardBg,
                RoundedCornerShape(18.dp)
            )
            .padding(20.dp)
    ) {
        Text(
            text = icon,
            color = Purple,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 19.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = description,
            color = Color.LightGray,
            fontSize = 13.sp
        )
    }
}
