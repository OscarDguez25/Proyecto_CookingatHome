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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

class UsuarioActivity : ComponentActivity() {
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
                    UsuarioScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)


    // Estados del formulario
    var nombre by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("") }
    var idRolSeleccionado by remember { mutableStateOf(2) }

    // Estados para mostrar contraseñas
    var mostrarContrasena by remember { mutableStateOf(false) }
    var mostrarConfirmar by remember { mutableStateOf(false) }

    // Lista de roles y géneros
    var listaRoles by remember { mutableStateOf(listOf<String>()) }
    val listaGeneros = listOf("Masculino", "Femenino", "Otro", "Prefiero no decir")

    // Cargar datos del usuario
    LaunchedEffect(idUsuario) {
        if (idUsuario != -1) {
            val dbManager = DBManager(context)
            dbManager.abrir()

            // Cargar roles
            val cursorRoles = dbManager.obtenerRoles()
            val roles = mutableListOf<String>()
            cursorRoles?.let {
                while (it.moveToNext()) {
                    val id = it.getInt(it.getColumnIndexOrThrow("idRol"))
                    val rol = it.getString(it.getColumnIndexOrThrow("rol"))
                    roles.add("$id,$rol")
                }
                it.close()
            }
            listaRoles = roles

            // Cargar datos del usuario
            val cursorUsuario = dbManager.obtenerUsuarioCompleto(idUsuario)
            cursorUsuario?.let {
                if (it.moveToFirst()) {
                    nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                    correo = it.getString(it.getColumnIndexOrThrow("correo"))
                    descripcion = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                    genero = it.getString(it.getColumnIndexOrThrow("genero")) ?: ""
                    idRolSeleccionado = it.getInt(it.getColumnIndexOrThrow("idRol"))
                    val rolNombre = it.getString(it.getColumnIndexOrThrow("rol")) ?: ""
                    rolSeleccionado = "$idRolSeleccionado,$rolNombre"
                }
                it.close()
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
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "editar_perfil_titulo"),
                fontSize = 42.sp,
                color = colorTexto,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // NOMBRE
            CampoTexto(label = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "nombre_usuario"), value = nombre, onValueChange = { nombre = it })

            Spacer(modifier = Modifier.height(10.dp))

            // CONTRASEÑA
            CampoContrasena(
                label = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "nueva_contrasena"),
                value = contrasena,
                onValueChange = { contrasena = it },
                mostrar = mostrarContrasena,
                onMostrarChange = { mostrarContrasena = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // CONFIRMAR CONTRASEÑA
            CampoContrasena(
                label = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "confirmar_contrasena"),
                value = confirmarContrasena,
                onValueChange = { confirmarContrasena = it },
                mostrar = mostrarConfirmar,
                onMostrarChange = { mostrarConfirmar = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // CORREO
            CampoTexto(label = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "correo_electronico"), value = correo, onValueChange = { correo = it })

            Spacer(modifier = Modifier.height(10.dp))

            // DESCRIPCIÓN
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "descripcion"),
                fontSize = 18.sp,
                color = colorTexto,
                modifier = Modifier.align(Alignment.Start)
            )
            TextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(10.dp))

            // GÉNERO
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "genero"),
                fontSize = 18.sp,
                color = colorTexto,
                modifier = Modifier.align(Alignment.Start)
            )
            var expandedGenero by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .clickable { expandedGenero = true }
                    .padding(12.dp)
            ) {
                Text(text = genero.ifEmpty { com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "seleccionar_genero")})
                DropdownMenu(
                    expanded = expandedGenero,
                    onDismissRequest = { expandedGenero = false }
                ) {
                    listaGeneros.forEach { gen ->
                        DropdownMenuItem(
                            text = { Text(gen) },
                            onClick = {
                                genero = gen
                                expandedGenero = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ROL
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "rol"),
                fontSize = 18.sp,
                color = colorTexto,
                modifier = Modifier.align(Alignment.Start)
            )
            var expandedRol by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .clickable { expandedRol = true }
                    .padding(12.dp)
            ) {
                Text(text = if (rolSeleccionado.isEmpty()) com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "seleccionar_rol") else rolSeleccionado.substringAfter(","))
                DropdownMenu(
                    expanded = expandedRol,
                    onDismissRequest = { expandedRol = false }
                ) {
                    listaRoles.forEach { rol ->
                        DropdownMenuItem(
                            text = { Text(rol.substringAfter(",")) },
                            onClick = {
                                rolSeleccionado = rol
                                idRolSeleccionado = rol.substringBefore(",").toInt()
                                expandedRol = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BOTÓN GUARDAR
            Button(
                onClick = {
                    if (nombre.isEmpty() || correo.isEmpty() || rolSeleccionado.isEmpty()) {
                        Toast.makeText(context, com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "campos_obligatorios"), Toast.LENGTH_SHORT).show()
                    } else if (contrasena.isNotEmpty() && contrasena != confirmarContrasena) {
                        Toast.makeText(context, com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "contrasenas_no_coinciden"), Toast.LENGTH_SHORT).show()
                    } else {
                        val dbManager = DBManager(context)
                        dbManager.abrir()

                        // Obtener la contraseña actual si no se cambia
                        val contrasenaFinal = if (contrasena.isEmpty()) {
                            val cursorUsuario = dbManager.obtenerUsuarioCompleto(idUsuario)
                            var contrasenaActual = ""
                            cursorUsuario?.let {
                                if (it.moveToFirst()) {
                                    contrasenaActual = it.getString(it.getColumnIndexOrThrow("contrasena"))
                                }
                                it.close()
                            }
                            contrasenaActual
                        } else {
                            contrasena
                        }

                        val resultado = dbManager.actualizarUsuarioCompleto(
                            idUsuario = idUsuario,
                            nombre = nombre,
                            contrasena = contrasenaFinal,
                            correo = correo,
                            descripcion = descripcion,
                            genero = genero,
                            idRol = idRolSeleccionado
                        )

                        dbManager.cerrar()

                        if (resultado > 0) {
                            Toast.makeText(context, com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "perfil_actualizado"), Toast.LENGTH_SHORT).show()
                            (context as? Activity)?.finish()
                        } else {
                            Toast.makeText(context, com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "error_actualizar_perfil"), Toast.LENGTH_SHORT).show()
                        }
                    }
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
                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "guardar_cambios"),
                        color = colorTexto,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
    }
}

@Composable
fun CampoTexto(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 18.sp)
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}

@Composable
fun CampoContrasena(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    mostrar: Boolean,
    onMostrarChange: (Boolean) -> Unit
) {
    val context = LocalContext.current // ← AGREGAR ESTA LÍNEA

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 18.sp)
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (mostrar) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mostrar, onCheckedChange = { onMostrarChange(it) })
            Text(
                text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "mostrar_contrasena"),
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UsuarioScreenPreview() {
    Proyecto_CookingatHomeTheme {
        UsuarioScreen()
    }
}