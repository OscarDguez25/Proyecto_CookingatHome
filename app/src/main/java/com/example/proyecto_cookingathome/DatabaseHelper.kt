package com.example.proyecto_cookingathome

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "Proyecto_CookingAtHome.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("PRAGMA foreign_keys = ON")

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Roles (
            Id_Rol INTEGER PRIMARY KEY AUTOINCREMENT,
            Rol TEXT NOT NULL
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Configuracion (
            Id_Conf INTEGER PRIMARY KEY AUTOINCREMENT,
            Idioma TEXT NOT NULL,
            Tema TEXT NOT NULL,
            Notificaciones TEXT NOT NULL
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Usuario (
            Id_Usuario INTEGER PRIMARY KEY AUTOINCREMENT,
            Nombre TEXT NOT NULL,
            Contraseña TEXT NOT NULL,
            Correo TEXT NOT NULL,
            Descripcion TEXT NOT NULL,
            Genero TEXT NOT NULL,
            Id_Rol INTEGER NOT NULL,
            Fecha_Creacion TEXT NOT NULL,
            Fecha_Modificacion TEXT NOT NULL,
            Id_Configuracion INTEGER,
            FOREIGN KEY(Id_Rol) REFERENCES Roles(Id_Rol),
            FOREIGN KEY(Id_Configuracion) REFERENCES Configuracion(Id_Conf)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Receta (
            Id_Receta INTEGER PRIMARY KEY AUTOINCREMENT,
            Nombre TEXT NOT NULL,
            Descripcion TEXT NOT NULL,
            Fecha_Creacion TEXT NOT NULL,
            Fecha_Modificacion TEXT NOT NULL,
            Id_Usuario INTEGER NOT NULL,
            Tiempo_Preparacion NUMERIC NOT NULL,
            Tipo_Platillo TEXT NOT NULL,
            FOREIGN KEY(Id_Usuario) REFERENCES Usuario(Id_Usuario)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Ingrediente (
            Id_Ingrediente INTEGER PRIMARY KEY AUTOINCREMENT,
            Nombre TEXT NOT NULL,
            Cantidad NUMERIC NOT NULL,
            Unidad_Medida TEXT NOT NULL,
            Id_Receta INTEGER NOT NULL,
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Foto (
            Id_Foto INTEGER PRIMARY KEY AUTOINCREMENT,
            URL TEXT NOT NULL,
            Id_Receta INTEGER NOT NULL,
            Fecha_Subida TEXT NOT NULL,
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Video (
            Id_Video INTEGER PRIMARY KEY AUTOINCREMENT,
            URL TEXT NOT NULL,
            Id_Receta INTEGER NOT NULL,
            Fecha_Subida TEXT NOT NULL,
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Audio (
            Id_Audio INTEGER PRIMARY KEY AUTOINCREMENT,
            URL TEXT NOT NULL,
            Id_Receta INTEGER NOT NULL,
            Fecha_Subida TEXT NOT NULL,
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Comentario (
            Id_Comentario INTEGER PRIMARY KEY AUTOINCREMENT,
            Id_Usuario INTEGER NOT NULL,
            Id_Receta INTEGER NOT NULL,
            Texto_Comentario TEXT NOT NULL,
            Fecha_Comentario TEXT NOT NULL,
            FOREIGN KEY(Id_Usuario) REFERENCES Usuario(Id_Usuario),
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS Favoritos (
            Id_Favorito INTEGER PRIMARY KEY AUTOINCREMENT,
            Id_Usuario INTEGER NOT NULL,
            Id_Receta INTEGER NOT NULL,
            Fecha_Guardado TEXT NOT NULL,
            FOREIGN KEY(Id_Usuario) REFERENCES Usuario(Id_Usuario),
            FOREIGN KEY(Id_Receta) REFERENCES Receta(Id_Receta)
        );
    """)

        // Insertar roles por defecto
        db.execSQL("INSERT INTO Roles VALUES (1, 'Administrador'), (2, 'Usuario'), (3, 'Invitado');")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Usuario")
        db.execSQL("DROP TABLE IF EXISTS Roles")
        db.execSQL("DROP TABLE IF EXISTS Configuracion")
        onCreate(db)
    }

    /**
     * Insertar un nuevo usuario en la base de datos
     */
    fun insertarUsuario(nombre: String, contraseña: String, correo: String, idRol: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues()

        val fechaActual = obtenerFechaActual()

        values.put("Nombre", nombre)
        values.put("Contraseña", contraseña)
        values.put("Correo", correo)
        values.put("Descripcion", "vacio")  // Por defecto
        values.put("Genero", "vacio")       // Por defecto
        values.put("Id_Rol", idRol)
        values.put("Fecha_Creacion", fechaActual)
        values.put("Fecha_Modificacion", fechaActual)
        values.putNull("Id_Configuracion")  // Se puede dejar nulo por ahora

        val resultado = db.insert("Usuario", null, values)

        return resultado != -1L
    }

    /**
     * Obtener todos los roles para mostrarlos en el dropdown
     */
    fun obtenerRoles(): List<Pair<Int, String>> {
        val lista = mutableListOf<Pair<Int, String>>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT Id_Rol, Nombre FROM Roles", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nombre = cursor.getString(1)
                lista.add(Pair(id, nombre))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    /**
     * Función para obtener la fecha actual en formato YYYY-MM-DD HH:mm:ss
     */
    private fun obtenerFechaActual(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formato.format(Date())
    }
}