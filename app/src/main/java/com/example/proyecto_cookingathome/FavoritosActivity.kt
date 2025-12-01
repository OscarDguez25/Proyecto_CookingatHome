package com.example.proyecto_cookingathome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.net.Uri
import coil3.compose.AsyncImage
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyecto_cookingathome.DB.DBManager
import com.example.proyecto_cookingathome.ui.theme.Proyecto_CookingatHomeTheme

// Data class para recetas favoritas
data class RecetaFavorita(
    val idReceta: Int,
    val idFavorito: Int,
    val nombre: String,
    val descripcion: String,
    val tipoPlatillo: String,
    val nombreUsuario: String,
    val urlPortada: String? = null // URL de la foto de portada
)

class FavoritosActivity : ComponentActivity() {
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
                    FavoritosScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@Composable
fun FavoritosScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current

    // OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    val SeElimina = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "se_eliminara")
    val TuFavoritos = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "de_favoritos")


    // Estado para la lista de favoritos
    var listaFavoritos by remember { mutableStateOf(listOf<RecetaFavorita>()) }

    // Estado para el modo eliminar
    var modoEliminar by remember { mutableStateOf(false) }
    var favoritoSeleccionado by remember { mutableStateOf<RecetaFavorita?>(null) }
    var mostrarDialogoConfirmacion by remember { mutableStateOf(false) }

    // Función para cargar favoritos desde la BD
    fun cargarFavoritos() {
        val dbManager = DBManager(context)
        dbManager.abrir()
        val cursor = dbManager.obtenerRecetasFavoritas(idUsuario)
        val favoritos = mutableListOf<RecetaFavorita>()

        cursor?.let {
            while (it.moveToNext()) {
                val idReceta = it.getInt(it.getColumnIndexOrThrow("idReceta"))
                val idFavorito = it.getInt(it.getColumnIndexOrThrow("idFavorito"))
                val nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                val descripcion = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                val tipo = it.getString(it.getColumnIndexOrThrow("tipoPlatillo")) ?: ""
                val usuario = it.getString(it.getColumnIndexOrThrow("nombreUsuario"))

                // 🆕 Obtener foto de portada
                var urlPortada: String? = null
                val cursorPortada = dbManager.obtenerFotoPortada(idReceta)
                cursorPortada?.let { cp ->
                    if (cp.moveToFirst()) {
                        urlPortada = cp.getString(cp.getColumnIndexOrThrow("url"))
                    }
                    cp.close()
                }

                favoritos.add(RecetaFavorita(idReceta, idFavorito, nombre, descripcion, tipo, usuario, urlPortada))
            }
            it.close()
        }
        dbManager.cerrar()
        listaFavoritos = favoritos
    }

    // Cargar favoritos al iniciar
    LaunchedEffect(Unit) {
        cargarFavoritos()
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
            modifier = Modifier.fillMaxSize()
        ) {

            // x = mover a la izquierda || x- = mover a la derecha
            // y = mover hacia bajo || y- = mover hacia arriba
            // espacio de 80

            // TÍTULO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp), //controla la altura
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "favoritos"),
                    color = colorTexto,
                    style = TextStyle(
                        fontSize = 42.sp,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                )
            }

            // Mensaje cuando está en modo eliminar
            if (modoEliminar) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "seleccionar_favorito_eliminar"),
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            // GRID DE RECETAS FAVORITAS
            if (listaFavoritos.isEmpty()) {
                // Mensaje cuando no hay favoritos
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "⭐",
                            fontSize = 60.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_favoritos"),
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            color = colorTexto
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaFavoritos) { favorito ->
                        TarjetaFavorito(
                            favorito = favorito,
                            modoEliminar = modoEliminar,
                            onClick = {
                                if (modoEliminar) {
                                    favoritoSeleccionado = favorito
                                    mostrarDialogoConfirmacion = true
                                } else {
                                    // Navegar a VerRecetaActivity (viene de búsqueda para mostrar favoritos)
                                    val intent = Intent(context, VerRecetaActivity::class.java)
                                    intent.putExtra("idReceta", favorito.idReceta)
                                    intent.putExtra("idUsuario", idUsuario)
                                    intent.putExtra("nombreUsuario", nombreUsuario)
                                    intent.putExtra("origen", "busqueda") // Mostrar como búsqueda
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }
                }
            }

            // BARRA DE BOTONES INFERIOR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically // coloca el contenido abajo a la izquierda
            ) {
                // BOTÓN REGRESAR
                Image(
                    painter = painterResource(id = R.drawable.regresar),
                    contentDescription = "Regresar",
                    modifier = Modifier
                        .size(70.dp)
                        .clickable {
                            if (modoEliminar) {
                                modoEliminar = false
                            } else {
                                (context as? Activity)?.finish()
                            }
                        }
                )

                // BOTÓN ELIMINAR
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            if (modoEliminar) Color(0xFFFFCCCC) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = if (modoEliminar) 2.dp else 0.dp,
                            color = if (modoEliminar) Color.Red else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icono_eliminar),
                        contentDescription = "Eliminar",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clickable {
                                if (listaFavoritos.isEmpty()) {
                                    android.widget.Toast
                                        .makeText(
                                            context,
                                            com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "sin_favorito"),
                                            android.widget.Toast.LENGTH_SHORT
                                        )
                                        .show()
                                } else {
                                    modoEliminar = !modoEliminar
                                }
                            }
                    )
                }
            }
        }

        // DIÁLOGO DE CONFIRMACIÓN PARA ELIMINAR
        if (mostrarDialogoConfirmacion && favoritoSeleccionado != null) {
            AlertDialog(
                onDismissRequest = {
                    mostrarDialogoConfirmacion = false
                    favoritoSeleccionado = null
                },
                title = {
                    Text(
                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "preguntar_eliminar"),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("$SeElimina \"${favoritoSeleccionado!!.nombre}\" $TuFavoritos")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // Eliminar favorito
                            val dbManager = DBManager(context)
                            dbManager.abrir()

                            val resultado = dbManager.eliminarFavorito(favoritoSeleccionado!!.idFavorito)
                            dbManager.cerrar()

                            if (resultado > 0) {
                                android.widget.Toast
                                    .makeText(
                                        context,
                                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "eliminado"),
                                        android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                                cargarFavoritos() // Recargar lista
                            } else {
                                android.widget.Toast
                                    .makeText(
                                        context,
                                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "err_eliminar"),
                                        android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                            }

                            mostrarDialogoConfirmacion = false
                            favoritoSeleccionado = null
                            modoEliminar = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "eliminar"), color = Color.White)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            mostrarDialogoConfirmacion = false
                            favoritoSeleccionado = null
                            modoEliminar = false
                        }
                    ) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "cancelar"))
                    }
                }
            )
        }
    }
}

@Composable
fun TarjetaFavorito(
    favorito: RecetaFavorita,
    modoEliminar: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { onClick() }
            .border(
                width = if (modoEliminar) 3.dp else 0.dp,
                color = if (modoEliminar) Color.Red else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Indicador de favorito
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text("⭐", fontSize = 20.sp)
            }

            // 🆕 Imagen de portada (con AsyncImage)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (favorito.urlPortada != null && !favorito.urlPortada.startsWith("drawable://")) {
                    // Mostrar foto real
                    AsyncImage(
                        model = Uri.parse(favorito.urlPortada),
                        contentDescription = "Portada",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Mostrar icono por defecto
                    Image(
                        painter = painterResource(id = R.drawable.posti_portada),
                        contentDescription = "Sin portada",
                        modifier = Modifier.size(60.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Nombre de la receta
            Text(
                text = favorito.nombre,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            // Tipo de platillo
            Text(
                text = favorito.tipoPlatillo,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Usuario creador
            Text(
                text = "By: ${favorito.nombreUsuario}",
                fontSize = 11.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritosScreenPreview() {
    Proyecto_CookingatHomeTheme {
        FavoritosScreen()
    }
}
//------------------------------------------
//------------------------------------------
//------------------------------------------
