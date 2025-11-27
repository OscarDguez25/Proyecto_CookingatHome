package com.example.proyecto_cookingathome

import android.app.Activity
import android.content.Intent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

class ConfiguracionActivity : ComponentActivity() {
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
                    ConfiguracionScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@Composable
fun ConfiguracionScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Estados para datos del usuario
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("") }
    var idConfiguracion by remember { mutableStateOf(1) }

    // Estados para configuración
    var temaSeleccionado by remember { mutableStateOf("Clásico") }
    var idiomaSeleccionado by remember { mutableStateOf("Español") }
    var notificacionesActivas by remember { mutableStateOf(true) }

    // Estados para estadísticas
    var numRecetas by remember { mutableStateOf(0) }
    var numFavoritos by remember { mutableStateOf(0) }

    // Estado para diálogo de cerrar sesión
    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }

    // Cargar datos del usuario
    LaunchedEffect(idUsuario) {
        if (idUsuario != -1) {
            val dbManager = DBManager(context)
            dbManager.abrir()

            // Obtener datos del usuario completos
            val cursor = dbManager.obtenerUsuarioCompleto(idUsuario)
            cursor?.let {
                if (it.moveToFirst()) {
                    nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                    correo = it.getString(it.getColumnIndexOrThrow("correo"))
                    descripcion = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                    genero = it.getString(it.getColumnIndexOrThrow("genero")) ?: ""
                    rol = it.getString(it.getColumnIndexOrThrow("rol")) ?: ""
                    idConfiguracion = it.getInt(it.getColumnIndexOrThrow("idConfiguracion"))

                    // Cargar configuración
                    val idioma = it.getString(it.getColumnIndexOrThrow("idioma"))
                    val tema = it.getString(it.getColumnIndexOrThrow("tema"))
                    val notif = it.getInt(it.getColumnIndexOrThrow("notificaciones"))

                    if (idioma != null) idiomaSeleccionado = idioma
                    if (tema != null) temaSeleccionado = tema
                    notificacionesActivas = notif == 1
                }
                it.close()
            }

            // Obtener estadísticas
            numRecetas = dbManager.contarRecetasUsuario(idUsuario)
            numFavoritos = dbManager.contarFavoritosUsuario(idUsuario)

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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // TÍTULO
            Text(
                text = "Configuración",
                fontSize = 42.sp,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // ========== SECCIÓN PERFIL ==========
            SeccionTitulo("👤 PERFIL")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DatoUsuario("Nombre", nombre)
                    DatoUsuario("Correo", correo)
                    DatoUsuario("Descripción", descripcion.ifEmpty { "Sin descripción" })
                    DatoUsuario("Género", genero.ifEmpty { "No especificado" })
                    DatoUsuario("Rol", rol)

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val intent = Intent(context, UsuarioActivity::class.java)
                            intent.putExtra("idUsuario", idUsuario)
                            intent.putExtra("nombreUsuario", nombreUsuario)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDAA520)
                        )
                    ) {
                        Text("📝 Editar perfil")
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp), thickness = 2.dp)

            // ========== SECCIÓN APARIENCIA ==========
            SeccionTitulo("🎨 APARIENCIA")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tema:", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = temaSeleccionado == "Clásico",
                                onClick = { temaSeleccionado = "Clásico" }
                            )
                            Text("Clásico")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = temaSeleccionado == "Oscuro",
                                onClick = { temaSeleccionado = "Oscuro" }
                            )
                            Text("Oscuro")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Idioma:", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    var expandedIdioma by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .clickable { expandedIdioma = true }
                            .padding(12.dp)
                    ) {
                        Text(idiomaSeleccionado)
                        DropdownMenu(
                            expanded = expandedIdioma,
                            onDismissRequest = { expandedIdioma = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Español") },
                                onClick = {
                                    idiomaSeleccionado = "Español"
                                    expandedIdioma = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Inglés") },
                                onClick = {
                                    idiomaSeleccionado = "Inglés"
                                    expandedIdioma = false
                                }
                            )
                        }
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp), thickness = 2.dp)

            // ========== SECCIÓN NOTIFICACIONES ==========
            SeccionTitulo("🔔 NOTIFICACIONES")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Activar notificaciones", fontSize = 16.sp)
                    Switch(
                        checked = notificacionesActivas,
                        onCheckedChange = { notificacionesActivas = it }
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp), thickness = 2.dp)

            // ========== SECCIÓN DATOS ==========
            SeccionTitulo("📊 DATOS")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mis recetas:", fontSize = 16.sp)
                        Text(numRecetas.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Favoritos:", fontSize = 16.sp)
                        Text(numFavoritos.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp), thickness = 2.dp)

            // ========== BOTÓN GUARDAR CAMBIOS ==========
            Button(
                onClick = {
                    val dbManager = DBManager(context)
                    dbManager.abrir()

                    if (idConfiguracion == 1) {
                        // Crear nueva configuración
                        val nuevoIdConfig = dbManager.insertarConfiguracion(
                            idioma = idiomaSeleccionado,
                            tema = temaSeleccionado,
                            notificaciones = if (notificacionesActivas) 1 else 0
                        )

                        if (nuevoIdConfig > 0) {
                            // Actualizar idConfiguracion del usuario
                            dbManager.actualizarIdConfiguracion(idUsuario, nuevoIdConfig.toInt())
                            idConfiguracion = nuevoIdConfig.toInt()
                            Toast.makeText(context, "✅ Configuración guardada", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        // Actualizar configuración existente
                        val resultado = dbManager.actualizarConfiguracion(
                            idConfiguracion = idConfiguracion,
                            idioma = idiomaSeleccionado,
                            tema = temaSeleccionado,
                            notificaciones = if (notificacionesActivas) 1 else 0
                        )

                        if (resultado > 0) {
                            Toast.makeText(context, "✅ Configuración actualizada", Toast.LENGTH_SHORT).show()
                        }
                    }

                    dbManager.cerrar()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF4CAF50), Color(0xFF8BC34A))
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "✅ Guardar cambios",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ========== BOTÓN CERRAR SESIÓN ==========
            Button(
                onClick = { mostrarDialogoCerrarSesion = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("🚪 Cerrar sesión", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BOTÓN REGRESAR
            Image(
                painter = painterResource(id = R.drawable.regresar),
                contentDescription = "Regresar",
                modifier = Modifier
                    .size(70.dp)
                    .clickable {
                        (context as? Activity)?.finish()
                    }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        // DIÁLOGO CERRAR SESIÓN
        if (mostrarDialogoCerrarSesion) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoCerrarSesion = false },
                title = { Text("¿Cerrar sesión?") },
                text = { Text("¿Estás seguro de que deseas cerrar sesión?") },
                confirmButton = {
                    Button(
                        onClick = {
                            // Limpiar SharedPreferences si los usas
                            val intent = Intent(context, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Sí, cerrar sesión")
                    }
                },
                dismissButton = {
                    Button(onClick = { mostrarDialogoCerrarSesion = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun SeccionTitulo(texto: String) {
    Text(
        text = texto,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
}

@Composable
fun DatoUsuario(label: String, valor: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "$label:",
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = valor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ConfiguracionScreenPreview() {
    Proyecto_CookingatHomeTheme {
        ConfiguracionScreen()
    }
}
//------------------------------------------
