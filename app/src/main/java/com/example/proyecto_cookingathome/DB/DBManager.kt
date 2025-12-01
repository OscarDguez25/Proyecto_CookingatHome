package com.example.proyecto_cookingathome.DB

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase

// para ver el contenido de la base de datos, acceder al App inspection del programa

class DBManager(context: Context) {
    companion object {
        const val DB_NAME = "cooking_at_home.db"
        const val DB_VERSION = 1

        // Tabla Roles
        const val TABLA_ROL_CREATE = """
            CREATE TABLE roles (
                idRol INTEGER PRIMARY KEY AUTOINCREMENT,
                rol TEXT NOT NULL
            )
        """

        // Tabla Configuración
        const val TABLA_CONFIGURACION_CREATE = """
            CREATE TABLE configuracion (
                idConfiguracion INTEGER PRIMARY KEY AUTOINCREMENT,
                idioma TEXT,
                tema TEXT,
                notificaciones INTEGER
            )
        """

        // Tabla Usuario
        const val TABLA_USUARIO_CREATE = """
            CREATE TABLE usuario (
                idUsuario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                contrasena TEXT NOT NULL,
                correo TEXT NOT NULL,
                descripcion TEXT,
                genero TEXT,
                idRol INTEGER,
                fechaCreacion TEXT,
                fechaModificacion TEXT,
                idConfiguracion INTEGER,
                FOREIGN KEY(idRol) REFERENCES roles(idRol),
                FOREIGN KEY(idConfiguracion) REFERENCES configuracion(idConfiguracion)
            )
        """

        // Tabla Receta
        const val TABLA_RECETA_CREATE = """
            CREATE TABLE receta (
                idReceta INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                descripcion TEXT,
                pasosPreparacion TEXT,
                fechaCreacion TEXT,
                fechaModificacion TEXT,
                idUsuario INTEGER,
                tiempoPreparacion TEXT,
                tipoPlatillo TEXT,
                FOREIGN KEY(idUsuario) REFERENCES usuario(idUsuario)
            )
        """

        // Tabla Ingrediente
        const val TABLA_INGREDIENTE_CREATE = """
            CREATE TABLE ingrediente (
                idIngrediente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT,
                cantidad TEXT,
                unidadMedida TEXT,
                idReceta INTEGER,
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """

        // Tabla Favoritos
        const val TABLA_FAVORITO_CREATE = """
            CREATE TABLE favoritos (
                idFavorito INTEGER PRIMARY KEY AUTOINCREMENT,
                idUsuario INTEGER,
                idReceta INTEGER,
                fechaGuardado TEXT,
                FOREIGN KEY(idUsuario) REFERENCES usuario(idUsuario),
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """

        // Tabla Video
        const val TABLA_VIDEO_CREATE = """
            CREATE TABLE video (
                idVideo INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT,
                idReceta INTEGER,
                fechaSubida TEXT,
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """

        // Tabla Foto
        const val TABLA_FOTO_CREATE = """
            CREATE TABLE foto (
                idFoto INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT,
                idReceta INTEGER,
                esPortada INTEGER DEFAULT 0,
                fechaSubida TEXT,
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """

        // Tabla Audio
        const val TABLA_AUDIO_CREATE = """
            CREATE TABLE audio (
                idAudio INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT,
                idReceta INTEGER,
                fechaSubida TEXT,
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """

        // Tabla Comentario
        const val TABLA_COMENTARIO_CREATE = """
            CREATE TABLE comentario (
                idComentario INTEGER PRIMARY KEY AUTOINCREMENT,
                idUsuario INTEGER,
                idReceta INTEGER,
                textoComentario TEXT,
                fechaComentario TEXT,
                FOREIGN KEY(idUsuario) REFERENCES usuario(idUsuario),
                FOREIGN KEY(idReceta) REFERENCES receta(idReceta)
            )
        """
    }

    private var conexion: Conexion = Conexion(context)
    private var baseDeDatos: SQLiteDatabase? = null

    @Throws(SQLException::class)
    fun abrir(): DBManager {
        baseDeDatos = conexion.writableDatabase
        return this
    }

    fun cerrar() {
        conexion.close()
    }

    fun getDatabase(): SQLiteDatabase? {
        return baseDeDatos
    }


