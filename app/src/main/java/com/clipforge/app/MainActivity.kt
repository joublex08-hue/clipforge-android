
package com.clipforge.app

import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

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
    var currentScreen by remember { mutableStateOf("home") }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) videoUri = uri
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = DarkBg,
            surface = CardBg
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = DarkBg
        ) {
            when (currentScreen) {
                "home" -> HomeScreen(
                    onManual = { currentScreen = "editor" },
                    onAI = { currentScreen = "ai" }
                )

                "editor" -> EditorScreen(
                    videoUri = videoUri,
                    onPickVideo = {
                        videoPicker.launch("video/*")
                    },
                    onBack = {
                        currentScreen = "home"
                    }
                )

                "ai" -> AiScreen(
                    onBack = {
                        currentScreen = "home"
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onManual: () -> Unit,
    onAI: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "CLIPFORGE",
            color = Purple,
            fontSize = 28.sp
        )

        Text(
            "YOUR VIDEO CREATION STUDIO",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Create something awesome",
            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        FeatureCard(
            title = "Manual Editor",
            description = "Potong, gabungkan, dan edit video.",
            icon = "✂",
            onClick = onManual
        )

        Spacer(modifier = Modifier.height(14.dp))

        FeatureCard(
            title = "AI Auto Clipper",
            description = "Temukan momen terbaik secara otomatis.",
            icon = "✦",
            onClick = onAI
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "RECENT PROJECTS",
            color = Purple,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(CardBg, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Belum ada proyek video",
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "ClipForge v1.0",
            color = Color.Gray,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Text(icon, color = Purple, fontSize = 28.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Text(title, color = Color.White, fontSize = 19.sp)

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            description,
            color = Color.LightGray,
            fontSize = 13.sp
        )
    }
}


@Composable
fun EditorScreen(
    videoUri: Uri?,
    onPickVideo: () -> Unit,
    onBack: () -> Unit
) {
    var player by remember {
        mutableStateOf<VideoView?>(null)
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "← Kembali",
            color = Purple,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "MANUAL EDITOR",
            color = Color.White,
            fontSize = 25.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(CardBg, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (videoUri == null) {
                Text(
                    "Preview Video",
                    color = Color.LightGray
                )
            } else {
                AndroidView(
                    factory = { context ->
                        VideoView(context).also {
                            player = it
                        }
                    },
                    update = { view ->
                        if (view.tag != videoUri.toString()) {
                            view.tag = videoUri.toString()
                            isPlaying = false
                            view.setVideoURI(videoUri)

                            view.setOnPreparedListener {
                                it.isLooping = true
                                view.start()
                                isPlaying = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    player?.let {
                        if (it.isPlaying) {
                            it.pause()
                            isPlaying = false
                        } else {
                            it.start()
                            isPlaying = true
                        }
                    }
                },
                enabled = videoUri != null && player != null
            ) {
                Text(if (isPlaying) "Pause" else "Play")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPickVideo,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pilih Video")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "TIMELINE",
            color = Purple,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(CardBg, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (videoUri == null)
                    "Belum ada klip"
                else
                    "Video berhasil dimuat",
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Potong", color = Color.White)
            Text("Musik", color = Color.White)
            Text("Teks", color = Color.White)
            Text("Filter", color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export Video (Coming Soon)")
        }
    }
}

@Composable
fun AiScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "← Kembali",
            color = Purple,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "AI AUTO CLIPPER",
            color = Purple,
            fontSize = 25.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Fitur AI sedang dalam pengembangan.",
            color = Color.White,
            fontSize = 16.sp
        )

        Text(
            "Nantinya kamu bisa mencari momen menarik dari video panjang menggunakan AI.",
            color = Color.LightGray
        )
    }
}
