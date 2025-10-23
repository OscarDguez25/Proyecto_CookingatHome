package com.example.proyecto_cookingathome.DB

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase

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
            "SELECT * FROM usuario WHERE nombre = ? AND contraseña = ?",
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

}