    // ----------------- CRUD USUARIO -----------------------------------------------

    // CREATE: Insertar nuevo usuario
    fun insertarUsuario(
        nombre: String,
        contrasena: String,
        correo: String,
        descripcion: String,
        genero: String,
        idRol: Int,
        fechaCreacion: String,
        fechaModificacion: String,
        idConfiguracion: Int
    ): Long {
        val valores = android.content.ContentValues().apply {
            put("nombre", nombre)
            put("contrasena", contrasena)
            put("correo", correo)
            put("descripcion", descripcion)
            put("genero", genero)
            put("idRol", idRol)
            put("fechaCreacion", fechaCreacion)
            put("fechaModificacion", fechaModificacion)
            put("idConfiguracion", idConfiguracion)
        }
        return baseDeDatos?.insert("usuario", null, valores) ?: -1
    }

    // READ: Verificar login de usuario
    fun verificarUsuario(nombre: String, contrasena: String): Boolean {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT * FROM usuario WHERE nombre = ? AND contrasena = ?",
            arrayOf(nombre, contrasena)
        )
        val existe = cursor?.count ?: 0 > 0
        cursor?.close()
        return existe
    }

    // READ: Obtener usuario por nombre
    fun obtenerUsuarioPorNombre(nombre: String): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM usuario WHERE nombre = ?",
            arrayOf(nombre)
        )
    }

    // UPDATE: Actualizar usuario
    fun actualizarUsuario(
        idUsuario: Int,
        nuevoCorreo: String,
        nuevaDescripcion: String
    ): Int {
        val valores = android.content.ContentValues().apply {
            put("correo", nuevoCorreo)
            put("descripcion", nuevaDescripcion)
            put("fechaModificacion", obtenerFechaActual())
        }
        return baseDeDatos?.update("usuario", valores, "idUsuario = ?", arrayOf(idUsuario.toString())) ?: 0
    }

    // DELETE: Eliminar usuario
    fun eliminarUsuario(idUsuario: Int): Int {
        return baseDeDatos?.delete("usuario", "idUsuario = ?", arrayOf(idUsuario.toString())) ?: 0
    }

    // Función auxiliar para obtener fecha actual
    private fun obtenerFechaActual(): String {
        val formato = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        return formato.format(java.util.Date())
    }


    fun obtenerIdUsuario(nombre: String, contrasena: String): Int {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT idUsuario FROM usuario WHERE nombre = ? AND contrasena = ?",
            arrayOf(nombre, contrasena)
        )
        var idUsuario = -1
        if (cursor?.moveToFirst() == true) {
            idUsuario = cursor.getInt(0)
        }
        cursor?.close()
        return idUsuario
    }



    // ----------------- CRUD ROLES -----------------------------------------------
    fun insertarRol(rol: String): Long {
        val valores = android.content.ContentValues().apply {
            put("rol", rol)
        }
        return baseDeDatos?.insert("roles", null, valores) ?: -1
    }

    fun obtenerRoles(): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM roles", null)
    }

    fun actualizarRol(idRol: Int, nuevoRol: String): Int {
        val valores = android.content.ContentValues().apply {
            put("rol", nuevoRol)
        }
        return baseDeDatos?.update("roles", valores, "idRol = ?", arrayOf(idRol.toString())) ?: 0
    }

    fun eliminarRol(idRol: Int): Int {
        return baseDeDatos?.delete("roles", "idRol = ?", arrayOf(idRol.toString())) ?: 0
    }



    // ----------------- CRUD CONFIGURACIÓN -----------------------------------------------
    fun insertarConfiguracion(idioma: String, tema: String, notificaciones: Int): Long {
        val valores = android.content.ContentValues().apply {
            put("idioma", idioma)
            put("tema", tema)
            put("notificaciones", notificaciones)
        }
        return baseDeDatos?.insert("configuracion", null, valores) ?: -1
    }

    fun obtenerConfiguraciones(): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM configuracion", null)
    }

    fun actualizarConfiguracion(idConfiguracion: Int, idioma: String, tema: String, notificaciones: Int): Int {
        val valores = android.content.ContentValues().apply {
            put("idioma", idioma)
            put("tema", tema)
            put("notificaciones", notificaciones)
        }
        return baseDeDatos?.update("configuracion", valores, "idConfiguracion = ?", arrayOf(idConfiguracion.toString())) ?: 0
    }

    fun eliminarConfiguracion(idConfiguracion: Int): Int {
        return baseDeDatos?.delete("configuracion", "idConfiguracion = ?", arrayOf(idConfiguracion.toString())) ?: 0
    }









    // Obtener datos completos del usuario con su configuración
    fun obtenerUsuarioCompleto(idUsuario: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT u.*, c.idioma, c.tema, c.notificaciones, r.rol " +
                    "FROM usuario u " +
                    "LEFT JOIN configuracion c ON u.idConfiguracion = c.idConfiguracion " +
                    "LEFT JOIN roles r ON u.idRol = r.idRol " +
                    "WHERE u.idUsuario = ?",
            arrayOf(idUsuario.toString())
        )
    }

    // Obtener configuración por ID
    fun obtenerConfiguracionPorId(idConfiguracion: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM configuracion WHERE idConfiguracion = ?",
            arrayOf(idConfiguracion.toString())
        )
    }

    // Actualizar datos completos del usuario (incluyendo contraseña)
    fun actualizarUsuarioCompleto(
        idUsuario: Int,
        nombre: String,
        contrasena: String,
        correo: String,
        descripcion: String,
        genero: String,
        idRol: Int
    ): Int {
        val valores = android.content.ContentValues().apply {
            put("nombre", nombre)
            put("contrasena", contrasena)
            put("correo", correo)
            put("descripcion", descripcion)
            put("genero", genero)
            put("idRol", idRol)
            put("fechaModificacion", obtenerFechaActual())
        }
        return baseDeDatos?.update("usuario", valores, "idUsuario = ?", arrayOf(idUsuario.toString())) ?: 0
    }

    // Actualizar idConfiguracion del usuario
    fun actualizarIdConfiguracion(idUsuario: Int, nuevoIdConfiguracion: Int): Int {
        val valores = android.content.ContentValues().apply {
            put("idConfiguracion", nuevoIdConfiguracion)
            put("fechaModificacion", obtenerFechaActual())
        }
        return baseDeDatos?.update("usuario", valores, "idUsuario = ?", arrayOf(idUsuario.toString())) ?: 0
    }

    // Contar recetas del usuario
    fun contarRecetasUsuario(idUsuario: Int): Int {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT COUNT(*) FROM receta WHERE idUsuario = ?",
            arrayOf(idUsuario.toString())
        )
        var count = 0
        cursor?.let {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
            it.close()
        }
        return count
    }

    // Contar favoritos del usuario
    fun contarFavoritosUsuario(idUsuario: Int): Int {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT COUNT(*) FROM favoritos WHERE idUsuario = ?",
            arrayOf(idUsuario.toString())
        )
        var count = 0
        cursor?.let {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
            it.close()
        }
        return count
    }


    // ----------------- BÚSQUEDA DE RECETAS -----------------------------------------------

    // Buscar recetas por nombre (ignora mayúsculas/minúsculas, búsqueda parcial)
    fun buscarRecetasPorNombre(nombreBusqueda: String): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT r.*, u.nombre as nombreUsuario FROM receta r " +
                    "INNER JOIN usuario u ON r.idUsuario = u.idUsuario " +
                    "WHERE LOWER(r.nombre) LIKE LOWER(?) " +
                    "ORDER BY r.fechaCreacion DESC",
            arrayOf("%$nombreBusqueda%")
        )
    }

    // Buscar recetas por tipo de platillo
    fun buscarRecetasPorTipo(tiposPlatillo: List<String>): android.database.Cursor? {
        val placeholders = tiposPlatillo.joinToString(",") { "?" }
        return baseDeDatos?.rawQuery(
            "SELECT r.*, u.nombre as nombreUsuario FROM receta r " +
                    "INNER JOIN usuario u ON r.idUsuario = u.idUsuario " +
                    "WHERE LOWER(r.tipoPlatillo) IN (${tiposPlatillo.joinToString(",") { "LOWER(?)" }}) " +
                    "ORDER BY r.fechaCreacion DESC",
            tiposPlatillo.toTypedArray()
        )
    }

    // Buscar recetas por nombre Y tipo de platillo
    fun buscarRecetasPorNombreYTipo(nombreBusqueda: String, tiposPlatillo: List<String>): android.database.Cursor? {
        val params = mutableListOf("%$nombreBusqueda%")
        params.addAll(tiposPlatillo)

        return baseDeDatos?.rawQuery(
            "SELECT r.*, u.nombre as nombreUsuario FROM receta r " +
                    "INNER JOIN usuario u ON r.idUsuario = u.idUsuario " +
                    "WHERE LOWER(r.nombre) LIKE LOWER(?) " +
                    "AND LOWER(r.tipoPlatillo) IN (${tiposPlatillo.joinToString(",") { "LOWER(?)" }}) " +
                    "ORDER BY r.fechaCreacion DESC",
            params.toTypedArray()
        )
    }

    // Obtener todas las recetas (para mostrar todo cuando no hay búsqueda)
    fun obtenerTodasLasRecetas(): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT r.*, u.nombre as nombreUsuario FROM receta r " +
                    "INNER JOIN usuario u ON r.idUsuario = u.idUsuario " +
                    "ORDER BY r.fechaCreacion DESC",
            null
        )
    }

    // Verificar si una receta está en favoritos
    fun esFavorito(idUsuario: Int, idReceta: Int): Boolean {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT * FROM favoritos WHERE idUsuario = ? AND idReceta = ?",
            arrayOf(idUsuario.toString(), idReceta.toString())
        )
        val existe = (cursor?.count ?: 0) > 0
        cursor?.close()
        return existe
    }

    // Eliminar de favoritos (por si ya está agregado)
    fun eliminarFavoritoPorReceta(idUsuario: Int, idReceta: Int): Int {
        return baseDeDatos?.delete(
            "favoritos",
            "idUsuario = ? AND idReceta = ?",
            arrayOf(idUsuario.toString(), idReceta.toString())
        ) ?: 0
    }




    // ----------------- CRUD RECETA -----------------------------------------------
    fun insertarReceta(
        nombre: String,
        descripcion: String,
        pasosPreparacion: String,
        fechaCreacion: String,
        fechaModificacion: String,
        idUsuario: Int,
        tiempoPreparacion: String,
        tipoPlatillo: String
    ): Long {
        val valores = android.content.ContentValues().apply {
            put("nombre", nombre)
            put("descripcion", descripcion)
            put("pasosPreparacion", pasosPreparacion)
            put("fechaCreacion", fechaCreacion)
            put("fechaModificacion", fechaModificacion)
            put("idUsuario", idUsuario)
            put("tiempoPreparacion", tiempoPreparacion)
            put("tipoPlatillo", tipoPlatillo)
        }
        return baseDeDatos?.insert("receta", null, valores) ?: -1
    }

    // Obtener recetas por usuario específico
    fun obtenerRecetasPorUsuario(idUsuario: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM receta WHERE idUsuario = ? ORDER BY fechaCreacion DESC",
            arrayOf(idUsuario.toString())
        )
    }

    // Obtener una receta específica por su ID
    fun obtenerRecetaPorId(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM receta WHERE idReceta = ?",
            arrayOf(idReceta.toString())
        )
    }

    // Actualizar nombre de receta (función que faltaba)
    fun actualizarNombreReceta(idReceta: Int, nuevoNombre: String): Int {
        val valores = android.content.ContentValues().apply {
            put("nombre", nuevoNombre)
            put("fechaModificacion", obtenerFechaActual())
        }
        return baseDeDatos?.update("receta", valores, "idReceta = ?", arrayOf(idReceta.toString())) ?: 0
    }

    fun obtenerRecetas(): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM receta", null)
    }

    fun actualizarReceta(idReceta: Int, nuevaDescripcion: String, nuevaPreparacion: String, nuevoTiempo: String, nuevoTipoPlatillo: String): Int {
        val valores = android.content.ContentValues().apply {
            put("descripcion", nuevaDescripcion)
            put("pasosPreparacion", nuevaPreparacion)
            put("tiempoPreparacion", nuevoTiempo)
            put("tipoPlatillo", nuevoTipoPlatillo)
            put("fechaModificacion", obtenerFechaActual())
        }
        return baseDeDatos?.update("receta", valores, "idReceta = ?", arrayOf(idReceta.toString())) ?: 0
    }

    fun eliminarReceta(idReceta: Int): Int {
        return baseDeDatos?.delete("receta", "idReceta = ?", arrayOf(idReceta.toString())) ?: 0
    }




    // ----------------- CRUD INGREDIENTE -----------------------------------------------
    fun insertarIngrediente(nombre: String, cantidad: String, unidad: String, idReceta: Int): Long {
        val valores = android.content.ContentValues().apply {
            put("nombre", nombre)
            put("cantidad", cantidad)
            put("unidadMedida", unidad)
            put("idReceta", idReceta)
        }
        return baseDeDatos?.insert("ingrediente", null, valores) ?: -1
    }

    fun obtenerIngredientesPorReceta(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM ingrediente WHERE idReceta = ?", arrayOf(idReceta.toString()))
    }

    fun actualizarIngrediente(idIngrediente: Int, cantidad: String, unidad: String): Int {
        val valores = android.content.ContentValues().apply {
            put("cantidad", cantidad)
            put("unidadMedida", unidad)
        }
        return baseDeDatos?.update("ingrediente", valores, "idIngrediente = ?", arrayOf(idIngrediente.toString())) ?: 0
    }

    fun eliminarIngrediente(idIngrediente: Int): Int {
        return baseDeDatos?.delete("ingrediente", "idIngrediente = ?", arrayOf(idIngrediente.toString())) ?: 0
    }



    // ----------------- CRUD FAVORITOS -----------------------------------------------
    fun insertarFavorito(idUsuario: Int, idReceta: Int, fecha: String): Long {
        val valores = android.content.ContentValues().apply {
            put("idUsuario", idUsuario)
            put("idReceta", idReceta)
            put("fechaGuardado", fecha)
        }
        return baseDeDatos?.insert("favoritos", null, valores) ?: -1
    }

    fun obtenerFavoritosPorUsuario(idUsuario: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM favoritos WHERE idUsuario = ?", arrayOf(idUsuario.toString()))
    }

    fun eliminarFavorito(idFavorito: Int): Int {
        return baseDeDatos?.delete("favoritos", "idFavorito = ?", arrayOf(idFavorito.toString())) ?: 0
    }

    // Obtener recetas favoritas de un usuario con información completa
    fun obtenerRecetasFavoritas(idUsuario: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT r.*, u.nombre as nombreUsuario, f.idFavorito, f.fechaGuardado " +
                    "FROM favoritos f " +
                    "INNER JOIN receta r ON f.idReceta = r.idReceta " +
                    "INNER JOIN usuario u ON r.idUsuario = u.idUsuario " +
                    "WHERE f.idUsuario = ? " +
                    "ORDER BY f.fechaGuardado DESC",
            arrayOf(idUsuario.toString())
        )
    }



