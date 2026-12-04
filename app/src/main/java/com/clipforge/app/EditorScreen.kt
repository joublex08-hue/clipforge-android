
package com.clipforge.app

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun EditorScreen(onBack: () -> Unit) {
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        videoUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101014))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← Kembali")
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "ClipForge Editor",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (videoUri == null) {
                Text(
                    text = "Belum ada video",
                    color = Color.White
                )
            } else {
                AndroidView(
                    factory = { context ->
                        VideoView(context)
                    },
                    update = { view ->
                        if (view.tag != videoUri) {
                            view.tag = videoUri
                            view.setVideoURI(videoUri)
                            view.setOnPreparedListener {
                                it.isLooping = true
                                view.start()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { picker.launch("video/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pilih Video")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "TIMELINE",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .background(Color(0xFF252530)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (videoUri == null)
                    "Timeline kosong"
                else
                    "Video berhasil dimuat",
                color = Color.LightGray
            )
        }
    }
}
