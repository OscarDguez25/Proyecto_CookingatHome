package com.example.proyecto_cookingathome

import android.app.Activity
import android.content.Intent // agregar import
import android.os.Bundle
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import coil3.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.border
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme
import java.text.SimpleDateFormat
import java.util.*

class VerRecetaActivity : ComponentActivity() {

    private val galeriaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Recargar para mostrar nuevas fotos/videos
            recreate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idReceta = intent.getIntExtra("idReceta", -1)
        val idUsuario = intent.getIntExtra("idUsuario", -1)
        val nombreUsuario = intent.getStringExtra("nombreUsuario") ?: ""
        val origen = intent.getStringExtra("origen") ?: "biblioteca" // Por defecto biblioteca

        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VerRecetaScreen(
                        idReceta = idReceta,
                        idUsuario = idUsuario,
                        nombreUsuario = nombreUsuario,
                        origen = origen,
                        onOpenGaleria = {
                            val intent = Intent(this, GaleriaActivity::class.java)
                            intent.putExtra("idUsuario", idUsuario)
                            intent.putExtra("nombreUsuario", nombreUsuario)
                            galeriaLauncher.launch(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun VerRecetaScreen(
    idReceta: Int = -1,
    idUsuario: Int = -1,
    nombreUsuario: String = "",
    origen: String = "biblioteca",
    onOpenGaleria: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    // Estados para los datos de la receta
    var nombreReceta by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var pasosPreparacion by remember { mutableStateOf("") }
    var tiempoPreparacion by remember { mutableStateOf("") }
    var tipoPlatillo by remember { mutableStateOf("") }
    var listaIngredientes by remember { mutableStateOf(listOf<Ingrediente>()) }

    // Estados para modo edición
    var modoEditar by remember { mutableStateOf(false) }

    // Estado para favoritos (solo cuando origen es búsqueda)
    var esFavorito by remember { mutableStateOf(false) }

    // Estados para agregar ingrediente (solo en modo editar)
    var nombreIngrediente by remember { mutableStateOf("") }
    var cantidadIngrediente by remember { mutableStateOf("") }
    var unidadIngrediente by remember { mutableStateOf("") }
    var mostrarDialogoIngrediente by remember { mutableStateOf(false) }

    // 🆕 ESTADOS PARA MULTIMEDIA
    var fotoPortada by remember { mutableStateOf<FotoItem?>(null) }
    var fotosReferencia by remember { mutableStateOf(listOf<FotoItem>()) }
    var videosReferencia by remember { mutableStateOf(listOf<VideoItem>()) }

    // 🆕 Estados para diálogos de multimedia
    var mostrarDialogoSeleccion by remember { mutableStateOf(false) }
    var tipoSeleccion by remember { mutableStateOf("") } // "portada" o "referencia"
    var mostrarSelectorGaleria by remember { mutableStateOf(false) }
    var fotosDisponibles by remember { mutableStateOf(listOf<FotoItem>()) }
    var videosDisponibles by remember { mutableStateOf(listOf<VideoItem>()) }
    var fotoParaVer by remember { mutableStateOf<FotoItem?>(null) }

    // 🆕 Función para cargar multimedia disponible
    fun cargarMultimedia() {
        val dbManager = DBManager(context)
        dbManager.abrir()

        val cursorFotos = dbManager.obtenerFotosSinReceta()
        val fotos = mutableListOf<FotoItem>()
        cursorFotos?.let {
            while (it.moveToNext()) {
                val idFoto = it.getInt(it.getColumnIndexOrThrow("idFoto"))
                val url = it.getString(it.getColumnIndexOrThrow("url"))
                val esPortada = it.getInt(it.getColumnIndexOrThrow("esPortada")) == 1
                fotos.add(FotoItem(idFoto, url, null, esPortada))
            }
            it.close()
        }
        fotosDisponibles = fotos

        val cursorVideos = dbManager.obtenerVideosSinReceta()
        val videos = mutableListOf<VideoItem>()
        cursorVideos?.let {
            while (it.moveToNext()) {
                val idVideo = it.getInt(it.getColumnIndexOrThrow("idVideo"))
                val url = it.getString(it.getColumnIndexOrThrow("url"))
                videos.add(VideoItem(idVideo, url, null))
            }
            it.close()
        }
        videosDisponibles = videos

        dbManager.cerrar()
    }

    // Cargar datos de la receta
    LaunchedEffect(idReceta) {
        if (idReceta != -1) {
            val dbManager = DBManager(context)
            dbManager.abrir()

            // Obtener receta
            val cursorReceta = dbManager.obtenerRecetaPorId(idReceta)
            cursorReceta?.let {
                if (it.moveToFirst()) {
                    nombreReceta = it.getString(it.getColumnIndexOrThrow("nombre"))
                    descripcion = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                    pasosPreparacion = it.getString(it.getColumnIndexOrThrow("pasosPreparacion")) ?: ""
                    tiempoPreparacion = it.getString(it.getColumnIndexOrThrow("tiempoPreparacion")) ?: ""
                    tipoPlatillo = it.getString(it.getColumnIndexOrThrow("tipoPlatillo")) ?: ""
                }
                it.close()
            }

            // Obtener ingredientes
            val cursorIng = dbManager.obtenerIngredientesPorReceta(idReceta)
            val ingredientes = mutableListOf<Ingrediente>()
            cursorIng?.let {
                while (it.moveToNext()) {
                    val nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                    val cantidad = it.getString(it.getColumnIndexOrThrow("cantidad"))
                    val unidad = it.getString(it.getColumnIndexOrThrow("unidadMedida"))
                    ingredientes.add(Ingrediente(nombre, cantidad, unidad))
                }
                it.close()
            }
            listaIngredientes = ingredientes

            // 🆕 Obtener foto de PORTADA
            val cursorPortada = dbManager.obtenerFotoPortada(idReceta)
            cursorPortada?.let {
                if (it.moveToFirst()) {
                    val idFoto = it.getInt(it.getColumnIndexOrThrow("idFoto"))
                    val url = it.getString(it.getColumnIndexOrThrow("url"))
                    fotoPortada = FotoItem(idFoto, url, idReceta, true)
                }
                it.close()
            }

            // 🆕 Obtener fotos de REFERENCIA (no portada)
            val cursorFotosRef = dbManager.obtenerFotosReferencia(idReceta)
            val fotosRef = mutableListOf<FotoItem>()
            cursorFotosRef?.let {
                while (it.moveToNext()) {
                    val idFoto = it.getInt(it.getColumnIndexOrThrow("idFoto"))
                    val url = it.getString(it.getColumnIndexOrThrow("url"))
                    fotosRef.add(FotoItem(idFoto, url, idReceta, false))
                }
                it.close()
            }
            fotosReferencia = fotosRef

            // 🆕 Obtener VIDEOS de la receta
            val cursorVideos = dbManager.obtenerVideosPorReceta(idReceta)
            val videos = mutableListOf<VideoItem>()
            cursorVideos?.let {
                while (it.moveToNext()) {
                    val idVideo = it.getInt(it.getColumnIndexOrThrow("idVideo"))
                    val url = it.getString(it.getColumnIndexOrThrow("url"))
                    videos.add(VideoItem(idVideo, url, idReceta))
                }
                it.close()
            }
            videosReferencia = videos

            // Verificar si es favorito (solo si viene de búsqueda)
            if (origen == "busqueda") {
                esFavorito = dbManager.esFavorito(idUsuario, idReceta)
            }

            dbManager.cerrar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ✅ FONDO DINÁMICO
        Image(
            painter = painterResource(id = fondoRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Fondo de receta
        Image(
            painter = painterResource(id = R.drawable.fondo_receta),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // 🆕 ========== PORTADA (FOTO) ==========
            Box(
                modifier = Modifier
                    .width(250.dp)
                    .height(200.dp)
                    .then(
                        if (modoEditar && origen == "biblioteca") {
                            Modifier.clickable {
                                tipoSeleccion = "portada"
                                mostrarDialogoSeleccion = true
                            }
                        } else Modifier
                    )
                    .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fotoPortada != null) {
                    // Mostrar foto de portada
                    if (fotoPortada!!.url.startsWith("drawable://")) {
                        // Es el icono por defecto
                        Image(
                            painter = painterResource(id = R.drawable.icono_marco),
                            contentDescription = "Portada",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Es una foto real
                        AsyncImage(
                            model = Uri.parse(fotoPortada!!.url),
                            contentDescription = "Portada",
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    if (!modoEditar) {
                                        fotoParaVer = fotoPortada
                                    }
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                } else {
                    // Sin portada
                    Image(
                        painter = painterResource(id = R.drawable.icono_marco),
                        contentDescription = "Sin portada",
                        modifier = Modifier.size(100.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // Indicador en modo edición
                if (modoEditar && origen == "biblioteca") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color(0xFFDAA520), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "Toca para cambiar",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TÍTULO DE LA RECETA
            if (modoEditar) {
                TextField(
                    value = nombreReceta,
                    onValueChange = { nombreReceta = it },
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        color = colorTexto,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = nombreReceta,
                    fontSize = 24.sp,
                    color = colorTexto,
                    fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // LÍNEA DECORATIVA
            Image(
                painter = painterResource(id = R.drawable.linea_titulo2),
                contentDescription = null,
                modifier = Modifier
                    .width(280.dp)
                    .height(20.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // DESCRIPCIÓN
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "descripcion"),
                fontSize = 20.sp,
                color = colorTexto,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                modifier = Modifier.align(Alignment.Start)
            )

            if (modoEditar) {
                TextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFFFF9E6),
                        unfocusedContainerColor = Color(0xFFFFF9E6)
                    ),
                    maxLines = 5
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                        .heightIn(min = 80.dp)
                ) {
                    Text(
                        text = descripcion.ifEmpty { com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "sin_descripcion")},
                        fontSize = 16.sp,
                        color = if (descripcion.isEmpty()) Color.Gray else Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // INGREDIENTES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "ingredientes"),
                    fontSize = 20.sp,
                    color = colorTexto,
                    fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                )
                if (modoEditar) {
                    Button(
                        onClick = { mostrarDialogoIngrediente = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF8C42)
                        ),
                        modifier = Modifier.size(40.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // LISTA DE INGREDIENTES
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                if (listaIngredientes.isEmpty()) {
                    Text(
                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_ingredientes"),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                } else {
                    listaIngredientes.forEachIndexed { index, ingrediente ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ingrediente.nombre} - ${ingrediente.cantidad} ${ingrediente.unidadMedida}",
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (modoEditar) {
                                Text(
                                    text = "✖",
                                    color = Color.Red,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        listaIngredientes = listaIngredientes.toMutableList().apply {
                                            removeAt(index)
                                        }
                                    }
                                )
                            }
                        }
                        if (index < listaIngredientes.size - 1) {
                            Divider(color = Color.LightGray, thickness = 1.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🆕 ========== FOTOS Y VIDEOS DE REFERENCIA ==========
            if (fotosReferencia.isNotEmpty() || videosReferencia.isNotEmpty() || (modoEditar && origen == "biblioteca")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fotos/Videos de Referencia",
                        fontSize = 20.sp,
                        color = colorTexto,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )

                    // Botón + solo en modo editar
                    if (modoEditar && origen == "biblioteca") {
                        Button(
                            onClick = {
                                tipoSeleccion = "referencia"
                                mostrarDialogoSeleccion = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF8C42)
                            ),
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Mostrar fotos y videos
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    if (fotosReferencia.isEmpty() && videosReferencia.isEmpty()) {
                        Text(
                            "Sin fotos ni videos de referencia",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        // Mostrar fotos
                        fotosReferencia.forEach { foto ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (!modoEditar) {
                                                fotoParaVer = foto
                                            }
                                        }
                                ) {
                                    AsyncImage(
                                        model = Uri.parse(foto.url),
                                        contentDescription = "Foto",
                                        modifier = Modifier
                                            .size(50.dp)
                                            .border(1.dp, Color.Gray, RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("📷 Foto de referencia", fontSize = 16.sp)
                                }

                                // Botón eliminar solo en modo editar
                                if (modoEditar && origen == "biblioteca") {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Eliminar",
                                        tint = Color.Red,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable {
                                                // Liberar foto (poner idReceta en NULL)
                                                val dbManager = DBManager(context)
                                                dbManager.abrir()
                                                dbManager.liberarFotoDeReceta(foto.idFoto)
                                                dbManager.cerrar()

                                                fotosReferencia = fotosReferencia - foto
                                            }
                                    )
                                }
                            }
                            if (fotosReferencia.indexOf(foto) < fotosReferencia.size - 1 || videosReferencia.isNotEmpty()) {
                                Divider(color = Color.LightGray, thickness = 1.dp)
                            }
                        }

                        // Mostrar videos
                        videosReferencia.forEach { video ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (!modoEditar) {
                                                // Reproducir video
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(Uri.parse(video.url), "video/*")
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
                                            }
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(Color.DarkGray, RoundedCornerShape(4.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("▶️", fontSize = 24.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("🎥 Video de referencia", fontSize = 16.sp)
                                }

                                // Botón eliminar solo en modo editar
                                if (modoEditar && origen == "biblioteca") {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Eliminar",
                                        tint = Color.Red,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable {
                                                // Liberar video
                                                val dbManager = DBManager(context)
                                                dbManager.abrir()
                                                dbManager.liberarVideoDeReceta(video.idVideo)
                                                dbManager.cerrar()

                                                videosReferencia = videosReferencia - video
                                            }
                                    )
                                }
                            }
                            if (videosReferencia.indexOf(video) < videosReferencia.size - 1) {
                                Divider(color = Color.LightGray, thickness = 1.dp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }


            // PASOS A PREPARAR
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "pasos_preparar"),
                fontSize = 20.sp,
                color = colorTexto,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                modifier = Modifier.align(Alignment.Start)
            )

            if (modoEditar) {
                TextField(
                    value = pasosPreparacion,
                    onValueChange = { pasosPreparacion = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFFFF9E6),
                        unfocusedContainerColor = Color(0xFFFFF9E6)
                    ),
                    maxLines = 8
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                        .heightIn(min = 120.dp)
                ) {
                    Text(
                        text = pasosPreparacion.ifEmpty { com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "sin_pasos") },
                        fontSize = 16.sp,
                        color = if (pasosPreparacion.isEmpty()) Color.Gray else Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TIEMPO Y TIPO (EN FILA)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // TIEMPO DE PREPARACIÓN
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "tiempo_preparacion"),
                        fontSize = 16.sp,
                        color = colorTexto,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                    if (modoEditar) {
                        TextField(
                            value = tiempoPreparacion,
                            onValueChange = { tiempoPreparacion = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFFF9E6),
                                unfocusedContainerColor = Color(0xFFFFF9E6)
                            )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = tiempoPreparacion.ifEmpty { com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_especificado")},
                                fontSize = 16.sp,
                                color = if (tiempoPreparacion.isEmpty()) Color.Gray else Color.Black
                            )
                        }
                    }
                }

                // TIPO DE PLATILLO
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "tipo_platillo"),
                        fontSize = 16.sp,
                        color = colorTexto,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                    if (modoEditar) {
                        TextField(
                            value = tipoPlatillo,
                            onValueChange = { tipoPlatillo = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFFF9E6),
                                unfocusedContainerColor = Color(0xFFFFF9E6)
                            )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = tipoPlatillo.ifEmpty { com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_especificado")},
                                fontSize = 16.sp,
                                color = if (tipoPlatillo.isEmpty()) Color.Gray else Color.Black
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // BOTONES DE ACCIÓN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // BOTÓN REGRESAR
                Image(
                    painter = painterResource(id = R.drawable.regresar),
                    contentDescription = "Regresar",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            if (modoEditar) {
                                // Cancelar edición y recargar datos
                                modoEditar = false
                                (context as? Activity)?.recreate()
                            } else {
                                (context as? Activity)?.finish()
                            }
                        }
                )

                // BOTÓN EDITAR / GUARDAR (solo si origen es biblioteca)
                // O BOTÓN FAVORITO (solo si origen es búsqueda)
                if (origen == "biblioteca") {
                    // Mostrar botón EDITAR/GUARDAR
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(
                                id = if (modoEditar) R.drawable.icono_guardar else R.drawable.icono_editar
                            ),
                            contentDescription = if (modoEditar) "Guardar" else "Editar",
                            modifier = Modifier
                                .size(80.dp)
                                .clickable {
                                    if (modoEditar) {
                                        // GUARDAR CAMBIOS
                                        if (nombreReceta.isEmpty() || descripcion.isEmpty() ||
                                            pasosPreparacion.isEmpty() || tiempoPreparacion.isEmpty() ||
                                            tipoPlatillo.isEmpty()
                                        ) {
                                            Toast.makeText(
                                                context,
                                                com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "completa_campos"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else if (listaIngredientes.isEmpty()) {
                                            Toast.makeText(
                                                context,
                                                com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "agrega_ingrediente"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            val dbManager = DBManager(context)
                                            dbManager.abrir()

                                            val fechaActual = SimpleDateFormat(
                                                "yyyy-MM-dd HH:mm:ss",
                                                Locale.getDefault()
                                            ).format(Date())

                                            // Actualizar nombre de receta
                                            dbManager.actualizarNombreReceta(idReceta, nombreReceta)

                                            // Actualizar otros campos
                                            val resultado = dbManager.actualizarReceta(
                                                idReceta = idReceta,
                                                nuevaDescripcion = descripcion,
                                                nuevaPreparacion = pasosPreparacion,
                                                nuevoTiempo = tiempoPreparacion,
                                                nuevoTipoPlatillo = tipoPlatillo
                                            )

                                            // Eliminar ingredientes anteriores
                                            val cursorIng = dbManager.obtenerIngredientesPorReceta(idReceta)
                                            cursorIng?.let {
                                                while (it.moveToNext()) {
                                                    val idIng = it.getInt(it.getColumnIndexOrThrow("idIngrediente"))
                                                    dbManager.eliminarIngrediente(idIng)
                                                }
                                                it.close()
                                            }

                                            // Insertar ingredientes nuevos
                                            listaIngredientes.forEach { ingrediente ->
                                                dbManager.insertarIngrediente(
                                                    nombre = ingrediente.nombre,
                                                    cantidad = ingrediente.cantidad,
                                                    unidad = ingrediente.unidadMedida,
                                                    idReceta = idReceta
                                                )
                                            }

                                            // 🆕 Las fotos/videos ya están guardados en tiempo real
                                            // al agregar/eliminar, solo actualizamos sus idReceta

                                            dbManager.cerrar()

                                            if (resultado > 0) {
                                                Toast.makeText(
                                                    context,
                                                    com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "receta_actualizada"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                modoEditar = false
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "error_actualizar"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    } else {
                                        // ACTIVAR MODO EDITAR
                                        modoEditar = true
                                    }
                                }
                        )
                    }
                } else {
                    // Mostrar botón FAVORITO (cuando origen es búsqueda)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (esFavorito) "⭐" else "☆",
                            fontSize = 70.sp,
                            modifier = Modifier.clickable {
                                val dbManager = DBManager(context)
                                dbManager.abrir()

                                if (esFavorito) {
                                    // Quitar de favoritos
                                    dbManager.eliminarFavoritoPorReceta(idUsuario, idReceta)
                                    Toast.makeText(
                                        context,
                                        "❌ Eliminado de favoritos",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    esFavorito = false
                                } else {
                                    // Agregar a favoritos
                                    val fecha = SimpleDateFormat(
                                        "yyyy-MM-dd HH:mm:ss",
                                        Locale.getDefault()
                                    ).format(Date())
                                    dbManager.insertarFavorito(idUsuario, idReceta, fecha)
                                    Toast.makeText(
                                        context,
                                        "✅ Agregado a favoritos",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    esFavorito = true
                                }

                                dbManager.cerrar()
                            }
                        )
                        Text(
                            text = if (esFavorito) com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "favorito_exclamacion") else com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "guardar_pregunta"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (esFavorito) Color(0xFF0000) else colorTexto
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // DIÁLOGO PARA AGREGAR INGREDIENTE
        if (mostrarDialogoIngrediente && modoEditar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoIngrediente = false },
                title = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "agregar_ingrediente")) },
                text = {
                    Column {
                        TextField(
                            value = nombreIngrediente,
                            onValueChange = { nombreIngrediente = it },
                            label = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "nombre")) },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = cantidadIngrediente,
                            onValueChange = { cantidadIngrediente = it },
                            label = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "cantidad")) },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = unidadIngrediente,
                            onValueChange = { unidadIngrediente = it },
                            label = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "unidad")) },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (nombreIngrediente.isNotEmpty() && cantidadIngrediente.isNotEmpty() && unidadIngrediente.isNotEmpty()) {
                                listaIngredientes = listaIngredientes + Ingrediente(
                                    nombreIngrediente,
                                    cantidadIngrediente,
                                    unidadIngrediente
                                )
                                nombreIngrediente = ""
                                cantidadIngrediente = ""
                                unidadIngrediente = ""
                                mostrarDialogoIngrediente = false
                            } else {
                                Toast.makeText(
                                    context,
                                    com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "completa_campos"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "agregar"))
                    }
                },
                dismissButton = {
                    Button(onClick = {
                        mostrarDialogoIngrediente = false
                        nombreIngrediente = ""
                        cantidadIngrediente = ""
                        unidadIngrediente = ""
                    }) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "cancelar"))
                    }
                }
            )
        }

        // 🆕 ========== DIÁLOGO: SELECTOR DE GALERÍA ==========
        if (mostrarDialogoSeleccion && modoEditar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoSeleccion = false },
                title = {
                    Text(
                        text = if (tipoSeleccion == "portada") "Cambiar Foto de Portada" else "Agregar Foto/Video",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text("Elige una opción:")

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                mostrarDialogoSeleccion = false
                                cargarMultimedia()
                                mostrarSelectorGaleria = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            )
                        ) {
                            Text("🖼️ Elegir de galería")
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    Button(onClick = { mostrarDialogoSeleccion = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // 🆕 ========== SELECTOR DE ARCHIVOS DE GALERÍA ==========
        if (mostrarSelectorGaleria && modoEditar) {
            AlertDialog(
                onDismissRequest = { mostrarSelectorGaleria = false },
                title = {
                    Text(
                        if (tipoSeleccion == "portada") "Selecciona una Foto" else "Selecciona Foto o Video",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (fotosDisponibles.isEmpty() && (tipoSeleccion == "portada" || videosDisponibles.isEmpty())) {
                            Text(
                                "No hay archivos disponibles.\nVe a Galería para tomar nuevas fotos/videos.",
                                color = Color.Gray
                            )
                        } else {
                            // Fotos
                            if (fotosDisponibles.isNotEmpty()) {
                                Text("📷 Fotos:", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                fotosDisponibles.forEach { foto ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val dbManager = DBManager(context)
                                                dbManager.abrir()

                                                if (tipoSeleccion == "portada") {
                                                    // Si ya hay portada, liberarla primero
                                                    if (fotoPortada != null && !fotoPortada!!.url.startsWith("drawable://")) {
                                                        dbManager.liberarFotoDeReceta(fotoPortada!!.idFoto)
                                                    }

                                                    // Asignar nueva portada
                                                    dbManager.asignarFotoAReceta(foto.idFoto, idReceta, esPortada = true)
                                                    fotoPortada = FotoItem(foto.idFoto, foto.url, idReceta, true)
                                                } else {
                                                    // Agregar como referencia
                                                    dbManager.asignarFotoAReceta(foto.idFoto, idReceta, esPortada = false)
                                                    fotosReferencia = fotosReferencia + FotoItem(foto.idFoto, foto.url, idReceta, false)
                                                }

                                                dbManager.cerrar()
                                                mostrarSelectorGaleria = false
                                            }
                                            .padding(vertical = 8.dp)
                                            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = Uri.parse(foto.url),
                                            contentDescription = "Foto",
                                            modifier = Modifier
                                                .size(60.dp)
                                                .border(1.dp, Color.Gray, RoundedCornerShape(4.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Toca para seleccionar", fontSize = 14.sp)
                                    }
                                }
                            }

                            // Videos (solo en modo referencia)
                            if (tipoSeleccion == "referencia" && videosDisponibles.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("🎥 Videos:", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                videosDisponibles.forEach { video ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val dbManager = DBManager(context)
                                                dbManager.abrir()
                                                dbManager.asignarVideoAReceta(video.idVideo, idReceta)
                                                dbManager.cerrar()

                                                videosReferencia = videosReferencia + VideoItem(video.idVideo, video.url, idReceta)
                                                mostrarSelectorGaleria = false
                                            }
                                            .padding(vertical = 8.dp)
                                            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .background(Color.DarkGray, RoundedCornerShape(4.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("▶️", fontSize = 24.sp)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Toca para seleccionar", fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    Button(onClick = { mostrarSelectorGaleria = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // 🆕 ========== DIÁLOGO VER FOTO EN GRANDE ==========
        if (fotoParaVer != null) {
            AlertDialog(
                onDismissRequest = { fotoParaVer = null },
                title = {
                    Text(
                        text = if (fotoParaVer!!.esPortada) "📸 Foto de Portada" else "📸 Foto de Referencia",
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
    }
}

@Preview(showBackground = true)
@Composable
fun VerRecetaScreenPreview() {
    Proyecto_CookingatHomeTheme {
        VerRecetaScreen()
    }
}
//------------------------------------------