// ----------------- CRUD VIDEO -----------------------------------------------

    // 🆕 Insertar video (ahora con soporte para idReceta NULL)
    fun insertarVideo(url: String, idReceta: Int?, fecha: String): Long {
        val valores = android.content.ContentValues().apply {
            put("url", url)
            if (idReceta != null) {
                put("idReceta", idReceta)
            } else {
                putNull("idReceta")
            }
            put("fechaSubida", fecha)
        }
        return baseDeDatos?.insert("video", null, valores) ?: -1
    }

    // ✅ Obtener videos de una receta (EXISTENTE - ya lo tienes)
    fun obtenerVideosPorReceta(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM video WHERE idReceta = ?", arrayOf(idReceta.toString()))
    }

    // 🆕 Obtener TODOS los videos sin receta asignada (para Galería)
    fun obtenerVideosSinReceta(): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM video WHERE idReceta IS NULL ORDER BY fechaSubida DESC",
            null
        )
    }

    // 🆕 Obtener TODOS los videos (tengan o no receta)
    fun obtenerTodosLosVideos(): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM video ORDER BY fechaSubida DESC",
            null
        )
    }

    // 🆕 Asignar un video a una receta
    fun asignarVideoAReceta(idVideo: Int, idReceta: Int): Int {
        val valores = android.content.ContentValues().apply {
            put("idReceta", idReceta)
        }
        return baseDeDatos?.update("video", valores, "idVideo = ?", arrayOf(idVideo.toString())) ?: 0
    }

    // 🆕 Liberar video de receta (poner idReceta en NULL)
    fun liberarVideoDeReceta(idVideo: Int): Int {
        val valores = android.content.ContentValues().apply {
            putNull("idReceta")
        }
        return baseDeDatos?.update("video", valores, "idVideo = ?", arrayOf(idVideo.toString())) ?: 0
    }

    // 🆕 Verificar si un video está siendo usado
    fun videoEstaEnUso(idVideo: Int): Boolean {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT idReceta FROM video WHERE idVideo = ?",
            arrayOf(idVideo.toString())
        )
        var enUso = false
        cursor?.let {
            if (it.moveToFirst()) {
                enUso = !it.isNull(it.getColumnIndexOrThrow("idReceta"))
            }
            it.close()
        }
        return enUso
    }

    // 🆕 Obtener la receta a la que pertenece un video
    fun obtenerRecetaDeVideo(idVideo: Int): Int? {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT idReceta FROM video WHERE idVideo = ?",
            arrayOf(idVideo.toString())
        )
        var idReceta: Int? = null
        cursor?.let {
            if (it.moveToFirst() && !it.isNull(0)) {
                idReceta = it.getInt(0)
            }
            it.close()
        }
        return idReceta
    }

    // ✅ Eliminar video (EXISTENTE - ya lo tienes)
    fun eliminarVideo(idVideo: Int): Int {
        return baseDeDatos?.delete("video", "idVideo = ?", arrayOf(idVideo.toString())) ?: 0
    }

    // 🆕 Eliminar físicamente el archivo de video y su registro
    fun eliminarVideoCompleto(idVideo: Int, context: android.content.Context): Boolean {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT url FROM video WHERE idVideo = ?",
            arrayOf(idVideo.toString())
        )

        var urlVideo: String? = null
        cursor?.let {
            if (it.moveToFirst()) {
                urlVideo = it.getString(0)
            }
            it.close()
        }

        urlVideo?.let {
            val archivo = java.io.File(it)
            if (archivo.exists()) {
                archivo.delete()
            }
        }

        return eliminarVideo(idVideo) > 0
    }



