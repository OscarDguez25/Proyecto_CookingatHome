package com.example.proyecto_cookingathome

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

class CameraActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Solicitar permisos
        val permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions[Manifest.permission.CAMERA] != true ||
                permissions[Manifest.permission.RECORD_AUDIO] != true) {
                // Si no se otorgan permisos, cerrar activity
                finish()
            }
        }

        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        )

        setContent {
            Proyecto_CookingatHomeTheme {
                CameraScreen(
                    onBack = { finish() },
                    onPhotoCaptured = {
                        // Foto capturada exitosamente, regresar a galería
                        setResult(RESULT_OK)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoCaptured: () -> Unit
) {
    val isRecording by VideoRecorderController.isRecording.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Preview de cámara (pantalla completa)
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onImageCaptured = { uri ->
                if (uri != null) {
                    onPhotoCaptured()
                }
            }
        )

        // ========== CONTROLES SUPERIORES ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Regresar
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }

            // Indicador de grabación
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .background(Color.Red, CircleShape)
                        .size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }
        }

        // ========== CONTROLES INFERIORES ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Video
            FloatingActionButton(
                onClick = {
                    if (isRecording) {
                        VideoRecorderController.stopRecording()
                    } else {
                        VideoRecorderController.startRecording()
                    }
                },
                containerColor = if (isRecording) Color.Red else Color(0xFFDAA520),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Videocam,
                    contentDescription = if (isRecording) "Detener video" else "Grabar video",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Botón Foto (más grande, central)
            FloatingActionButton(
                onClick = { TakePhotoController.takePhoto() },
                containerColor = Color.White,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Camera,
                    contentDescription = "Tomar foto",
                    tint = Color.Black,
                    modifier = Modifier.size(40.dp)
                )
            }

            // Espaciador para balance visual
            Spacer(modifier = Modifier.size(64.dp))
        }
    }
}