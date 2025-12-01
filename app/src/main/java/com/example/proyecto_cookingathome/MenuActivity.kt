package com.example.proyecto_cookingathome

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme
import androidx.compose.ui.platform.LocalContext
import com.example.proyecto_cookingathome.utils.ConfiguracionHelper


class MenuActivity : ComponentActivity() {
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
                    MenuScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@Composable
fun MenuScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current

    // ✅ OBTENER CONFIGURACIÓN
    val fondoRes = ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = ConfiguracionHelper.obtenerColorTexto(context)

    Box(modifier = Modifier.fillMaxSize()) {

        // ✅ FONDO DINÁMICO
        Image(
            painter = painterResource(id = fondoRes),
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = 50.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ConfiguracionHelper.getString(context, "menu"), // ✅ TEXTO DINÁMICO
                fontSize = 42.sp,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                color = colorTexto // ✅ COLOR DINÁMICO
            )
        }

        // 🔹 Botón "Buscar"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 120.dp, y = 160.dp)
        ) {
            BotonMenu(texto = ConfiguracionHelper.getString(context, "buscar"), idUsuario = idUsuario, nombreUsuario = nombreUsuario, accion = "buscar")
            Spacer(modifier = Modifier.width(20.dp))
            Image(
                painter = painterResource(id = R.drawable.icono_busqueda),
                contentDescription = "Icono Buscar",
                modifier = Modifier.size(65.dp)
            )
        }

        // 🔹 Botón "Biblioteca"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 103.dp, y = 240.dp)
        ) {
            BotonMenu(texto = ConfiguracionHelper.getString(context, "biblioteca"), idUsuario = idUsuario, nombreUsuario = nombreUsuario, accion = "biblioteca")
            Spacer(modifier = Modifier.width(20.dp))
            Image(
                painter = painterResource(id = R.drawable.icono_biblioteca),
                contentDescription = "Icono Biblioteca",
                modifier = Modifier.size(60.dp)
            )
        }

        // 🔹 Botón "Favoritos"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 75.dp, y = 320.dp)
        ) {
            BotonMenu(texto = ConfiguracionHelper.getString(context, "favoritos"), idUsuario = idUsuario, nombreUsuario = nombreUsuario, accion = "favoritos")
            Spacer(modifier = Modifier.width(20.dp))
            Image(
                painter = painterResource(id = R.drawable.icono_favorito),
                contentDescription = "Icono Favorito",
                modifier = Modifier.size(60.dp)
            )
        }

        // 🔹 Botón "Galería"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 30.dp, y = 400.dp)
        ) {
            BotonMenu(texto = ConfiguracionHelper.getString(context, "galeria"), idUsuario = idUsuario, nombreUsuario = nombreUsuario, accion = "galeria")
            Spacer(modifier = Modifier.width(20.dp))
            Image(
                painter = painterResource(id = R.drawable.icono_galeria),
                contentDescription = "Icono Galería",
                modifier = Modifier.size(60.dp)
            )
        }

        // 🔹 Botón "Configuración"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 10.dp, y = 480.dp)
        ) {
            BotonMenu(texto = ConfiguracionHelper.getString(context, "configuracion"), idUsuario = idUsuario, nombreUsuario = nombreUsuario, accion = "configuracion")
            Spacer(modifier = Modifier.width(20.dp))
            Image(
                painter = painterResource(id = R.drawable.icono_configuracion),
                contentDescription = "Icono Configuración",
                modifier = Modifier.size(60.dp)
            )
        }
    }
}

@Composable
fun BotonMenu(texto: String, idUsuario: Int, nombreUsuario: String, accion: String) {
    val context = LocalContext.current

    // ✅ COLOR DE TEXTO DINÁMICO
    val colorTexto = ConfiguracionHelper.obtenerColorTexto(context)

    Button(
        onClick = {
            val intent = when (accion) {
                "buscar" -> Intent(context, BuscarActivity::class.java)
                "biblioteca" -> Intent(context, BibliotecaActivity::class.java)
                "favoritos" -> Intent(context, FavoritosActivity::class.java)
                "galeria" -> Intent(context, GaleriaActivity::class.java)
                "configuracion" -> Intent(context, ConfiguracionActivity::class.java)
                else -> null
            }

            intent?.apply {
                putExtra("idUsuario", idUsuario)
                putExtra("nombreUsuario", nombreUsuario)
                context.startActivity(this)
            }
        },
        modifier = Modifier.height(55.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .width(170.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF997300), Color(0xFFFFFF00))
                    ),
                    shape = RoundedCornerShape(25.dp)
                )
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = texto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily(Font(R.font.lt_riwaya_regular)),
                color = Color.Black // Los botones mantienen el texto negro
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    Proyecto_CookingatHomeTheme {
        MenuScreen()
    }
}
//------------------------------------------


// x = mover a la izquierda || x- = mover a la derecha
// y = mover hacia bajo || y- = mover hacia arriba
// espacio de 80


/*si se desea ajustar la anchura del boton de
acuerdo a la longitud de la palabra, quitar la
linea de arriba y sustituirla con las 3 lineas de
abajo y eliminar la linea ".width(170.dp)"*/

//modifier = Modifier
// .wrapContentWidth() // ajusta el ancho al texto
// .height(55.dp),
