package com.example.myapplication

import android.content.ContentValues
import com.google.firebase.FirebaseApp
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var saludo: TextView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()

        // 🚨 Siempre cerrar sesión al iniciar la app

        // Verificar si hay usuario logueado
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Recuperar username de SharedPreferences
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", null)

        if (username == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)
        dbHelper = DatabaseHelper(this)

        val inputPeso = findViewById<EditText>(R.id.editTextPeso)
        val inputEstatura = findViewById<EditText>(R.id.editTextEstatura)
        val boton = findViewById<Button>(R.id.btnCalc)
        val resultado = findViewById<TextView>(R.id.textView)
        saludo = findViewById(R.id.textSaludo)
        val btnHistorial = findViewById<Button>(R.id.btnHistorial)
        val btnActualizar = findViewById<Button>(R.id.btnActualizar)
        val btnLogout = findViewById< ImageButton>(R.id.btnSesion)

        saludo.text = getString(R.string.welcome, username)

        boton.setOnClickListener {
            val peso = inputPeso.text.toString().toDoubleOrNull()
            val estatura = inputEstatura.text.toString().toDoubleOrNull()

            if (peso != null && estatura != null && estatura > 0) {
                val imc = peso / (estatura * estatura)
                val estadoKey = obtenerCodigoEstado(imc) // clave interna
                val estadoTraducido = traducirEstado(estadoKey) // texto según idioma

                val prefsUpdated = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                val currentUsername = prefsUpdated.getString("username", "Usuario")

                inputPeso.setText("")
                inputEstatura.setText("")
                resultado.text = getString(R.string.main_estado, imc, estadoTraducido)

                guardarHistorial(currentUsername ?: "Usuario", peso, estatura, imc, estadoKey)
            } else {
                resultado.text = getString(R.string.main_resp)
                inputPeso.setText("")
                inputEstatura.setText("")
            }
        }

        btnHistorial.setOnClickListener {
            val intent = Intent(this, HistorialActivity::class.java)
            val resultado = findViewById<TextView>(R.id.textView)
            resultado.setText("")
            startActivity(intent)
        }

        btnActualizar.setOnClickListener {
            val intent = Intent(this, EditActivity::class.java)
            val resultado = findViewById<TextView>(R.id.textView)
            resultado.setText("")
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            val editor = prefs.edit()
            editor.remove("username")
            editor.apply()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "Usuario")
        saludo.text = getString(R.string.welcome, username)
    }

    // Devuelve clave interna (no texto traducido)
    private fun obtenerCodigoEstado(imc: Double): String {
        return when {
            imc < 18.5 -> "estado_bajo_peso"
            imc in 18.5..24.9 -> "estado_peso_normal"
            imc in 25.0..29.9 -> "estado_sobrepeso"
            imc in 30.0..34.9 -> "estado_obesidad_1"
            imc in 35.0..39.9 -> "estado_obesidad_2"
            else -> "estado_obesidad_3"
        }
    }

    // Traduce clave interna a string.xml
    private fun traducirEstado(key: String): String {
        return when (key) {
            "estado_bajo_peso" -> getString(R.string.estado_bajo_peso)
            "estado_peso_normal" -> getString(R.string.estado_peso_normal)
            "estado_sobrepeso" -> getString(R.string.estado_sobrepeso)
            "estado_obesidad_1" -> getString(R.string.estado_obesidad_1)
            "estado_obesidad_2" -> getString(R.string.estado_obesidad_2)
            "estado_obesidad_3" -> getString(R.string.estado_obesidad_3)
            else -> key
        }
    }

    private fun guardarHistorial(username: String, peso: Double, altura: Double, imc: Double, estadoKey: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues()

        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val hora = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        val uid = auth.currentUser?.uid ?: return  // 👈 UID único del usuario logueado

        values.put("uid", uid)
        values.put("username", username)
        values.put("fecha", fecha)
        values.put("hora", hora)
        values.put("peso", peso)
        values.put("altura", altura)
        values.put("imc", imc)
        values.put("estado", estadoKey)

        db.insert("historial", null, values)
    }
}
