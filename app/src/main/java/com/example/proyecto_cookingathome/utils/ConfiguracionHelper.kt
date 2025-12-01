package com.example.proyecto_cookingathome.utils

import android.content.Context
import android.content.SharedPreferences

object ConfiguracionHelper {
    private const val PREFS_NAME = "cooking_at_home_prefs"
    private const val KEY_TEMA = "tema"
    private const val KEY_IDIOMA = "idioma"
    private const val KEY_NOTIFICACIONES = "notificaciones"
    private const val KEY_ID_USUARIO = "idUsuario"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ========== GUARDAR CONFIGURACIÓN ==========
    fun guardarConfiguracion(context: Context, tema: String, idioma: String, notificaciones: Boolean) {
        getPrefs(context).edit().apply {
            putString(KEY_TEMA, tema)
            putString(KEY_IDIOMA, idioma)
            putBoolean(KEY_NOTIFICACIONES, notificaciones)
            apply()
        }
    }

    fun guardarIdUsuario(context: Context, idUsuario: Int) {
        getPrefs(context).edit().apply {
            putInt(KEY_ID_USUARIO, idUsuario)
            apply()
        }
    }

    // ========== OBTENER CONFIGURACIÓN ==========
    fun obtenerTema(context: Context): String {
        return getPrefs(context).getString(KEY_TEMA, "Clásico") ?: "Clásico"
    }

    fun obtenerIdioma(context: Context): String {
        return getPrefs(context).getString(KEY_IDIOMA, "Español") ?: "Español"
    }

    fun obtenerNotificaciones(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_NOTIFICACIONES, true)
    }

    fun obtenerIdUsuario(context: Context): Int {
        return getPrefs(context).getInt(KEY_ID_USUARIO, -1)
    }

    // ========== OBTENER RECURSOS SEGÚN TEMA ==========
    fun obtenerFondo(context: Context): Int {
        return when (obtenerTema(context)) {
            "Oscuro" -> com.example.proyecto_cookingathome.R.drawable.fondo_negro
            else -> com.example.proyecto_cookingathome.R.drawable.fondo
        }
    }

    fun obtenerColorTexto(context: Context): androidx.compose.ui.graphics.Color {
        return when (obtenerTema(context)) {
            "Oscuro" -> androidx.compose.ui.graphics.Color.White
            else -> androidx.compose.ui.graphics.Color.Black
        }
    }

    // ========== OBTENER TEXTO SEGÚN IDIOMA ==========
    fun getString(context: Context, key: String): String {
        val idioma = obtenerIdioma(context)
        val codigo = if (idioma == "Inglés") "en" else "es"
        return Strings.get(key, codigo)
    }

    // ========== LIMPIAR AL CERRAR SESIÓN ==========
    fun limpiarConfiguracion(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}

