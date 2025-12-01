package com.example.proyecto_cookingathome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
//import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme
import android.content.Intent
import androidx.compose.ui.platform.LocalContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LoginScreen()
                }
            }
        }
    }
}

@Composable
fun LoginScreen() {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberUser by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(message) {
        if (message.isNotEmpty()) {
            kotlinx.coroutines.delay(2500)
            message = ""
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Fondo con imagen (ocupa toda la pantalla)
        Image(
            painter = painterResource(id = R.drawable.fondo_login), // tu imagen en drawable
            contentDescription = null,
            contentScale = ContentScale.Crop, // recorta y llena todo el espacio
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
                text = "Cooking at Home",
                color = Color.White,
                fontSize = 42.sp,
                fontFamily = FontFamily(Font(R.font.adlery_trial)), // fuente personalizada
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Usuario
            Text(
                text = "Usuario",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            TextField(
                value = username,
                onValueChange = { username = it },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Contraseña
            Text(
                text = "Contraseña",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            TextField(
                value = password,
                onValueChange = { password = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = rememberUser,
                    onCheckedChange = { rememberUser = it }
                )
                Text(
                    text = "Recordar usuario",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botón login
            Button(
                onClick = {
                    val dbManager = DBManager(context)
                    dbManager.abrir()

                    val usuarioExiste = dbManager.verificarUsuario(username, password)

                    if (usuarioExiste) {
                        // Obtener ID del usuario
                        val idUsuario = dbManager.obtenerIdUsuario(username, password)

                        // ✅ CARGAR Y GUARDAR CONFIGURACIÓN DEL USUARIO
                        val cursorUsuario = dbManager.obtenerUsuarioCompleto(idUsuario)
                        cursorUsuario?.let {
                            if (it.moveToFirst()) {
                                val tema = it.getString(it.getColumnIndexOrThrow("tema")) ?: "Clásico"
                                val idioma = it.getString(it.getColumnIndexOrThrow("idioma")) ?: "Español"
                                val notif = it.getInt(it.getColumnIndexOrThrow("notificaciones"))

                                // Guardar en SharedPreferences
                                com.example.proyecto_cookingathome.utils.ConfiguracionHelper.guardarConfiguracion(
                                    context, tema, idioma, notif == 1
                                )
                                com.example.proyecto_cookingathome.utils.ConfiguracionHelper.guardarIdUsuario(
                                    context, idUsuario
                                )
                            }
                            it.close()
                        }

                        message = "✅ Bienvenido, $username"
                        val intent = Intent(context, MenuActivity::class.java)
                        intent.putExtra("idUsuario", idUsuario)
                        intent.putExtra("nombreUsuario", username)
                        context.startActivity(intent)
                    } else {
                        message = "❌ Usuario o contraseña incorrectos"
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
                                colors = listOf(
                                    Color(0xFFFF8C42), // naranja
                                    Color(0xFFE53935)  // rojo
                                )
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Acceder",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }



            //mensajede validacion
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    color = if (message.contains("Bienvenido")) Color.Green else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Registro
            Row {
                Text(
                    text = "¿No tienes cuenta? ",
                    color = Color.White,
                    fontSize = 16.sp
                )
                Text(
                    text = "Regístrate",
                    color = Color.Cyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        val intent = Intent(context, RegistroActivity::class.java)
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    Proyecto_CookingatHomeTheme {
        LoginScreen()
    }
}