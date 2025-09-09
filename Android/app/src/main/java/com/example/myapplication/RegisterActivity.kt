package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register)
        auth = FirebaseAuth.getInstance()

        val editUser = findViewById<EditText>(R.id.edit1)
        val inputEmail = findViewById<EditText>(R.id.editEmail)
        val inputPassword = findViewById<EditText>(R.id.editContraseña)
        val btnRegister = findViewById<Button>(R.id.btnRegistrar)
        val btnGoLogin = findViewById<Button>(R.id.btnIniciar)
        val resTpext = findViewById<TextView>(R.id.textResp)

        btnGoLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }


        btnRegister.setOnClickListener {
            val username = editUser.text.toString().trim()
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString().trim()

            if (username.isNotEmpty() || email.isNotEmpty() || password.isNotEmpty()) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                            val userMap = mapOf("username" to username, "email" to email)
                            db.child("users").child(uid).setValue(userMap)

                            // Guarda en SharedPreferences
                            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            prefs.edit().putString("username", username).apply()

                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                resTpext.text = getString(R.string.register_resp)
            }
        }
    }
}
