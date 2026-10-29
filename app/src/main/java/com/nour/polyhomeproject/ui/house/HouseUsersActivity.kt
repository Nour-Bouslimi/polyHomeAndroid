package com.nour.polyhomeproject.ui.house

import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.AddHouseUserRequest
import com.nour.polyhomeproject.data.model.HouseUser
import com.nour.polyhomeproject.data.storage.TokenStorage

class HouseUsersActivity : AppCompatActivity() {
    private lateinit var usersAdapter: HouseUserAdapter
    private lateinit var statusText: TextView
    private var houseId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_house_users)

        houseId = intent.getIntExtra(EXTRA_HOUSE_ID, -1)
        if (houseId < 0) {
            finish()
            return
        }

        findViewById<Button>(R.id.back_button).setOnClickListener {
            finish()
        }
        statusText = findViewById(R.id.house_users_status)
        usersAdapter = HouseUserAdapter(this).apply {
            onRemoveUser = ::confirmRemoveUser
        }
        findViewById<ListView>(R.id.house_users_list).adapter = usersAdapter
        findViewById<Button>(R.id.add_house_user_button).setOnClickListener {
            showAddUserDialog()
        }
        loadUsers()
    }

    private fun showAddUserDialog() {
        val loginInput = EditText(this).apply {
            hint = "Identifiant de l’utilisateur"
            inputType = InputType.TYPE_CLASS_TEXT
        }

        AlertDialog.Builder(this)
            .setTitle("Donner accès à la maison")
            .setView(loginInput)
            .setPositiveButton("Ajouter") { _, _ ->
                val userLogin = loginInput.text.toString().trim()
                if (userLogin.isBlank()) {
                    Toast.makeText(
                        this,
                        "Veuillez saisir un identifiant.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    addUser(userLogin)
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun addUser(userLogin: String) {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        val addButton = findViewById<Button>(R.id.add_house_user_button)
        addButton.isEnabled = false
        Api().post(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            data = AddHouseUserRequest(userLogin),
            securityToken = token,
            onSuccess = { responseCode ->
                runOnUiThread {
                    addButton.isEnabled = true
                    when (responseCode) {
                        200 -> {
                            Toast.makeText(this, "Accès accordé.", Toast.LENGTH_SHORT).show()
                            loadUsers()
                        }
                        400 -> Toast.makeText(
                            this,
                            "Les données fournies sont incorrectes.",
                            Toast.LENGTH_LONG
                        ).show()
                        403 -> Toast.makeText(
                            this,
                            "Seul le propriétaire peut donner accès à cette maison.",
                            Toast.LENGTH_LONG
                        ).show()
                        409 -> Toast.makeText(
                            this,
                            "Cet utilisateur a déjà accès à la maison.",
                            Toast.LENGTH_LONG
                        ).show()
                        else -> Toast.makeText(
                            this,
                            "Impossible d’ajouter cet utilisateur.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onError = {
                runOnUiThread {
                    addButton.isEnabled = true
                    Toast.makeText(
                        this,
                        "Connexion impossible. Vérifiez votre réseau puis réessayez.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun confirmRemoveUser(user: HouseUser) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer l’accès")
            .setMessage("Retirer l’accès de ${user.userLogin} à cette maison ?")
            .setPositiveButton("Supprimer") { _, _ ->
                removeUser(user)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun removeUser(user: HouseUser) {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        Api().delete(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            data = AddHouseUserRequest(user.userLogin),
            onSuccess = { responseCode ->
                runOnUiThread {
                    when (responseCode) {
                        200 -> {
                            Toast.makeText(this, "Accès supprimé.", Toast.LENGTH_SHORT).show()
                            loadUsers()
                        }
                        400 -> Toast.makeText(
                            this,
                            "Les données fournies sont incorrectes.",
                            Toast.LENGTH_LONG
                        ).show()
                        403 -> Toast.makeText(
                            this,
                            "Seul le propriétaire peut supprimer un accès.",
                            Toast.LENGTH_LONG
                        ).show()
                        else -> Toast.makeText(
                            this,
                            "Impossible de supprimer cet accès.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            securityToken = token,
            onError = {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Connexion impossible. Vérifiez votre réseau puis réessayez.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun loadUsers() {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        Api().get<Array<HouseUser>>(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            securityToken = token,
            onSuccess = { responseCode, users ->
                runOnUiThread {
                    when {
                        responseCode == 200 && users != null -> {
                            usersAdapter.setUsers(users.toList())
                            statusText.text = if (users.isEmpty()) {
                                "Aucun utilisateur associé à cette maison."
                            } else {
                                ""
                            }
                        }
                        responseCode == 400 -> statusText.text =
                            "Les données fournies sont incorrectes."
                        responseCode == 403 -> statusText.text =
                            "Accès interdit pour cette maison."
                        else -> statusText.text = "Impossible de charger les utilisateurs."
                    }
                }
            },
            onError = {
                runOnUiThread {
                    statusText.text =
                        "Connexion impossible. Vérifiez votre réseau puis réessayez."
                }
            }
        )
    }

    companion object {
        const val EXTRA_HOUSE_ID = "house_id"
    }
}