// ----------------- CRUD FOTO -----------------------------------------------

    // 🆕 Insertar foto (ahora con esPortada)
    fun insertarFoto(url: String, idReceta: Int?, esPortada: Boolean, fecha: String): Long {
        val valores = android.content.ContentValues().apply {
            put("url", url)
            if (idReceta != null) {
                put("idReceta", idReceta)
            } else {
                putNull("idReceta") // Importante: guardar como NULL si no tiene receta
            }
            put("esPortada", if (esPortada) 1 else 0)
            put("fechaSubida", fecha)
        }
        return baseDeDatos?.insert("foto", null, valores) ?: -1
    }

    // ✅ Obtener fotos de una receta (EXISTENTE - ya lo tienes)
    fun obtenerFotosPorReceta(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM foto WHERE idReceta = ?", arrayOf(idReceta.toString()))
    }

    // 🆕 Obtener SOLO la foto portada de una receta
    fun obtenerFotoPortada(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM foto WHERE idReceta = ? AND esPortada = 1 LIMIT 1",
            arrayOf(idReceta.toString())
        )
    }

    // 🆕 Obtener fotos de referencia (no portada) de una receta
    fun obtenerFotosReferencia(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM foto WHERE idReceta = ? AND esPortada = 0",
            arrayOf(idReceta.toString())
        )
    }

    // 🆕 Obtener TODAS las fotos sin receta asignada (para mostrar en Galería)
    fun obtenerFotosSinReceta(): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM foto WHERE idReceta IS NULL ORDER BY fechaSubida DESC",
            null
        )
    }

    // 🆕 Obtener TODAS las fotos de la galería (tengan o no receta)
    fun obtenerTodasLasFotos(): android.database.Cursor? {
        return baseDeDatos?.rawQuery(
            "SELECT * FROM foto ORDER BY fechaSubida DESC",
            null
        )
    }

    // 🆕 Asignar una foto a una receta (cambiar idReceta de NULL a un valor)
    fun asignarFotoAReceta(idFoto: Int, idReceta: Int, esPortada: Boolean = false): Int {
        val valores = android.content.ContentValues().apply {
            put("idReceta", idReceta)
            put("esPortada", if (esPortada) 1 else 0)
        }
        return baseDeDatos?.update("foto", valores, "idFoto = ?", arrayOf(idFoto.toString())) ?: 0
    }

    // 🆕 Liberar foto de receta (poner idReceta en NULL y esPortada en 0)
    fun liberarFotoDeReceta(idFoto: Int): Int {
        val valores = android.content.ContentValues().apply {
            putNull("idReceta")
            put("esPortada", 0)
        }
        return baseDeDatos?.update("foto", valores, "idFoto = ?", arrayOf(idFoto.toString())) ?: 0
    }

    // 🆕 Verificar si una foto está siendo usada en alguna receta
    fun fotoEstaEnUso(idFoto: Int): Boolean {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT idReceta FROM foto WHERE idFoto = ?",
            arrayOf(idFoto.toString())
        )
        var enUso = false
        cursor?.let {
            if (it.moveToFirst()) {
                enUso = !it.isNull(it.getColumnIndexOrThrow("idReceta"))
            }
            it.close()
        }
        return enUso
    }

    // 🆕 Obtener la receta a la que pertenece una foto (para validaciones)
    fun obtenerRecetaDeFoto(idFoto: Int): Int? {
        val cursor = baseDeDatos?.rawQuery(
            "SELECT idReceta FROM foto WHERE idFoto = ?",
            arrayOf(idFoto.toString())
        )
        var idReceta: Int? = null
        cursor?.let {
            if (it.moveToFirst() && !it.isNull(0)) {
                idReceta = it.getInt(0)
            }
            it.close()
        }
        return idReceta
    }

    // ✅ Eliminar foto (EXISTENTE - ya lo tienes)
    fun eliminarFoto(idFoto: Int): Int {
        return baseDeDatos?.delete("foto", "idFoto = ?", arrayOf(idFoto.toString())) ?: 0
    }

    // 🆕 Eliminar físicamente el archivo de foto y su registro en BD
    fun eliminarFotoCompleta(idFoto: Int, context: android.content.Context): Boolean {
        // Obtener la URL antes de eliminar
        val cursor = baseDeDatos?.rawQuery(
            "SELECT url FROM foto WHERE idFoto = ?",
            arrayOf(idFoto.toString())
        )

        var urlFoto: String? = null
        cursor?.let {
            if (it.moveToFirst()) {
                urlFoto = it.getString(0)
            }
            it.close()
        }

        // Eliminar archivo físico
        urlFoto?.let {
            val archivo = java.io.File(it)
            if (archivo.exists()) {
                archivo.delete()
            }
        }

        // Eliminar registro de BD
        return eliminarFoto(idFoto) > 0
    }


    // ----------------- CRUD AUDIO -----------------------------------------------
    fun insertarAudio(url: String, idReceta: Int, fecha: String): Long {
        val valores = android.content.ContentValues().apply {
            put("url", url)
            put("idReceta", idReceta)
            put("fechaSubida", fecha)
        }
        return baseDeDatos?.insert("audio", null, valores) ?: -1
    }

    fun obtenerAudiosPorReceta(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM audio WHERE idReceta = ?", arrayOf(idReceta.toString()))
    }

    fun eliminarAudio(idAudio: Int): Int {
        return baseDeDatos?.delete("audio", "idAudio = ?", arrayOf(idAudio.toString())) ?: 0
    }



    // ----------------- CRUD COMENTARIO -----------------------------------------------
    fun insertarComentario(idUsuario: Int, idReceta: Int, texto: String, fecha: String): Long {
        val valores = android.content.ContentValues().apply {
            put("idUsuario", idUsuario)
            put("idReceta", idReceta)
            put("textoComentario", texto)
            put("fechaComentario", fecha)
        }
        return baseDeDatos?.insert("comentario", null, valores) ?: -1
    }

    fun obtenerComentariosPorReceta(idReceta: Int): android.database.Cursor? {
        return baseDeDatos?.rawQuery("SELECT * FROM comentario WHERE idReceta = ?", arrayOf(idReceta.toString()))
    }

    fun eliminarComentario(idComentario: Int): Int {
        return baseDeDatos?.delete("comentario", "idComentario = ?", arrayOf(idComentario.toString())) ?: 0
    }
}