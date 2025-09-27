package com.example.proyecto_cookingathome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp //para cambiar el tamaño de letra
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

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
    // Variables de estado para los campos
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberUser by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    // Degradado estilo atardecer
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1E2C), // tono oscuro arriba
            Color(0xFFFF8C42)  // naranja cálido abajo
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Usuario
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Usuario:",
                color = Color.White,
                fontSize = 24.sp   // cambiar tamaño de letra
            )

            TextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Contraseña
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Contraseña:",
                color = Color.White,
                fontSize = 24.sp // cambiar tamaño
            )

            TextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Checkbox de recordar usuario
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberUser,
                onCheckedChange = { rememberUser = it }
            )
            Text(
                text = "Recordar usuario:",
                color = Color.White,
                fontSize = 22.sp
            )

        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botón de login
        Button(
            onClick = {
                if (username == "OscarDguez" && password == "Programacion123") {
                    message = "✅ Bienvenido, $username"
                } else {
                    message = "❌ Datos incorrectos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Login",
                color = Color.White,
                fontSize = 22.sp // cambiar tamaño
            )

        }

        // Mensaje de validación
        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                color = if (message.contains("Bienvenido")) Color.Green else Color.Red
            )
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