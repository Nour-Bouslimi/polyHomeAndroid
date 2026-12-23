package com.nour.polyhomeproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.AuthRequest
import com.nour.polyhomeproject.data.model.AuthResponse
import com.nour.polyhomeproject.data.storage.TokenStorage
import com.nour.polyhomeproject.ui.auth.RegisterActivity
import com.nour.polyhomeproject.ui.house.HousesActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<android.widget.Button>(R.id.register_button).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        val loginInput = findViewById<android.widget.EditText>(R.id.id_login)
        val passwordInput = findViewById<android.widget.EditText>(R.id.mdp_login)
        val loginButton = findViewById<android.widget.Button>(R.id.btnLogin)

        loginButton.setOnClickListener {
            val login = loginInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()

            if (login.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Veuillez renseigner l’identifiant et le mot de passe.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginButton.isEnabled = false
            Api().post<AuthRequest, AuthResponse>(
                path = "https://polyhome.lesmoulinsdudev.com/api/users/auth",
                data = AuthRequest(login, password),
                onSuccess = { responseCode, response ->
                    runOnUiThread {
                        loginButton.isEnabled = true
                        val token = response?.token
                        when {
                            responseCode == 200 && !token.isNullOrBlank() -> {
                                TokenStorage(applicationContext).save(token)
                                startActivity(Intent(this, HousesActivity::class.java))
                                finish()
                            }
                            responseCode == 400 -> Toast.makeText(this, "Les données fournies sont incorrectes.", Toast.LENGTH_LONG).show()
                            responseCode == 404 -> Toast.makeText(this, "Aucun compte ne correspond à ces identifiants.", Toast.LENGTH_LONG).show()
                            else -> Toast.makeText(this, "Erreur serveur (code $responseCode)", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onError = {
                    runOnUiThread {
                        loginButton.isEnabled = true
                        Toast.makeText(this, "Impossible de contacter le serveur. Vérifiez votre connexion.", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }
    }
}