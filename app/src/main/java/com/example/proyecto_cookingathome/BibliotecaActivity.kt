package com.example.proyecto_cookingathome

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

class BibliotecaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Proyecto_CookingatHomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BibliotecaScreen()
                }
            }
        }
    }
}

@Composable
fun BibliotecaScreen() {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize()) {

        // Fondo principal
        Image(
            painter = painterResource(id = R.drawable.fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Fondo con figuras
        Image(
            painter = painterResource(id = R.drawable.fondo_figuras),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        // Fondo extra
        Image(
            painter = painterResource(id = R.drawable.fondo_extra),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        // x = mover a la izquierda || x- = mover a la derecha
        // y = mover hacia bajo || y- = mover hacia arriba
        // espacio de 80

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 10.dp,y = 50.dp), // controla altura
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Biblioteca",
                color = Color.Black, // beige claro
                style = TextStyle(
                    fontSize = 42.sp,
                    fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 10.dp, y = -10.dp), // controla altura
            contentAlignment = Alignment.BottomStart // coloca el contenido abajo a la izquierda
        ) {
            Image(
                painter = painterResource(id = R.drawable.regresar),
                contentDescription = "Icono Regresar",
                modifier = Modifier
                    .width(100.dp)
                    .height(100.dp)
                    .padding(16.dp) // margen desde los bordes
                    .clickable {
                        val intent = Intent(context, MenuActivity::class.java)
                        context.startActivity(intent)
                    }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BibliotecaScreenPreview() {
    Proyecto_CookingatHomeTheme {
        BibliotecaScreen()
    }
}
//------------------------------------------
