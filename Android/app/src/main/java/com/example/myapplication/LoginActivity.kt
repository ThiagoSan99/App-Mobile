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

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Si ya hay sesión Firebase + username en SharedPrefs, salta al Main
        val cachedName = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            .getString("username", null)
        if (auth.currentUser != null && cachedName != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val emailInput = findViewById<EditText>(R.id.editCorreo)
        val passwordInput = findViewById<EditText>(R.id.editPass)
        val btnLogin = findViewById<Button>(R.id.btnRegistrar)
        val btnGoRegister = findViewById<Button>(R.id.btnReg)
        val resTpext = findViewById<TextView>(R.id.textResp)

        btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        btnLogin.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isNotEmpty() || password.isNotEmpty()) {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                            db.child("users").child(uid).get().addOnSuccessListener { snap ->
                                val username = snap.child("username").value as? String ?: "Usuario"
                                val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                                prefs.edit().putString("username", username).apply()

                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            }.addOnFailureListener {
                                Toast.makeText(this, getString(R.string.login_err), Toast.LENGTH_LONG).show()
                            }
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
