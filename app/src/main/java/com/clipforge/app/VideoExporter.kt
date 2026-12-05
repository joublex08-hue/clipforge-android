package com.clipforge.app

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

object VideoExporter {

    fun export(
        context: Context,
        uri: Uri,
        startMs: Long,
        endMs: Long,
        onComplete: (File) -> Unit,
        onError: (String) -> Unit
    ) {

        try {

            val outputDirectory = File(
                context.getExternalFilesDir(
                    Environment.DIRECTORY_MOVIES
                ) ?: context.filesDir,
                "ClipForge"
            )

            if (!outputDirectory.exists()) {
                outputDirectory.mkdirs()
            }

            val outputFile = File(
                outputDirectory,
                "ClipForge_${System.currentTimeMillis()}.mp4"
            )

            val clippingConfiguration =
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(startMs)
                    .setEndPositionMs(endMs)
                    .build()

            val mediaItem =
                MediaItem.Builder()
                    .setUri(uri)
                    .setClippingConfiguration(
                        clippingConfiguration
                    )
                    .build()

            val editedMediaItem =
                EditedMediaItem.Builder(mediaItem)
                    .build()

            val transformer =
                Transformer.Builder(context)
                    .addListener(
                        object : Transformer.Listener {

                            override fun onCompleted(
                                composition: Composition,
                                exportResult: ExportResult
                            ) {
                                onComplete(outputFile)
                            }

                            override fun onError(
                                composition: Composition,
                                exportResult: ExportResult,
                                exportException: ExportException
                            ) {
                                outputFile.delete()

                                onError(
                                    exportException.message
                                        ?: "Unknown export error"
                                )
                            }
                        }
                    )
                    .build()

            transformer.start(
                editedMediaItem,
                outputFile.absolutePath
            )

        } catch (e: Exception) {

            onError(
                e.message ?: "Unable to start export"
            )
        }
    }
}