package com.example.proyecto_cookingathome

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme
import java.io.File

// Data classes para fotos y videos
data class FotoItem(
    val idFoto: Int,
    val url: String,
    val idReceta: Int?,
    val esPortada: Boolean
)

data class VideoItem(
    val idVideo: Int,
    val url: String,
    val idReceta: Int?
)

class GaleriaActivity : ComponentActivity() {

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Recargar galería después de capturar
            recreate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idUsuario = intent.getIntExtra("idUsuario", -1)
        val nombreUsuario = intent.getStringExtra("nombreUsuario") ?: ""

        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GaleriaScreen(
                        idUsuario = idUsuario,
                        nombreUsuario = nombreUsuario,
                        onOpenCamera = {
                            val intent = Intent(this, CameraActivity::class.java)
                            cameraLauncher.launch(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun GaleriaScreen(
    idUsuario: Int = -1,
    nombreUsuario: String = "",
    onOpenCamera: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // ✅ OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    // Estados para fotos y videos
    var listaFotos by remember { mutableStateOf(listOf<FotoItem>()) }
    var listaVideos by remember { mutableStateOf(listOf<VideoItem>()) }

    // Estados para modo eliminar
    var modoEliminar by remember { mutableStateOf(false) }
    var fotoSeleccionada by remember { mutableStateOf<FotoItem?>(null) }
    var videoSeleccionado by remember { mutableStateOf<VideoItem?>(null) }
    var mostrarDialogoConfirmacion by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }

    // 🆕 NUEVOS ESTADOS PARA VER/REPRODUCIR
    var fotoParaVer by remember { mutableStateOf<FotoItem?>(null) }
    var videoParaVer by remember { mutableStateOf<VideoItem?>(null) }


    // Función para cargar fotos y videos
    fun cargarGaleria() {
        val dbManager = DBManager(context)
        dbManager.abrir()

        // Cargar TODAS las fotos (con o sin receta)
        val cursorFotos = dbManager.obtenerTodasLasFotos()
        val fotos = mutableListOf<FotoItem>()
        cursorFotos?.let {
            while (it.moveToNext()) {
                val idFoto = it.getInt(it.getColumnIndexOrThrow("idFoto"))
                val url = it.getString(it.getColumnIndexOrThrow("url"))
                val idRecetaIndex = it.getColumnIndexOrThrow("idReceta")
                val idReceta = if (it.isNull(idRecetaIndex)) null else it.getInt(idRecetaIndex)
                val esPortada = it.getInt(it.getColumnIndexOrThrow("esPortada")) == 1

                fotos.add(FotoItem(idFoto, url, idReceta, esPortada))
            }
            it.close()
        }
        listaFotos = fotos

        // Cargar TODOS los videos
        val cursorVideos = dbManager.obtenerTodosLosVideos()
        val videos = mutableListOf<VideoItem>()
        cursorVideos?.let {
            while (it.moveToNext()) {
                val idVideo = it.getInt(it.getColumnIndexOrThrow("idVideo"))
                val url = it.getString(it.getColumnIndexOrThrow("url"))
                val idRecetaIndex = it.getColumnIndexOrThrow("idReceta")
                val idReceta = if (it.isNull(idRecetaIndex)) null else it.getInt(idRecetaIndex)

                videos.add(VideoItem(idVideo, url, idReceta))
            }
            it.close()
        }
        listaVideos = videos

        dbManager.cerrar()
    }

    // Cargar al iniciar
    LaunchedEffect(Unit) {
        cargarGaleria()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ✅ FONDO DINÁMICO
        Image(
            painter = painterResource(id = fondoRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Fondo extra
        Image(
            painter = painterResource(id = R.drawable.fondo_extra),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // ========== TÍTULO ==========
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "galeria"),
                    color = colorTexto,
                    style = TextStyle(
                        fontSize = 42.sp,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                )
            }

            // Mensaje en modo eliminar
            if (modoEliminar) {
                Text(
                    text = "Seleccione el archivo que desea eliminar",
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // ========== SECCIÓN FOTOS ==========
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "fotos"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colorTexto,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            if (listaFotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "No_foto"),
                        color = colorTexto,
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listaFotos) { foto ->
                        TarjetaFoto(
                            foto = foto,
                            modoEliminar = modoEliminar,
                            onClick = {
                                if (modoEliminar) {
                                    fotoSeleccionada = foto

                                    // Verificar si está en uso
                                    val dbManager = DBManager(context)
                                    dbManager.abrir()
                                    val enUso = dbManager.fotoEstaEnUso(foto.idFoto)
                                    dbManager.cerrar()

                                    if (enUso) {
                                        mensajeError = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_foto_eliminar")
                                        mostrarDialogoConfirmacion = false
                                    } else {
                                        mostrarDialogoConfirmacion = true
                                    }
                                } else {
                                    // 🟢 MODO VER FOTO
                                    fotoParaVer = foto
                                }
                            }
                        )
                    }
                }
            }

            // ========== SECCIÓN VIDEOS ==========
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "videos"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colorTexto,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
            )

            if (listaVideos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_video"),
                        color = colorTexto,
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listaVideos) { video ->
                        TarjetaVideo(
                            video = video,
                            modoEliminar = modoEliminar,
                            onClick = {
                                if (modoEliminar) {
                                    videoSeleccionado = video

                                    // Verificar si está en uso
                                    val dbManager = DBManager(context)
                                    dbManager.abrir()
                                    val enUso = dbManager.videoEstaEnUso(video.idVideo)
                                    dbManager.cerrar()

                                    if (enUso) {
                                        mensajeError = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_video_eliminar")
                                        mostrarDialogoConfirmacion = false
                                    } else {
                                        mostrarDialogoConfirmacion = true
                                    }
                                } else {
                                    // 🟢 MODO REPRODUCIR VIDEO
                                    videoParaVer = video
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // Espacio para botones
        }

        // ========== BARRA DE BOTONES INFERIOR ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.9f))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón REGRESAR
            Image(
                painter = painterResource(id = R.drawable.regresar),
                contentDescription = "Regresar",
                modifier = Modifier
                    .size(70.dp)
                    .clickable {
                        if (modoEliminar) {
                            modoEliminar = false
                        } else {
                            (context as? Activity)?.finish()
                        }
                    }
            )

            // Botón ELIMINAR
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        if (modoEliminar) Color(0xFFFFCCCC) else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = if (modoEliminar) 2.dp else 0.dp,
                        color = if (modoEliminar) Color.Red else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.icono_eliminar),
                    contentDescription = "Eliminar",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clickable {
                            if (listaFotos.isEmpty() && listaVideos.isEmpty()) {
                                android.widget.Toast
                                    .makeText(
                                        context,
                                        "No hay archivos para eliminar",
                                        android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                            } else {
                                modoEliminar = !modoEliminar
                            }
                        }
                )
            }

            // Botón AGREGAR
            Image(
                painter = painterResource(id = R.drawable.icono_agregar),
                contentDescription = "Agregar",
                modifier = Modifier
                    .size(70.dp)
                    .clickable {
                        onOpenCamera()
                    }
            )
        }

        // ========== DIÁLOGO DE CONFIRMACIÓN ELIMINAR ==========
        if (mostrarDialogoConfirmacion && (fotoSeleccionada != null || videoSeleccionado != null)) {
            AlertDialog(
                onDismissRequest = {
                    mostrarDialogoConfirmacion = false
                    fotoSeleccionada = null
                    videoSeleccionado = null
                },
                title = {
                    Text("¿Eliminar archivo?", fontWeight = FontWeight.Bold)
                },
                text = {
                    Text("Este archivo se eliminará permanentemente.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val dbManager = DBManager(context)
                            dbManager.abrir()

                            var resultado = false

                            if (fotoSeleccionada != null) {
                                // Eliminar foto físicamente y de BD
                                resultado = dbManager.eliminarFotoCompleta(fotoSeleccionada!!.idFoto, context)
                            } else if (videoSeleccionado != null) {
                                // Eliminar video físicamente y de BD
                                resultado = dbManager.eliminarVideoCompleto(videoSeleccionado!!.idVideo, context)
                            }

                            dbManager.cerrar()

                            if (resultado) {
                                android.widget.Toast.makeText(
                                    context,
                                    "✅ Archivo eliminado",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                                cargarGaleria()
                            } else {
                                android.widget.Toast.makeText(
                                    context,
                                    "❌ Error al eliminar",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }

                            mostrarDialogoConfirmacion = false
                            fotoSeleccionada = null
                            videoSeleccionado = null
                            modoEliminar = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Eliminar", color = Color.White)
                    }
                },
                dismissButton = {
                    Button(onClick = {
                        mostrarDialogoConfirmacion = false
                        fotoSeleccionada = null
                        videoSeleccionado = null
                    }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // ========== DIÁLOGO DE ERROR ==========
        if (mensajeError.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { mensajeError = "" },
                title = { Text("❌ No se puede eliminar", fontWeight = FontWeight.Bold) },
                text = { Text(mensajeError) },
                confirmButton = {
                    Button(onClick = { mensajeError = "" }) {
                        Text("Aceptar")
                    }
                }
            )
        }// 🆕 ========== DIÁLOGO VER FOTO ==========
        if (fotoParaVer != null) {
            AlertDialog(
                onDismissRequest = { fotoParaVer = null },
                title = {
                    Text(
                        text = if (fotoParaVer!!.esPortada) "📸 Foto (Portada)" else "📸 Foto",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = Uri.parse(fotoParaVer!!.url),
                            contentDescription = "Vista completa",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { fotoParaVer = null }) {
                        Text("Cerrar")
                    }
                }
            )
        }

        // 🆕 ========== DIÁLOGO REPRODUCIR VIDEO ==========
        if (videoParaVer != null) {
            AlertDialog(
                onDismissRequest = { videoParaVer = null },
                title = { Text("🎥 Video", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Mostrar ruta del video
                        Text(
                            text = "Video guardado",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botón para reproducir con app externa
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(videoParaVer!!.url), "video/*")
                                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                }

                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "No se encontró una app para reproducir videos",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDAA520)
                            )
                        ) {
                            Text("▶️ Reproducir video")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Se abrirá con la app de video del dispositivo",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { videoParaVer = null }) {
                        Text("Cerrar")
                    }
                }
            )
        }
    }
}

@Composable
fun TarjetaFoto(
    foto: FotoItem,
    modoEliminar: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() }
            .border(
                width = if (modoEliminar) 3.dp else 1.dp,
                color = if (modoEliminar) Color.Red else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .background(Color.White, RoundedCornerShape(8.dp))
    ) {
        AsyncImage(
            model = Uri.parse(foto.url),
            contentDescription = "Foto",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Indicador si es portada
        if (foto.esPortada) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Portada",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun TarjetaVideo(
    video: VideoItem,
    modoEliminar: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() }
            .border(
                width = if (modoEliminar) 3.dp else 1.dp,
                color = if (modoEliminar) Color.Red else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .background(Color(0xFF424242), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Ícono de play
        Icon(
            painter = painterResource(id = R.drawable.icono_favorito), // Usa un ícono temporal
            contentDescription = "Video",
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}
//------------------------------------------
