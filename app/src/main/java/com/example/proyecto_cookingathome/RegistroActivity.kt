package com.example.proyecto_cookingathome
//import androidx.compose.ui.tooling.preview.Preview


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
//import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme
import java.text.SimpleDateFormat
import java.util.*

class RegistroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegistroScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen() {
    val context = LocalContext.current
    val dbManager = remember { DBManager(context).abrir() }

    // Campos del formulario
    var nombre by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var mostrarConfirmar by remember { mutableStateOf(false) }

    // Lista de roles obtenida de la BD
    var listaRoles by remember { mutableStateOf(listOf<String>()) }

    // Cargar roles desde la base de datos
    LaunchedEffect(Unit) {
        val cursor = dbManager.obtenerRoles()
        val roles = mutableListOf<String>()
        cursor?.let {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow("idRol"))
                val rol = it.getString(it.getColumnIndexOrThrow("rol"))
                roles.add("$id,$rol")
            }
            it.close()
        }
        listaRoles = roles
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo con imagen
        Image(
            painter = painterResource(id = R.drawable.fondo_login),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título
            Text(
                text = "¡Registro!",
                color = Color.White,
                fontSize = 42.sp,
                fontFamily = FontFamily(Font(R.font.adlery_trial)),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campos de entrada
            LabelAndTextField(label = "Nombre", value = nombre, onValueChange = { nombre = it })
            Spacer(modifier = Modifier.height(10.dp))

            LabelAndPasswordField(
                label = "Contraseña",
                value = contrasena,
                onValueChange = { contrasena = it },
                mostrar = mostrarContrasena,
                onMostrarChange = { mostrarContrasena = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            LabelAndPasswordField(
                label = "Confirmar Contraseña",
                value = confirmarContrasena,
                onValueChange = { confirmarContrasena = it },
                mostrar = mostrarConfirmar,
                onMostrarChange = { mostrarConfirmar = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            LabelAndTextField(label = "Correo", value = correo, onValueChange = { correo = it })
            Spacer(modifier = Modifier.height(10.dp))

            // Rol (ComboBox)
            Text(
                text = "Rol",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            var expanded by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .clickable { expanded = true }
                    .padding(12.dp)
            ) {
                Text(
                    text = if (rolSeleccionado.isEmpty()) "Selecciona un rol" else rolSeleccionado,
                    color = Color.Black
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listaRoles.forEach { rol ->
                        DropdownMenuItem(
                            text = { Text(rol) },
                            onClick = {
                                rolSeleccionado = rol
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botón Registrar
            Button(
                onClick = {
                    if (nombre.isEmpty() || contrasena.isEmpty() || confirmarContrasena.isEmpty() ||
                        correo.isEmpty() || rolSeleccionado.isEmpty()
                    ) {
                        Toast.makeText(context, "❌ Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                    } else if (contrasena != confirmarContrasena) {
                        Toast.makeText(context, "❌ Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                    } else {
                        // Verificar si el usuario ya existe
                        val cursor = dbManager.obtenerUsuarioPorNombre(nombre)
                        val existe = (cursor?.count ?: 0) > 0
                        cursor?.close()

                        if (existe) {
                            Toast.makeText(context, "⚠️ El usuario ya existe", Toast.LENGTH_SHORT).show()
                        } else {
                            // Extraer idRol del texto (ejemplo: "2,Usuario" -> "2")
                            val idRol = rolSeleccionado.substringBefore(",").toInt()

                            // Obtener fecha actual
                            val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                            // Insertar nuevo usuario
                            val resultado = dbManager.insertarUsuario(
                                nombre = nombre,
                                contrasena = contrasena,
                                correo = correo,
                                descripcion = "vacio",
                                genero = "vacio",
                                idRol = idRol,
                                fechaCreacion = fechaActual,
                                fechaModificacion = fechaActual,
                                idConfiguracion = 1
                            )

                            if (resultado > 0) {
                                Toast.makeText(context, "✅ Registro exitoso", Toast.LENGTH_SHORT).show()
                                val intent = Intent(context, MainActivity::class.java)
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(context, "❌ Error al registrar usuario", Toast.LENGTH_SHORT).show()
                            }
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
                                colors = listOf(
                                    Color(0xFFFF8C42),
                                    Color(0xFFE53935)
                                )
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Registrar",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ---------- COMPONENTES REUTILIZABLES -----------------

@Composable
fun LabelAndTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = Color.White, fontSize = 18.sp)
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}

@Composable
fun LabelAndPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    mostrar: Boolean,
    onMostrarChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = Color.White, fontSize = 18.sp)
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (mostrar) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mostrar, onCheckedChange = { onMostrarChange(it) })
            Text(text = "Mostrar contraseña", color = Color.White, fontSize = 14.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    Proyecto_CookingatHomeTheme {
        RegistroScreen()
    }
}
//--------------------------------------
//--------------------------------------
//--------------------------------------
//--------------------------------------

//-------------------------------------- Context
