package com.example.myapplication

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ListView
import android.widget.SimpleAdapter
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class HistorialActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        val db = DatabaseHelper(this)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val lista = db.obtenerHistorial(this, uid)

        // traducir estado antes de mostrar
        for (item in lista) {
            val estadoKey = item["estado"] as? String
            val estadoTraducido = when (estadoKey) {
                "estado_bajo_peso" -> getString(R.string.estado_bajo_peso)
                "estado_peso_normal" -> getString(R.string.estado_peso_normal)
                "estado_sobrepeso" -> getString(R.string.estado_sobrepeso)
                "estado_obesidad_1" -> getString(R.string.estado_obesidad_1)
                "estado_obesidad_2" -> getString(R.string.estado_obesidad_2)
                "estado_obesidad_3" -> getString(R.string.estado_obesidad_3)
                else -> estadoKey ?: ""
            }
            item["estado"] = estadoTraducido
        }

        val listView = findViewById<ListView>(R.id.listViewHistorial)
        val adapter = SimpleAdapter(
            this,
            lista,
            android.R.layout.simple_list_item_2,
            arrayOf("username", "detalle"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        listView.adapter = adapter

        val btnReturn = findViewById<ImageButton>(R.id.btnReturn)
        btnReturn.setOnClickListener { finish() }
    }
}
