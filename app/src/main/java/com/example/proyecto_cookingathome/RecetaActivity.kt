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

class RecetaActivity : ComponentActivity() {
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
                    RecetaScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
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
fun RecetaScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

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
            TextField(
                value = nombreReceta,
                onValueChange = { nombreReceta = it },
                placeholder = {
                    Text(
                        "Ingrese el nombre del platillo",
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
                text = "Descripción:",
                fontSize = 20.sp,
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
                    text = "Ingredientes:",
                    fontSize = 20.sp,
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
                        "No hay ingredientes agregados",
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

            // PASOS A PREPARAR
            Text(
                text = "Pasos a preparar:",
                fontSize = 20.sp,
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
                        text = "Tiempo de preparación:",
                        fontSize = 16.sp,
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
                        text = "Tipo de platillo:",
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                    TextField(
                        value = tipoPlatillo,
                        onValueChange = { tipoPlatillo = it },
                        placeholder = { Text("Ej: Sopa, Postre") },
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
                                Toast.makeText(context, "❌ Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                            } else if (listaIngredientes.isEmpty()) {
                                Toast.makeText(context, "❌ Agrega al menos un ingrediente", Toast.LENGTH_SHORT).show()
                            } else {
                                // Guardar en la base de datos
                                val dbManager = DBManager(context)
                                dbManager.abrir()

                                val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                                // TODO: Obtener el idUsuario real del usuario logueado
                                val idUsuarioActual = idUsuario

                                val idReceta = dbManager.insertarReceta(
                                    nombre = nombreReceta,
                                    descripcion = descripcion,
                                    pasosPreparacion = pasosPreparacion,
                                    fechaCreacion = fechaActual,
                                    fechaModificacion = fechaActual,
                                    idUsuario = idUsuarioActual,
                                    tiempoPreparacion = tiempoPreparacion,
                                    tipoPlatillo = tipoPlatillo
                                )

                                if (idReceta > 0) {
                                    // Insertar ingredientes
                                    listaIngredientes.forEach { ingrediente ->
                                        dbManager.insertarIngrediente(
                                            nombre = ingrediente.nombre,
                                            cantidad = ingrediente.cantidad,
                                            unidad = ingrediente.unidadMedida,
                                            idReceta = idReceta.toInt()
                                        )
                                    }

                                    Toast.makeText(context, "✅ Receta guardada exitosamente", Toast.LENGTH_SHORT).show()
                                    dbManager.cerrar()
                                    (context as? Activity)?.finish()
                                } else {
                                    Toast.makeText(context, "❌ Error al guardar la receta", Toast.LENGTH_SHORT).show()
                                    dbManager.cerrar()
                                }
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // DIÁLOGO PARA AGREGAR INGREDIENTE
        if (mostrarDialogoIngrediente) {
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
                                Toast.makeText(context, "⚠️ Completa todos los campos", Toast.LENGTH_SHORT).show()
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
fun RecetaScreenPreview() {
    Proyecto_CookingatHomeTheme {
        RecetaScreen()
    }
}