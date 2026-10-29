package com.nour.polyhomeproject.ui.auth

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.AuthRequest
import com.nour.polyhomeproject.R

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val idInput = findViewById<EditText>(R.id.id_register)
        val passwordInput = findViewById<EditText>(R.id.mdp_register)
        val submitButton = findViewById<Button>(R.id.btnSignup)
        findViewById<android.widget.Button>(R.id.back_button).setOnClickListener {
            finish()
        }

        submitButton.setOnClickListener {
            val identifiant = idInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()

            if (identifiant.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Veuillez renseigner l’identifiant et le mot de passe.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            submitButton.isEnabled = false
            Api().post(
                path = "https://polyhome.lesmoulinsdudev.com/api/users/register",
                data = AuthRequest(identifiant, password),
                onSuccess = { responseCode ->
                    runOnUiThread {
                        submitButton.isEnabled = true
                        when (responseCode) {
                            200 -> {
                                Toast.makeText(this, "Compte créé avec succès. Connectez-vous.", Toast.LENGTH_LONG).show()
                                finish()
                            }
                            400 -> Toast.makeText(this, "Les données fournies sont incorrectes.", Toast.LENGTH_LONG).show()
                            409 -> Toast.makeText(this, "Cet identifiant est déjà utilisé.", Toast.LENGTH_LONG).show()
                            else -> Toast.makeText(this, "Le serveur n’a pas pu traiter la demande.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onError = {
                    runOnUiThread {
                        submitButton.isEnabled = true
                        Toast.makeText(this, "Impossible de contacter le serveur. Vérifiez votre connexion.", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }
    }
}
