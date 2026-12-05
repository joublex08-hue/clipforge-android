package com.clipforge.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
fun EditorScreen() {

    val context = LocalContext.current

    var videoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var durationMs by remember {
        mutableLongStateOf(0L)
    }

    var startMs by remember {
        mutableLongStateOf(0L)
    }

    var endMs by remember {
        mutableLongStateOf(0L)
    }

    var exportStatus by remember {
        mutableStateOf("Ready")
    }

    var isExporting by remember {
        mutableStateOf(false)
    }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(player) {

        val listener = object : Player.Listener {

            override fun onPlaybackStateChanged(
                playbackState: Int
            ) {
                if (playbackState == Player.STATE_READY) {

                    val duration = player.duration

                    if (duration > 0) {
                        durationMs = duration
                        endMs = duration
                    }
                }
            }
        }

        player.addListener(listener)

        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(videoUri) {

        val uri = videoUri ?: return@LaunchedEffect

        durationMs = 0L
        startMs = 0L
        endMs = 0L

        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = false
    }

    val videoPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                videoUri = uri

                try {
                    context.contentResolver
                        .takePersistableUriPermission(
                            uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                } catch (_: Exception) {
                    // Temporary access is still usable
                }
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "CLIPFORGE",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFFFF3030)
        )

        Text(
            text = "VIDEO EDITOR",
            color = Color.Gray
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                videoPicker.launch(arrayOf("video/*"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("IMPORT VIDEO")
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Color.Black)
        ) {

            if (videoUri != null) {

                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            this.player = player
                            useController = true
                        }
                    },
                    update = {
                        it.player = player
                    },
                    modifier = Modifier.fillMaxSize()
                )

            } else {

                Text(
                    text = "No video selected",
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "VIDEO TIMELINE",
            color = Color(0xFFFF4545),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Start: ${startMs / 1000}s",
            color = Color.White
        )

        if (durationMs >= 1000L) {

            Slider(
                value = startMs.toFloat(),
                onValueChange = {
                    startMs = it.toLong()
                        .coerceIn(0L, (endMs - 1000L).coerceAtLeast(0L))
                },
                valueRange = 0f..(endMs - 1000L)
                    .coerceAtLeast(0L).toFloat()
            )

            Text(
                text = "End: ${endMs / 1000}s",
                color = Color.White
            )

            Slider(
                value = endMs.toFloat(),
                onValueChange = {
                    endMs = it.toLong().coerceIn(
                        startMs + 1000L,
                        durationMs
                    )
                },
                valueRange = (startMs + 1000L).toFloat()..
                    durationMs.toFloat()
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                onClick = {
                    if (player.isPlaying) {
                        player.pause()
                    } else if (videoUri != null) {
                        player.play()
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = videoUri != null
            ) {
                Text("PLAY / PAUSE")
            }

            OutlinedButton(
                onClick = {
                    player.seekTo(startMs)
                },
                modifier = Modifier.weight(1f),
                enabled = videoUri != null
            ) {
                Text("START")
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {

                val uri = videoUri ?: return@Button

                if (durationMs < 1000L ||
                    endMs <= startMs
                ) {
                    exportStatus = "Invalid trim selection"
                    return@Button
                }

                isExporting = true
                exportStatus = "Exporting video..."

                VideoExporter.export(
                    context = context,
                    uri = uri,
                    startMs = startMs,
                    endMs = endMs,

                    onComplete = { file ->
                        isExporting = false
                        exportStatus =
                            "Export complete: ${file.name}"
                    },

                    onError = { error ->
                        isExporting = false
                        exportStatus = "Export failed: $error"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = videoUri != null &&
                durationMs >= 1000L &&
                !isExporting
        ) {
            Text(
                if (isExporting) "EXPORTING..."
                else "EXPORT VIDEO"
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = exportStatus,
            color = if (exportStatus.startsWith("Export failed"))
                Color(0xFFFF5555)
            else Color.LightGray
        )

        Spacer(Modifier.height(32.dp))

        Text(
            text = "CLIPFORGE 1.0.0",
            color = Color.Gray
        )
    }
}