// ========== OBJETO CON TODAS LAS TRADUCCIONES ==========
object Strings {
    private val translations = mapOf(
        // MENÚ
        "menu" to mapOf("es" to "Menú", "en" to "Menu"),
        "buscar" to mapOf("es" to "Buscar", "en" to "Search"),
        "biblioteca" to mapOf("es" to "Biblioteca", "en" to "Library"),
        "favoritos" to mapOf("es" to "Favoritos", "en" to "Favorites"),
        "galeria" to mapOf("es" to "Galería", "en" to "Gallery"),
        "configuracion" to mapOf("es" to "Configuración", "en" to "Settings"),

        // BIBLIOTECA
        "no_recetas" to mapOf("es" to "No tienes recetas guardadas.\n¡Crea tu primera receta!", "en" to "You don't have saved recipes.\nCreate your first recipe!"),
        "seleccionar_eliminar" to mapOf("es" to "Seleccione la receta que desea eliminar", "en" to "Select the recipe you want to delete"),

        // RECETA -- HECHO cancelar
        "descripcion" to mapOf("es" to "Descripción:", "en" to "Description"),
        "ingredientes" to mapOf("es" to "Ingredientes:", "en" to "Ingredients"),
        "pasos_preparar" to mapOf("es" to "Pasos a preparar", "en" to "Steps to prepare"),
        "sin_pasos" to mapOf("es" to "Sin pasos", "en" to "No steps"),
        "tiempo_preparacion" to mapOf("es" to "Tiempo de preparación:", "en" to "Preparation time"),
        "tipo_platillo" to mapOf("es" to "Tipo de platillo:", "en" to "Dish type:"),
        "regresar" to mapOf("es" to "Regresar", "en" to "Back"),
        "guardar" to mapOf("es" to "✅ Receta guardada exitosamente", "en" to "✅ Recipe saved successfully"),
        "receta_actualizada" to mapOf("es" to "✅ Receta Actualizada", "en" to "Update Recipe"),
        "error_actualizar" to mapOf("es" to "❌ Error al Actualizar", "en" to "❌ Error Update Recipe"),
        "err_guardar" to mapOf("es" to "❌ Error al guardar la receta", "en" to "❌ Error saving recipe"),
        "editar" to mapOf("es" to "Editar", "en" to "Edit"),
        "nombre_platillo" to mapOf("es" to "Ingrese el nombre del platillo", "en" to "Enter dish name"),
        "agregar_ingrediente" to mapOf("es" to "Agregar Ingrediente", "en" to "Add Ingredient"),
        "nombre" to mapOf("es" to "Nombre", "en" to "Name"),
        "cantidad" to mapOf("es" to "Cantidad", "en" to "Quantity"),
        "unidad" to mapOf("es" to "Unidad (gr, ml, taza, etc)", "en" to "Unit (gr, ml, cup, etc)"),
        "agregar" to mapOf("es" to "Agregar", "en" to "Add"),
        "cancelar" to mapOf("es" to "Cancelar", "en" to "Cancel"),
        "no_ingredientes" to mapOf("es" to "⚠️ No hay ingredientes agregados", "en" to "⚠️ There are no added ingredients"),

        // BÚSQUEDA -- hecho
        "busqueda" to mapOf("es" to "Búsqueda", "en" to "Search"),
        "buscar" to mapOf("es" to "Búscar", "en" to "Search"),
        "nombre_receta" to mapOf("es" to "Nombre de receta...", "en" to "Recipe name..."),
        "filtros" to mapOf("es" to "Filtros", "en" to "Filters"),
        "filtrar_tipo" to mapOf("es" to "Filtrar por tipo de platillo", "en" to "Filter by dish type"),
        "tipo_platillo" to mapOf("es" to "tipo de platillo:", "en" to "dish type:"),
        "ejemplo" to mapOf("es" to "Ej: Desayuno, Sopa, Postre", "en" to "breakfast, soup, dessert"),
        "agregar_filtro" to mapOf("es" to "+ Agregar filtro", "en" to "+ Add filter"),
        "filtro_activo" to mapOf("es" to "Filtro Activo:", "en" to "Active Filter:"),
        "aplicar" to mapOf("es" to "Aplicar", "en" to "Apply"),
        "no_encontrado" to mapOf("es" to "No se pudo encontrar una receta llamada", "en" to "Could not find a recipe named"),
        "intente_otro" to mapOf("es" to "Intente con un nombre diferente.", "en" to "Try with a different name."),
        "platillo" to mapOf("es" to "Platillo:", "en" to "Dish:"),
        "no_recetas_disponibles" to mapOf("es" to "No hay recetas disponibles", "en" to "No recipes available"),
        "cancelar" to mapOf("es" to "Cancelar", "en" to "Cancel"),


        // FAVORITOS -- hecho
        "no_favoritos" to mapOf("es" to "No tienes recetas favoritas.\n¡Explora y guarda tus favoritas!", "en" to "You don't have favorite recipes.\nExplore and save your favorites!"),
        "sin_favorito" to mapOf("es" to "No hay favoritos para eliminar", "en" to "There are no favorites to delete"),
        "seleccionar_favorito_eliminar" to mapOf("es" to "Seleccione la receta que desea eliminar de favoritos", "en" to "Select the recipe you want to remove from favorites"),
        "preguntar_eliminar" to mapOf("es" to "¿Eliminar de favoritos?", "en" to "Remove from favorites?"),
        "se_eliminara" to mapOf("es" to "Se eliminara", "en" to "It will be removed"),
        "de_favoritos" to mapOf("es" to "de tus favoritos.", "en" to "from your favorites."),
        "eliminado" to mapOf("es" to "✅ Eliminado de favoritos", "en" to "✅ Removed from favorites"),
        "err_eliminar" to mapOf("es" to "❌ error al eliminar", "en" to "❌ error deleting"),
        "guardar_pregunta" to mapOf("es" to "¿Guardar?", "en" to "Save?"),
        "favorito_exclamacion" to mapOf("es" to "¡Favorito!", "en" to "Favorite!"),

        // CONFIGURACIÓN
        "perfil" to mapOf("es" to "PERFIL", "en" to "PROFILE"),
        "apariencia" to mapOf("es" to "APARIENCIA", "en" to "APPEARANCE"),
        "notificaciones" to mapOf("es" to "NOTIFICACIONES", "en" to "NOTIFICATIONS"),
        "datos" to mapOf("es" to "DATOS", "en" to "DATA"),
        "tema" to mapOf("es" to "Tema", "en" to "Theme"),
        "clasico" to mapOf("es" to "Clásico", "en" to "Classic"),
        "oscuro" to mapOf("es" to "Oscuro", "en" to "Dark"),
        "idioma" to mapOf("es" to "Idioma", "en" to "Language"),
        "espanol" to mapOf("es" to "Español", "en" to "Spanish"),
        "ingles" to mapOf("es" to "Inglés", "en" to "English"),
        "activar_notificaciones" to mapOf("es" to "Activar notificaciones", "en" to "Enable notifications"),
        "mis_recetas" to mapOf("es" to "Mis recetas", "en" to "My recipes"),
        "guardar_cambios" to mapOf("es" to "💾 Guardar cambios", "en" to "Save changes"),
        "cerrar_sesion" to mapOf("es" to "Cerrar sesión", "en" to "Log out"),
        "editar_perfil" to mapOf("es" to "Editar perfil", "en" to "Edit profile"),
        "correo" to mapOf("es" to "Correo", "en" to "Email"),
        "genero" to mapOf("es" to "Género", "en" to "Gender"),
        "rol" to mapOf("es" to "Rol", "en" to "Role"),
        "sin_descripcion" to mapOf("es" to "Sin descripción", "en" to "No description"),
        "no_especificado" to mapOf("es" to "No especificado", "en" to "Not specified"),

        // USUARIO
        "editar_perfil_titulo" to mapOf("es" to "Editar Perfil", "en" to "Edit Profile"),
        "nombre_usuario" to mapOf("es" to "Nombre de usuario", "en" to "Username"),
        "nueva_contrasena" to mapOf("es" to "Nueva Contraseña (dejar vacío para no cambiar)", "en" to "New Password (leave empty to not change)"),
        "confirmar_contrasena" to mapOf("es" to "Confirmar Contraseña", "en" to "Confirm Password"),
        "correo_electronico" to mapOf("es" to "Correo electrónico", "en" to "Email address"),
        "seleccionar_genero" to mapOf("es" to "Selecciona un género", "en" to "Select a gender"),
        "seleccionar_rol" to mapOf("es" to "Selecciona un rol", "en" to "Select a role"),
        "mostrar_contrasena" to mapOf("es" to "Mostrar contraseña", "en" to "Show password"),

        // MENSAJES
        "completa_campos" to mapOf("es" to "⚠️ Por favor completa todos los campos", "en" to "⚠️ Please fill in all fields"),
        "agrega_ingrediente" to mapOf("es" to "❌ Agrega al menos un ingrediente", "en" to "❌ Add at least one ingredient"),
        "receta_guardada" to mapOf("es" to "Receta guardada exitosamente", "en" to "Recipe saved successfully"),
        "error_guardar" to mapOf("es" to "Error al guardar la receta", "en" to "Error saving recipe"),
        "receta_eliminada" to mapOf("es" to "Receta eliminada", "en" to "Recipe deleted"),
        "error_eliminar" to mapOf("es" to "Error al eliminar", "en" to "Error deleting"),
        "confirmar_eliminar_receta" to mapOf("es" to "¿Estás seguro de eliminar esta receta?", "en" to "Are you sure you want to delete this recipe?"),
        "aceptar" to mapOf("es" to "Aceptar", "en" to "Accept"),
        "eliminado_favoritos" to mapOf("es" to "Eliminado de favoritos", "en" to "Removed from favorites"),
        "agregado_favoritos" to mapOf("es" to "Agregado a favoritos", "en" to "Added to favorites"),
        "configuracion_guardada" to mapOf("es" to "Configuración guardada", "en" to "Settings saved"),
        "configuracion_actualizada" to mapOf("es" to "Configuración actualizada", "en" to "Settings updated"),
        "confirmar_cerrar_sesion" to mapOf("es" to "¿Estás seguro de que deseas cerrar sesión?", "en" to "Are you sure you want to log out?"),
        "si_cerrar_sesion" to mapOf("es" to "Sí, cerrar sesión", "en" to "Yes, log out"),
        "perfil_actualizado" to mapOf("es" to "✅ Perfil actualizado correctamente", "en" to "✅ Profile updated successfully"),
        "error_actualizar_perfil" to mapOf("es" to "❌ Error al actualizar perfil", "en" to "❌ Error updating profile"),
        "contrasenas_no_coinciden" to mapOf("es" to "❌ Las contraseñas no coinciden", "en" to "❌ Passwords do not match"),
        "campos_obligatorios" to mapOf("es" to "❌ Completa los campos obligatorios", "en" to "❌ Fill in required fields"),

        // DIÁLOGOS
        "eliminar_favorito_titulo" to mapOf("es" to "¿Eliminar de favoritos?", "en" to "Remove from favorites?"),
        "eliminar_favorito_mensaje" to mapOf("es" to "Se eliminará de tus favoritos.", "en" to "It will be removed from your favorites."),
        "eliminar" to mapOf("es" to "Eliminar", "en" to "Delete"),
        "cerrar_sesion_titulo" to mapOf("es" to "¿Cerrar sesión?", "en" to "Log out?"),

        // VARIOS
        "ver_receta" to mapOf("es" to "Ver Receta", "en" to "View Recipe"),
        "proximamente" to mapOf("es" to "Próximamente:", "en" to "Coming soon:"),
        "detalles_receta" to mapOf("es" to "Detalles de la receta", "en" to "Recipe details"),

        //Videos / Fotos
        "fotos" to mapOf("es" to "Fotos:", "en" to "Photos:"),
        "videos" to mapOf("es" to "Videos:", "en" to "Videos:"),
        "No_video" to mapOf("es" to "No hay Videos Agregados", "en" to "There are no added Videos"),
        "No_foto" to mapOf("es" to "No hay Fotos Agregados", "en" to "There are no added Photos"),
        "No_foto_eliminar" to mapOf("es" to "Esta foto está siendo usado en una receta y no se puede eliminar", "en" to "This Photo is being used in a recipe and cannot be removed."),
        "No_video_eliminar" to mapOf("es" to "Este Video está siendo usado en una receta y no se puede eliminar", "en" to "This video is being used in a recipe and cannot be removed.")

    )

    fun get(key: String, idioma: String = "es"): String {
        return translations[key]?.get(idioma) ?: key
    }
}