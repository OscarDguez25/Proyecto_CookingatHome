package com.example.proyecto_cookingathome

import android.app.Activity
import android.os.Bundle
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
                        origen = origen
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
    origen: String = "biblioteca"
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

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

    // Cargar datos de la receta
    LaunchedEffect(idReceta) {
        if (idReceta != -1) {
            val dbManager = DBManager(context)
            dbManager.abrir()

            // Obtener receta usando la función del DBManager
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

            // Verificar si es favorito (solo si viene de búsqueda)
            if (origen == "busqueda") {
                esFavorito = dbManager.esFavorito(idUsuario, idReceta)
            }

            dbManager.cerrar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo principal
        Image(
            painter = painterResource(id = R.drawable.fondo),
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

            // PORTADA (Post-it amarillo)
            Image(
                painter = painterResource(id = R.drawable.posti_portada),
                contentDescription = "Portada de la receta",
                modifier = Modifier
                    .width(250.dp)
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // TÍTULO DE LA RECETA
            if (modoEditar) {
                TextField(
                    value = nombreReceta,
                    onValueChange = { nombreReceta = it },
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
            } else {
                Text(
                    text = nombreReceta,
                    fontSize = 24.sp,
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
                text = "Descripción:",
                fontSize = 20.sp,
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
                        text = descripcion.ifEmpty { "Sin descripción" },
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
                    text = "Ingredientes:",
                    fontSize = 20.sp,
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
                        "No hay ingredientes",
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

            // PASOS A PREPARAR
            Text(
                text = "Pasos a preparar:",
                fontSize = 20.sp,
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
                        text = pasosPreparacion.ifEmpty { "Sin pasos" },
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
                        text = "Tiempo de preparación:",
                        fontSize = 16.sp,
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
                                text = tiempoPreparacion.ifEmpty { "No especificado" },
                                fontSize = 16.sp,
                                color = if (tiempoPreparacion.isEmpty()) Color.Gray else Color.Black
                            )
                        }
                    }
                }

                // TIPO DE PLATILLO
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = "Tipo de platillo:",
                        fontSize = 16.sp,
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
                                text = tipoPlatillo.ifEmpty { "No especificado" },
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
                                        // GUARDAR CAMBIOS (código existente)
                                        if (nombreReceta.isEmpty() || descripcion.isEmpty() ||
                                            pasosPreparacion.isEmpty() || tiempoPreparacion.isEmpty() ||
                                            tipoPlatillo.isEmpty()
                                        ) {
                                            Toast.makeText(
                                                context,
                                                "❌ Completa todos los campos",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else if (listaIngredientes.isEmpty()) {
                                            Toast.makeText(
                                                context,
                                                "❌ Debe tener al menos un ingrediente",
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

                                            // Actualizar otros campos de la receta
                                            val resultado = dbManager.actualizarReceta(
                                                idReceta = idReceta,
                                                nuevaDescripcion = descripcion,
                                                nuevaPreparacion = pasosPreparacion,
                                                nuevoTiempo = tiempoPreparacion,
                                                nuevoTipoPlatillo = tipoPlatillo
                                            )

                                            // Eliminar ingredientes anteriores y agregar los nuevos
                                            val cursorIng = dbManager.obtenerIngredientesPorReceta(idReceta)
                                            cursorIng?.let {
                                                while (it.moveToNext()) {
                                                    val idIng = it.getInt(it.getColumnIndexOrThrow("idIngrediente"))
                                                    dbManager.eliminarIngrediente(idIng)
                                                }
                                                it.close()
                                            }

                                            listaIngredientes.forEach { ingrediente ->
                                                dbManager.insertarIngrediente(
                                                    nombre = ingrediente.nombre,
                                                    cantidad = ingrediente.cantidad,
                                                    unidad = ingrediente.unidadMedida,
                                                    idReceta = idReceta
                                                )
                                            }

                                            dbManager.cerrar()

                                            if (resultado > 0) {
                                                Toast.makeText(
                                                    context,
                                                    "✅ Receta actualizada",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                modoEditar = false
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "❌ Error al actualizar",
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
                            text = if (esFavorito) "¡Favorito!" else "¿Guardar?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (esFavorito) Color(0xFF0000) else Color.Black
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
                title = { Text("Agregar Ingrediente") },
                text = {
                    Column {
                        TextField(
                            value = nombreIngrediente,
                            onValueChange = { nombreIngrediente = it },
                            label = { Text("Nombre") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = cantidadIngrediente,
                            onValueChange = { cantidadIngrediente = it },
                            label = { Text("Cantidad") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = unidadIngrediente,
                            onValueChange = { unidadIngrediente = it },
                            label = { Text("Unidad (gr, ml, taza, etc)") },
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
                                    "⚠️ Completa todos los campos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text("Agregar")
                    }
                },
                dismissButton = {
                    Button(onClick = {
                        mostrarDialogoIngrediente = false
                        nombreIngrediente = ""
                        cantidadIngrediente = ""
                        unidadIngrediente = ""
                    }) {
                        Text("Cancelar")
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
//------------------------------------------ ¡Favorito!

