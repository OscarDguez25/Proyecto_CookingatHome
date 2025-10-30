package com.example.proyecto_cookingathome.DB

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Conexion(context: Context) : SQLiteOpenHelper(
    context,
    DBManager.DB_NAME,
    null,
    DBManager.DB_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        // Crear tablas
        db.execSQL(DBManager.TABLA_ROL_CREATE)
        db.execSQL(DBManager.TABLA_CONFIGURACION_CREATE)
        db.execSQL(DBManager.TABLA_USUARIO_CREATE)
        db.execSQL(DBManager.TABLA_RECETA_CREATE)
        db.execSQL(DBManager.TABLA_INGREDIENTE_CREATE)
        db.execSQL(DBManager.TABLA_FAVORITO_CREATE)
        db.execSQL(DBManager.TABLA_VIDEO_CREATE)
        db.execSQL(DBManager.TABLA_FOTO_CREATE)
        db.execSQL(DBManager.TABLA_AUDIO_CREATE)
        db.execSQL(DBManager.TABLA_COMENTARIO_CREATE)

        // Insertar roles por defecto
        db.execSQL("INSERT INTO roles (rol) VALUES ('Administrador')")
        db.execSQL("INSERT INTO roles (rol) VALUES ('Usuario')")
        db.execSQL("INSERT INTO roles (rol) VALUES ('Invitado')")


        // Insertar configuración predeterminada
        db.execSQL("INSERT INTO configuracion (idioma, tema, notificaciones) VALUES ('Español', 'Clásico', 1)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Eliminar tablas si existen
        db.execSQL("DROP TABLE IF EXISTS usuario")
        db.execSQL("DROP TABLE IF EXISTS roles")
        db.execSQL("DROP TABLE IF EXISTS favoritos")
        db.execSQL("DROP TABLE IF EXISTS receta")
        db.execSQL("DROP TABLE IF EXISTS ingrediente")
        db.execSQL("DROP TABLE IF EXISTS video")
        db.execSQL("DROP TABLE IF EXISTS foto")
        db.execSQL("DROP TABLE IF EXISTS audio")
        db.execSQL("DROP TABLE IF EXISTS comentario")
        db.execSQL("DROP TABLE IF EXISTS configuracion")
        onCreate(db)
    }
}