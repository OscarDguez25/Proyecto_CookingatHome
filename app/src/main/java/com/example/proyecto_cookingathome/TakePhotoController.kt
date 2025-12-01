package com.example.proyecto_cookingathome

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import com.example.proyecto_cookingathome.DB.DBManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object TakePhotoController {
    var imageCapture: ImageCapture? = null
    var context: Context? = null
    var onImageCaptured: ((Uri?) -> Unit)? = null

    fun takePhoto() {
        val imgCapture = imageCapture ?: return
        val ctx = context ?: return

        // Generar nombre único con timestamp
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
            .format(System.currentTimeMillis())

        // ✅ GUARDAR EN ALMACENAMIENTO INTERNO (no en MediaStore)
        val fotosDir = File(ctx.getExternalFilesDir(null), "fotos")
        if (!fotosDir.exists()) {
            fotosDir.mkdirs()
        }

        val photoFile = File(fotosDir, "$name.jpg")

        val outputOptions = ImageCapture.OutputFileOptions
            .Builder(photoFile)
            .build()

        // Tomar foto
        imgCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(ctx),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val uri = Uri.fromFile(photoFile)

                    // ✅ GUARDAR EN BASE DE DATOS con idReceta = NULL
                    try {
                        val dbManager = DBManager(ctx)
                        dbManager.abrir()

                        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                            .format(Date())

                        val idFoto = dbManager.insertarFoto(
                            url = uri.toString(),
                            idReceta = null,  // NULL porque no está asignada
                            esPortada = false,
                            fecha = fecha
                        )

                        dbManager.cerrar()

                        Log.d("TakePhoto", "Foto guardada: $uri, ID: $idFoto")
                        onImageCaptured?.invoke(uri)
                    } catch (e: Exception) {
                        Log.e("TakePhoto", "Error guardando en BD: ${e.message}")
                        onImageCaptured?.invoke(null)
                    }
                }

                override fun onError(exc: ImageCaptureException) {
                    Log.e("TakePhoto", "Error capturando foto: ${exc.message}")
                    onImageCaptured?.invoke(null)
                }
            }
        )
    }
}