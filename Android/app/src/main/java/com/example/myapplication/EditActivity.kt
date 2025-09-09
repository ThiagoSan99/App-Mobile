package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase


class EditActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        val inputNombre = findViewById<EditText>(R.id.editTextNuevoNombre) // tu EditText en activity_edit.xml
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)        // tu botón en activity_edit.xml

        // Cargar nombre actual desde SharedPreferences
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", null)

        // Guardar cambios
        btnGuardar.setOnClickListener {
            val nuevoNombre = inputNombre.text.toString().trim()
            inputNombre.setText("")
            if (nuevoNombre.isNotEmpty()) {
                val editor = prefs.edit()
                editor.putString("username", nuevoNombre)
                editor.apply()
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    FirebaseDatabase.getInstance().reference
                        .child("users").child(uid).child("username")
                        .setValue(nuevoNombre)
                }
                finish()
            }else{
                val inputErr = findViewById<TextView>(R.id.errorText)
                inputErr.text = getString(R.string.edit_resp)
            }

            // Cerrar EditActivity y volver a MainActivity

        }
    }
}
