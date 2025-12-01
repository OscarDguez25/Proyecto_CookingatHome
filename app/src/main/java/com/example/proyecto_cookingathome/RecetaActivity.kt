package com.example.proyecto_cookingathome

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import coil3.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

class RecetaActivity : ComponentActivity() {


    // Launchers para galería
    private val galeriaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            recreate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ RECIBIR EL ID DEL USUARIO
        val idUsuario = intent.getIntExtra("idUsuario", -1)
        intent.putExtra("idUsuario", idUsuario)
        val nombreUsuario = intent.getStringExtra("nombreUsuario") ?: ""

        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RecetaScreen(
                        idUsuario = idUsuario,
                        nombreUsuario = nombreUsuario,
                        onOpenGaleria = {
                            val intent = Intent(this, GaleriaActivity::class.java)
                            intent.putExtra("idUsuario", idUsuario)
                            intent.putExtra("nombreUsuario", nombreUsuario)
                            intent.putExtra("modoSeleccion", true) // 🆕 Modo selección
                            galeriaLauncher.launch(intent)
                        }
                    )
                }
            }
        }
    }
}

// Data class para los ingredientes
data class Ingrediente(
    val nombre: String,
    val cantidad: String,
    val unidadMedida: String
)

@Composable
fun RecetaScreen(
    idUsuario: Int = -1,
    nombreUsuario: String = "",
    onOpenGaleria: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    // Estados del formulario
    var nombreReceta by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var pasosPreparacion by remember { mutableStateOf("") }
    var tiempoPreparacion by remember { mutableStateOf("") }
    var tipoPlatillo by remember { mutableStateOf("") }

    // Lista de ingredientes
    var listaIngredientes by remember { mutableStateOf(listOf<Ingrediente>()) }

    // Estados para agregar ingrediente
    var nombreIngrediente by remember { mutableStateOf("") }
    var cantidadIngrediente by remember { mutableStateOf("") }
    var unidadIngrediente by remember { mutableStateOf("") }
    var mostrarDialogoIngrediente by remember { mutableStateOf(false) }

    // 🆕 ESTADOS PARA MULTIMEDIA
    var fotoPortada by remember { mutableStateOf<FotoItem?>(null) }
    var fotosReferencia by remember { mutableStateOf(listOf<FotoItem>()) }
    var videosReferencia by remember { mutableStateOf(listOf<VideoItem>()) }
    var mostrarDialogoSeleccion by remember { mutableStateOf(false) }
    var tipoSeleccion by remember { mutableStateOf("") } // "portada" o "referencia"

    // 🆕 NUEVOS ESTADOS PARA SELECTOR DE GALERÍA
    var mostrarSelectorGaleria by remember { mutableStateOf(false) }
    var fotosDisponibles by remember { mutableStateOf(listOf<FotoItem>()) }
    var videosDisponibles by remember { mutableStateOf(listOf<VideoItem>()) }


    // 🆕 Cargar fotos/videos disponibles (sin receta asignada)
    fun cargarMultimedia() {
        val dbManager = DBManager(context)
        dbManager.abrir()

        // Cargar fotos sin receta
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

        // Cargar videos sin receta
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

    LaunchedEffect(Unit) {
        cargarMultimedia()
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
            Text(
                text = "Foto de Portada",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorTexto,
                modifier = Modifier.align(Alignment.Start)
            )

            Box(
                modifier = Modifier
                    .width(250.dp)
                    .height(200.dp)
                    .clickable {
                        tipoSeleccion = "portada"
                        mostrarDialogoSeleccion = true
                    }
                    .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fotoPortada != null) {
                    AsyncImage(
                        model = Uri.parse(fotoPortada!!.url),
                        contentDescription = "Portada",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(id = R.drawable.icono_marco),
                            contentDescription = "Agregar portada",
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray
                        )
                        Text(
                            text = "Toca para agregar portada",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TÍTULO DE LA RECETA
            TextField(
                value = nombreReceta,
                onValueChange = { nombreReceta = it },
                placeholder = {
                    Text(
                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "nombre_platillo"),
                        color = colorTexto,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                textStyle = TextStyle(
                    fontSize = 24.sp,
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

            // LÍNEA DECORATIVA
            Image(
                painter = painterResource(id = R.drawable.linea_titulo2),
                contentDescription = null,
                modifier = Modifier
                    .width(280.dp)
                    .height(35.dp)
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
                        color = colorTexto,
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
                        if (index < listaIngredientes.size - 1) {
                            Divider(color = Color.LightGray, thickness = 1.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🆕 ========== FOTOS Y VIDEOS DE REFERENCIA ==========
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

            // Mostrar fotos/videos agregados
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                if (fotosReferencia.isEmpty() && videosReferencia.isEmpty()) {
                    Text(
                        "Sin fotos ni videos agregados (opcional)",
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
                                modifier = Modifier.weight(1f)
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
                                Text("📷 Foto", fontSize = 16.sp)
                            }
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Eliminar",
                                tint = Color.Red,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        fotosReferencia = fotosReferencia - foto
                                    }
                            )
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
                                modifier = Modifier.weight(1f)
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
                                Text("🎥 Video", fontSize = 16.sp)
                            }
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Eliminar",
                                tint = Color.Red,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        videosReferencia = videosReferencia - video
                                    }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // PASOS A PREPARAR
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "pasos_preparar"),
                fontSize = 20.sp,
                color = colorTexto,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                modifier = Modifier.align(Alignment.Start)
            )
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
                    TextField(
                        value = tiempoPreparacion,
                        onValueChange = { tiempoPreparacion = it },
                        placeholder = { Text("Ej: 30 min") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFFFF9E6),
                            unfocusedContainerColor = Color(0xFFFFF9E6)
                        )
                    )
                }

                // TIPO DE PLATILLO
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "tipo_platillo"),
                        fontSize = 16.sp,
                        color = colorTexto,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                    TextField(
                        value = tipoPlatillo,
                        onValueChange = { tipoPlatillo = it },
                        placeholder = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "ejemplo")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFFFF9E6),
                            unfocusedContainerColor = Color(0xFFFFF9E6)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // BOTONES DE ACCIÓN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // BOTÓN REGRESAR
                Image(
                    painter = painterResource(id = R.drawable.regresar),
                    contentDescription = "Regresar",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            (context as? Activity)?.finish()
                        }
                )

                // BOTÓN GUARDAR
                Image(
                    painter = painterResource(id = R.drawable.icono_guardar),
                    contentDescription = "Guardar",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            // Validaciones
                            if (nombreReceta.isEmpty() || descripcion.isEmpty() ||
                                pasosPreparacion.isEmpty() || tiempoPreparacion.isEmpty() ||
                                tipoPlatillo.isEmpty()) {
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
                                // ✅ GUARDAR EN LA BASE DE DATOS
                                val dbManager = DBManager(context)
                                dbManager.abrir()

                                val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                                // 1️⃣ Insertar receta
                                val idReceta = dbManager.insertarReceta(
                                    nombre = nombreReceta,
                                    descripcion = descripcion,
                                    pasosPreparacion = pasosPreparacion,
                                    fechaCreacion = fechaActual,
                                    fechaModificacion = fechaActual,
                                    idUsuario = idUsuario,
                                    tiempoPreparacion = tiempoPreparacion,
                                    tipoPlatillo = tipoPlatillo
                                )

                                if (idReceta > 0) {
                                    val idRecetaInt = idReceta.toInt()

                                    // 2️⃣ Insertar ingredientes
                                    listaIngredientes.forEach { ingrediente ->
                                        dbManager.insertarIngrediente(
                                            nombre = ingrediente.nombre,
                                            cantidad = ingrediente.cantidad,
                                            unidad = ingrediente.unidadMedida,
                                            idReceta = idRecetaInt
                                        )
                                    }

                                    // 3️⃣ 🆕 Asignar foto de portada (si existe)
                                    if (fotoPortada != null) {
                                        dbManager.asignarFotoAReceta(
                                            idFoto = fotoPortada!!.idFoto,
                                            idReceta = idRecetaInt,
                                            esPortada = true
                                        )
                                    } else {
                                        // 🆕 Si no hay portada, crear una con icono_marco
                                        // (guardar referencia a icono_marco como portada por defecto)
                                        dbManager.insertarFoto(
                                            url = "drawable://${R.drawable.icono_marco}",
                                            idReceta = idRecetaInt,
                                            esPortada = true,
                                            fecha = fechaActual
                                        )
                                    }

                                    // 4️⃣ 🆕 Asignar fotos de referencia
                                    fotosReferencia.forEach { foto ->
                                        dbManager.asignarFotoAReceta(
                                            idFoto = foto.idFoto,
                                            idReceta = idRecetaInt,
                                            esPortada = false
                                        )
                                    }

                                    // 5️⃣ 🆕 Asignar videos de referencia
                                    videosReferencia.forEach { video ->
                                        dbManager.asignarVideoAReceta(
                                            idVideo = video.idVideo,
                                            idReceta = idRecetaInt
                                        )
                                    }

                                    Toast.makeText(
                                        context,
                                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "guardar"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    dbManager.cerrar()
                                    (context as? Activity)?.finish()
                                } else {
                                    Toast.makeText(
                                        context,
                                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "err_guardar"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    dbManager.cerrar()
                                }
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // 🆕 ========== DIÁLOGO: ABRIR GALERÍA ==========
        if (mostrarDialogoSeleccion) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoSeleccion = false },
                title = {
                    Text(
                        text = if (tipoSeleccion == "portada") "Agregar Foto de Portada" else "Agregar Foto/Video",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text("¿De dónde deseas agregar el archivo?")

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botón: Elegir de galería (única opción)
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

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Tip: Si no tienes fotos, ve a Galería desde el menú para tomar nuevas fotos/videos",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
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

        // DIÁLOGO PARA AGREGAR INGREDIENTE
        if (mostrarDialogoIngrediente) {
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

        // 🆕 ========== DIÁLOGO SELECTOR DE GALERÍA ==========
        if (mostrarSelectorGaleria) {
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
                                "No hay archivos disponibles.\nToma fotos/videos desde la cámara primero.",
                                color = Color.Gray
                            )
                        } else {
                            // Mostrar fotos
                            if (fotosDisponibles.isNotEmpty()) {
                                Text("📷 Fotos:", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                fotosDisponibles.forEach { foto ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (tipoSeleccion == "portada") {
                                                    fotoPortada = foto
                                                } else {
                                                    fotosReferencia = fotosReferencia + foto
                                                }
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

                            // Mostrar videos (solo en modo referencia)
                            if (tipoSeleccion == "referencia" && videosDisponibles.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("🎥 Videos:", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                videosDisponibles.forEach { video ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                videosReferencia = videosReferencia + video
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
    }
}

@Preview(showBackground = true)
@Composable
fun RecetaScreenPreview() {
    Proyecto_CookingatHomeTheme {
        RecetaScreen()
    }
}


//------------------------------------------ cameraLauncher

//------------------------------------------

//------------------------------------------
//------------------------------------------