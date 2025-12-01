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

// Data class para representar una receta
data class RecetaItem(
    val idReceta: Int,
    val nombre: String,
    val descripcion: String,
    val tipoPlatillo: String,
    val urlPortada: String? = null // URL de la foto de portada
)

class BibliotecaActivity : ComponentActivity() {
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
                    BibliotecaScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@Composable
fun BibliotecaScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current

    // ✅ OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    // Estado para la lista de recetas
    var listaRecetas by remember { mutableStateOf(listOf<RecetaItem>()) }

    // Estado para el modo eliminar
    var modoEliminar by remember { mutableStateOf(false) }
    var recetaSeleccionada by remember { mutableStateOf<RecetaItem?>(null) }
    var mostrarDialogoConfirmacion by remember { mutableStateOf(false) }

    // Función para cargar recetas desde la BD
    fun cargarRecetas() {
        val dbManager = DBManager(context)
        dbManager.abrir()
        val cursor = dbManager.obtenerRecetasPorUsuario(idUsuario)
        val recetas = mutableListOf<RecetaItem>()

        cursor?.let {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow("idReceta"))
                val nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                val descripcion = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                val tipo = it.getString(it.getColumnIndexOrThrow("tipoPlatillo")) ?: ""

                // 🆕 Obtener foto de portada
                var urlPortada: String? = null
                val cursorPortada = dbManager.obtenerFotoPortada(id)
                cursorPortada?.let { cp ->
                    if (cp.moveToFirst()) {
                        urlPortada = cp.getString(cp.getColumnIndexOrThrow("url"))
                    }
                    cp.close()
                }

                recetas.add(RecetaItem(id, nombre, descripcion, tipo, urlPortada))
            }
            it.close()
        }
        dbManager.cerrar()
        listaRecetas = recetas
    }

    // Cargar recetas al iniciar
    LaunchedEffect(Unit) {
        cargarRecetas()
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

        // x = mover a la izquierda || x- = mover a la derecha
        // y = mover hacia bajo || y- = mover hacia arriba
        // espacio de 80

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // TÍTULO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "biblioteca"),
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
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "seleccionar_eliminar"),
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            // GRID DE RECETAS
            if (listaRecetas.isEmpty()) {
                // Mensaje cuando no hay recetas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_recetas"),
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        color = colorTexto
                    )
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
                    items(listaRecetas) { receta ->
                        TarjetaReceta(
                            receta = receta,
                            modoEliminar = modoEliminar,
                            onClick = {
                                if (modoEliminar) {
                                    recetaSeleccionada = receta
                                    mostrarDialogoConfirmacion = true
                                } else {
                                    // Navegar a VerRecetaActivity
                                    val intent = Intent(context, VerRecetaActivity::class.java)
                                    intent.putExtra("idReceta", receta.idReceta)
                                    intent.putExtra("idUsuario", idUsuario)
                                    intent.putExtra("nombreUsuario", nombreUsuario)
                                    intent.putExtra("origen", "biblioteca") // ← Indicar origen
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
                verticalAlignment = Alignment.CenterVertically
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
                                if (listaRecetas.isEmpty()) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "No hay recetas para eliminar",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    modoEliminar = !modoEliminar
                                }
                            }
                    )
                }

                // BOTÓN AGREGAR
                Image(
                    painter = painterResource(id = R.drawable.icono_agregar),
                    contentDescription = "Agregar",
                    modifier = Modifier
                        .size(70.dp)
                        .clickable {
                            val intent = Intent(context, RecetaActivity::class.java)
                            intent.putExtra("idUsuario", idUsuario)
                            intent.putExtra("nombreUsuario", nombreUsuario)
                            context.startActivity(intent)
                        }
                )
            }
        }

        // DIÁLOGO DE CONFIRMACIÓN PARA ELIMINAR
        if (mostrarDialogoConfirmacion && recetaSeleccionada != null) {
            AlertDialog(
                onDismissRequest = {
                    mostrarDialogoConfirmacion = false
                    recetaSeleccionada = null
                },
                title = {
                    Text(
                        com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "confirmar_eliminar_receta"),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("${com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "eliminar")}: \"${recetaSeleccionada!!.nombre}\"")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // Eliminar la receta
                            val dbManager = DBManager(context)
                            dbManager.abrir()

                            // Primero eliminar ingredientes asociados
                            val cursor = dbManager.obtenerIngredientesPorReceta(recetaSeleccionada!!.idReceta)
                            cursor?.let {
                                while (it.moveToNext()) {
                                    val idIng = it.getInt(it.getColumnIndexOrThrow("idIngrediente"))
                                    dbManager.eliminarIngrediente(idIng)
                                }
                                it.close()
                            }

                            // Luego eliminar la receta
                            val resultado = dbManager.eliminarReceta(recetaSeleccionada!!.idReceta)
                            dbManager.cerrar()

                            if (resultado > 0) {
                                android.widget.Toast.makeText(
                                    context,
                                    "✅ ${com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "receta_eliminada")}",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                                cargarRecetas() // Recargar lista
                            } else {
                                android.widget.Toast.makeText(
                                    context,
                                    "❌ ${com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "error_eliminar")}",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }

                            mostrarDialogoConfirmacion = false
                            recetaSeleccionada = null
                            modoEliminar = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "aceptar"), color = Color.White)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            mostrarDialogoConfirmacion = false
                            recetaSeleccionada = null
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
fun TarjetaReceta(
    receta: RecetaItem,
    modoEliminar: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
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
            // 🆕 Imagen de portada (con AsyncImage)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (receta.urlPortada != null && !receta.urlPortada.startsWith("drawable://")) {
                    // Mostrar foto real
                    AsyncImage(
                        model = Uri.parse(receta.urlPortada),
                        contentDescription = "Portada",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Mostrar icono por defecto
                    Image(
                        painter = painterResource(id = R.drawable.posti_portada),
                        contentDescription = "Sin portada",
                        modifier = Modifier.size(80.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nombre de la receta
            Text(
                text = receta.nombre,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            // Tipo de platillo
            Text(
                text = receta.tipoPlatillo,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
//------------------------------------------

//------------------------------------------

//------------------------------------------

