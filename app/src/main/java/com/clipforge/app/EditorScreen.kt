
package com.clipforge.app

import android.net.Uri
import android.media.MediaPlayer
import android.widget.VideoView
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

@Composable
fun EditorScreen(
    videoUri: Uri?,
    onPickVideo: () -> Unit,
    onBack: () -> Unit
) { 
    val context = localcontext.current
    val purple = Color(0xFF9B83FF)
    val cardBg = Color(0xFF20202A)

    var player by remember {
        mutableStateOf<VideoView?>(null)
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    var mediaPlayer by remember {
        mutableStateOf<MediaPlayer?>(null)
    }

    var isMusicPlaying by remember {
        mutableStateOf(false)
    }

    var musicName by remember {
        mutableStateOf("Belum ada musik")
    }

    val musicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            mediaPlayer?.release()

            val newPlayer = MediaPlayer()
            try {
                newPlayer.setDataSource(
                    androidx.compose.ui.platform.LocalContext.current,
                    uri
                )
                newPlayer.isLooping = true
                newPlayer.setOnPreparedListener {
                    it.start()
                    isMusicPlaying = true
                }
                newPlayer.prepareAsync()
                mediaPlayer = newPlayer
                musicName = "Musik berhasil dipilih"
            } catch (e: Exception) {
                newPlayer.release()
                mediaPlayer = null
                musicName = "Gagal memuat musik"
                isMusicPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "← Kembali",
            color = purple,
            modifier = Modifier.clickable {
                onBack()
            }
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
                .background(cardBg, RoundedCornerShape(16.dp)),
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
            color = purple,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(cardBg, RoundedCornerShape(12.dp)),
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

        Text(
            "MUSIK",
            color = purple,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            musicName,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    musicPicker.launch("audio/*")
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Pilih Musik")
            }

            Button(
                onClick = {
                    mediaPlayer?.let {
                        if (isMusicPlaying) {
                            it.pause()
                            isMusicPlaying = false
                        } else {
                            it.start()
                            isMusicPlaying = true
                        }
                    }
                },
                enabled = mediaPlayer != null,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isMusicPlaying) "Pause" else "Play")
            }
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
