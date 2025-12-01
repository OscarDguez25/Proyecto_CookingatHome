
package com.example.proyecto_cookingathome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.net.Uri
import coil3.compose.AsyncImage
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

// Data class para las recetas en búsqueda
data class RecetaBusqueda(
    val idReceta: Int,
    val nombre: String,
    val descripcion: String,
    val tipoPlatillo: String,
    val nombreUsuario: String,
    var esFavorito: Boolean = false,
    val urlPortada: String? = null // URL de la foto de portada
)

class BuscarActivity : ComponentActivity() {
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
                    BuscarScreen(idUsuario = idUsuario, nombreUsuario = nombreUsuario)
                }
            }
        }
    }
}

@Composable
fun BuscarScreen(idUsuario: Int = -1, nombreUsuario: String = "") {
    val context = LocalContext.current

    //  OBTENER CONFIGURACIÓN
    val fondoRes = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerFondo(context)
    val colorTexto = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.obtenerColorTexto(context)

    val noEncontrado = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_encontrado")
    val intentarOtro = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "intente_otro")

    // Estados de búsqueda
    var textoBusqueda by remember { mutableStateOf("") }
    var listaRecetas by remember { mutableStateOf(listOf<RecetaBusqueda>()) }
    var mostrarDialogoFiltros by remember { mutableStateOf(false) }
    var filtrosActivos by remember { mutableStateOf(listOf<String>()) }

    // Estados para agregar filtros
    var nuevoFiltro by remember { mutableStateOf("") }

    // Función para realizar búsqueda
    fun realizarBusqueda() {
        val dbManager = DBManager(context)
        dbManager.abrir()

        val cursor = when {
            // Caso 1: Búsqueda + Filtros
            textoBusqueda.isNotEmpty() && filtrosActivos.isNotEmpty() -> {
                dbManager.buscarRecetasPorNombreYTipo(textoBusqueda, filtrosActivos)
            }
            // Caso 2: Solo Filtros
            textoBusqueda.isEmpty() && filtrosActivos.isNotEmpty() -> {
                dbManager.buscarRecetasPorTipo(filtrosActivos)
            }
            // Caso 3: Solo Búsqueda
            textoBusqueda.isNotEmpty() && filtrosActivos.isEmpty() -> {
                dbManager.buscarRecetasPorNombre(textoBusqueda)
            }
            // Caso 4: Sin búsqueda ni filtros (mostrar todas)
            else -> {
                dbManager.obtenerTodasLasRecetas()
            }
        }

        val recetas = mutableListOf<RecetaBusqueda>()
        cursor?.let {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow("idReceta"))
                val nombre = it.getString(it.getColumnIndexOrThrow("nombre"))
                val desc = it.getString(it.getColumnIndexOrThrow("descripcion")) ?: ""
                val tipo = it.getString(it.getColumnIndexOrThrow("tipoPlatillo")) ?: ""
                val usuario = it.getString(it.getColumnIndexOrThrow("nombreUsuario"))
                val esFav = dbManager.esFavorito(idUsuario, id)

                // 🆕 Obtener foto de portada
                var urlPortada: String? = null
                val cursorPortada = dbManager.obtenerFotoPortada(id)
                cursorPortada?.let { cp ->
                    if (cp.moveToFirst()) {
                        urlPortada = cp.getString(cp.getColumnIndexOrThrow("url"))
                    }
                    cp.close()
                }

                recetas.add(RecetaBusqueda(id, nombre, desc, tipo, usuario, esFav, urlPortada))
            }
            it.close()
        }
        dbManager.cerrar()

        listaRecetas = recetas
    }

    // Cargar todas las recetas al iniciar
    LaunchedEffect(Unit) {
        realizarBusqueda()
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
            // TÍTULO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "busqueda"),
                    color = colorTexto,
                    style = TextStyle(
                        fontSize = 42.sp,
                        fontFamily = FontFamily(Font(R.font.lt_riwaya_regular))
                    )
                )
            }

            // BARRA DE BÚSQUEDA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Botón BUSCAR
                Button(
                    onClick = { realizarBusqueda() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDAA520)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "buscar"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Campo de texto
                TextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    placeholder = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "nombre_receta")) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(25.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Botón FILTROS
                IconButton(
                    onClick = { mostrarDialogoFiltros = true },
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            if (filtrosActivos.isNotEmpty()) Color(0xFFFFE4B5) else Color.White,
                            RoundedCornerShape(25.dp)
                        )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.icono_configuracion),
                        contentDescription = "Filtros",
                        modifier = Modifier.size(30.dp),
                        tint = Color.Unspecified
                    )
                }
            }

            // FILTROS ACTIVOS
            if (filtrosActivos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "filtros"), fontWeight = FontWeight.Bold)
                    filtrosActivos.forEach { filtro ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFDAA520), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(filtro, color = Color.White, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "✖",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable {
                                        filtrosActivos = filtrosActivos - filtro
                                        realizarBusqueda()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // LISTA DE RECETAS
            if (listaRecetas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (textoBusqueda.isNotEmpty()) {
                            "$noEncontrado \n\"$textoBusqueda\"\n\n $intentarOtro"
                        } else {
                            com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "no_recetas_disponibles")
                        },
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaRecetas) { receta ->
                        TarjetaRecetaBusqueda(
                            receta = receta,
                            onClick = {
                                val intent = Intent(context, VerRecetaActivity::class.java)
                                intent.putExtra("idReceta", receta.idReceta)
                                intent.putExtra("idUsuario", idUsuario)
                                intent.putExtra("nombreUsuario", nombreUsuario)
                                intent.putExtra("origen", "busqueda") // ← Indicar origen
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }

            // BOTÓN REGRESAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                Image(
                    painter = painterResource(id = R.drawable.regresar),
                    contentDescription = "Regresar",
                    modifier = Modifier
                        .size(70.dp)
                        .clickable {
                            (context as? Activity)?.finish()
                        }
                )
            }
        }

        // DIÁLOGO DE FILTROS
        if (mostrarDialogoFiltros) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoFiltros = false },
                title = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "filtrar_tipo")) },
                text = {
                    Column {
                        TextField(
                            value = nuevoFiltro,
                            onValueChange = { nuevoFiltro = it },
                            label = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "tipo_platillo")) },
                            singleLine = true,
                            placeholder = { Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "ejemplo")) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (nuevoFiltro.isNotEmpty()) {
                                    filtrosActivos = filtrosActivos + nuevoFiltro
                                    nuevoFiltro = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "agregar_filtro"))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (filtrosActivos.isNotEmpty()) {
                            Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "filtro_activo"), fontWeight = FontWeight.Bold)
                            filtrosActivos.forEach { filtro ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(filtro)
                                    Text(
                                        "✖",
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            filtrosActivos = filtrosActivos - filtro
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        mostrarDialogoFiltros = false
                        realizarBusqueda()
                    }) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "aplicar"))
                    }
                },
                dismissButton = {
                    Button(onClick = { mostrarDialogoFiltros = false }) {
                        Text(com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "cancelar"))
                    }
                }
            )
        }
    }
}

@Composable
fun TarjetaRecetaBusqueda(
    receta: RecetaBusqueda,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 🆕 IMAGEN (ahora con AsyncImage)
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF9E6), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (receta.urlPortada != null && !receta.urlPortada.startsWith("drawable://")) {
                    // Mostrar foto real
                    AsyncImage(
                        model = Uri.parse(receta.urlPortada),
                        contentDescription = "Portada de ${receta.nombre}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Mostrar icono por defecto
                    Image(
                        painter = painterResource(id = R.drawable.icono_marco),
                        contentDescription = "Sin portada",
                        modifier = Modifier.size(80.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // INFORMACIÓN
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "platillo") + ":",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = receta.nombre,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "By: ${receta.nombreUsuario}",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = com.example.proyecto_cookingathome.utils.ConfiguracionHelper.getString(context, "descripcion") + ":",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = receta.descripcion,
                    fontSize = 14.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BuscarScreenPreview() {
    Proyecto_CookingatHomeTheme {
        BuscarScreen()
    }
}
//------------------------------------------
//------------------------------------------
//------------------------------------------
//------------------------------------------
//------------------------------------------
