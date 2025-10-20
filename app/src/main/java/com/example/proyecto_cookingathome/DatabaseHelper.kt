package com.example.proyecto_cookingathome

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "Cooking-At-Home_BD.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla Roles
        db.execSQL(
            """
            CREATE TABLE Roles (
                Id_Rol INTEGER PRIMARY KEY AUTOINCREMENT,
                Rol TEXT NOT NULL
            )
            """
        )

        // Insertar roles iniciales
        db.execSQL("INSERT INTO Roles (Rol) VALUES ('Administrador')")
        db.execSQL("INSERT INTO Roles (Rol) VALUES ('Cocinero')")
        db.execSQL("INSERT INTO Roles (Rol) VALUES ('Cliente')")

        // Tabla Usuarios
        db.execSQL(
            """
            CREATE TABLE Usuarios (
                Id_Usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                Nombre TEXT NOT NULL,
                Contraseña TEXT NOT NULL,
                Correo TEXT NOT NULL,
                Id_Rol INTEGER NOT NULL,
                Fecha_Creacion TEXT NOT NULL,
                Id_Configuracion INTEGER,
                FOREIGN KEY (Id_Rol) REFERENCES Roles(Id_Rol)
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Usuario")
        db.execSQL("DROP TABLE IF EXISTS Roles")
        onCreate(db)
    }

    fun obtenerRoles(): List<Pair<Int, String>> {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT Id_Rol, Rol FROM Roles", null)
        val roles = mutableListOf<Pair<Int, String>>()
        while (cursor.moveToNext()) {
            roles.add(cursor.getInt(0) to cursor.getString(1))
        }
        cursor.close()
        db.close()
        return roles
    }

    fun insertarUsuario(nombre: String, contrasena: String, correo: String, idRol: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("Nombre", nombre)
            put("Contraseña", contrasena)
            put("Correo", correo)
            put("Id_Rol", idRol)
            val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            put("Fecha_Creacion", fechaActual)
        }
        val resultado = db.insert("Usuario", null, values)
        db.close()
        return resultado != -1L
    }
}
