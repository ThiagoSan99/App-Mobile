package com.example.myapplication

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.widget.TextView
import android.os.Bundle
import android.provider.Settings.Global.getString
import android.widget.ImageButton
import android.widget.SimpleAdapter
import androidx.appcompat.app.AppCompatActivity


class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "imcDB", null, 1) {


    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE historial (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                uid TEXT,
                username TEXT,
                fecha TEXT,
                hora TEXT,
                peso REAL,
                altura REAL,
                imc REAL,
                estado TEXT
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS historial")
        onCreate(db)
    }

    fun obtenerHistorial(context: Context, uid: String): ArrayList<HashMap<String, String>> {
        val lista = ArrayList<HashMap<String, String>>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM historial WHERE uid = ? ORDER BY id DESC",
            arrayOf(uid) // 👈 filtra solo el usuario activo
        )

        if (cursor.moveToFirst()) {
            do {
                val map = HashMap<String, String>()
                map["username"] = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                val fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"))
                val hora = cursor.getString(cursor.getColumnIndexOrThrow("hora"))
                val peso = cursor.getDouble(cursor.getColumnIndexOrThrow("peso"))
                val altura = cursor.getDouble(cursor.getColumnIndexOrThrow("altura"))
                val imc = cursor.getDouble(cursor.getColumnIndexOrThrow("imc"))
                val estado = cursor.getString(cursor.getColumnIndexOrThrow("estado"))

                val estadoTra = when (estado) {
                    "estado_bajo_peso"   -> context.getString(R.string.estado_bajo_peso)
                    "estado_peso_normal" -> context.getString(R.string.estado_peso_normal)
                    "estado_sobrepeso"   -> context.getString(R.string.estado_sobrepeso)
                    "estado_obesidad_1"  -> context.getString(R.string.estado_obesidad_1)
                    "estado_obesidad_2"  -> context.getString(R.string.estado_obesidad_2)
                    "estado_obesidad_3"  -> context.getString(R.string.estado_obesidad_3)
                    else -> estado
                }

                map["detalle"] =
                    "${context.getString(R.string.history_date)} $fecha $hora\n" +
                            "${context.getString(R.string.history_weight)}: $peso | " +
                            "${context.getString(R.string.history_height)}: $altura " +
                            "${context.getString(R.string.history_bmi)}: %.2f (%s)".format(imc, estadoTra)

                lista.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }
}
