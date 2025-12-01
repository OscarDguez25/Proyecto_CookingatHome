package com.example.proyecto_cookingathome

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import com.example.proyecto_cookingathome.DB.DBManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object VideoRecorderController {
    private var videoCapture: VideoCapture<androidx.camera.video.Recorder>? = null
    private var recording: Recording? = null
    private var context: Context? = null
    private var currentVideoFile: File? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    fun setup(context: Context, videoCapture: VideoCapture<androidx.camera.video.Recorder>) {
        this.context = context
        this.videoCapture = videoCapture
    }

    fun startRecording() {
        val ctx = context ?: return
        val capture = videoCapture ?: return

        // Generar nombre único
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
            .format(System.currentTimeMillis())

        // ✅ GUARDAR EN ALMACENAMIENTO INTERNO
        val videosDir = File(ctx.getExternalFilesDir(null), "videos")
        if (!videosDir.exists()) {
            videosDir.mkdirs()
        }

        currentVideoFile = File(videosDir, "$name.mp4")

        val outputOptions = FileOutputOptions.Builder(currentVideoFile!!).build()

        val recorder = capture.output

        // Iniciar grabación
        recording = recorder.prepareRecording(ctx, outputOptions)
            .start(ContextCompat.getMainExecutor(ctx)) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> {
                        _isRecording.value = true
                        Log.d("VideoRecorder", "Grabación iniciada")
                    }
                    is VideoRecordEvent.Finalize -> {
                        _isRecording.value = false

                        if (!event.hasError()) {
                            val uri = Uri.fromFile(currentVideoFile)

                            // ✅ GUARDAR EN BASE DE DATOS con idReceta = NULL
                            try {
                                val dbManager = DBManager(ctx)
                                dbManager.abrir()

                                val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                    .format(Date())

                                val idVideo = dbManager.insertarVideo(
                                    url = uri.toString(),
                                    idReceta = null,  // NULL porque no está asignado
                                    fecha = fecha
                                )

                                dbManager.cerrar()

                                Log.d("VideoRecorder", "Video guardado: $uri, ID: $idVideo")
                            } catch (e: Exception) {
                                Log.e("VideoRecorder", "Error guardando en BD: ${e.message}")
                            }
                        } else {
                            Log.e("VideoRecorder", "Error en grabación: ${event.error}")
                        }

                        currentVideoFile = null
                    }
                }
            }
    }

    fun stopRecording() {
        recording?.stop()
        recording = null
    }
}