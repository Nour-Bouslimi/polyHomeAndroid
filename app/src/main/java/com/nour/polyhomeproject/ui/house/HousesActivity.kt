package com.nour.polyhomeproject.ui.house

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.nour.polyhomeproject.MainActivity
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.House
import com.nour.polyhomeproject.data.storage.TokenStorage
import com.nour.polyhomeproject.ui.device.DevicesActivity

class HousesActivity : AppCompatActivity() {
    private lateinit var housesList: ListView
    private lateinit var statusText: TextView
    private lateinit var tokenStorage: TokenStorage
    private lateinit var houseAdapter: HouseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_houses)

        tokenStorage = TokenStorage(applicationContext)
        housesList = findViewById(R.id.houses_list)
        statusText = findViewById(R.id.houses_status)
        findViewById<Button>(R.id.back_button).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        houseAdapter = HouseAdapter(this)
        housesList.adapter = houseAdapter
        housesList.onItemClickListener =
            AdapterView.OnItemClickListener { _, _, position, _ ->
                houseAdapter.getItem(position)?.let { house ->
                    startActivity(
                        Intent(this, DevicesActivity::class.java)
                            .putExtra(DevicesActivity.EXTRA_HOUSE_ID, house.houseId)
                    )
                }
            }

        findViewById<Button>(R.id.logout_button).setOnClickListener {
            tokenStorage.clear()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        loadHouses()
    }

    private fun loadHouses() {
        val token = tokenStorage.get()
        if (token.isNullOrBlank()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        statusText.text = ""
        houseAdapter.setHouses(emptyList())

        Api().get<Array<House>>(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses",
            securityToken = token,
            onSuccess = { responseCode, houses ->
                runOnUiThread {
                    when {
                        responseCode == 200 && houses != null -> showHouses(houses.toList())
                        responseCode == 401 || responseCode == 403 ->
                            statusText.text = "La session a expiré. Déconnectez-vous puis reconnectez-vous."
                        else -> statusText.text = "Impossible de charger les maisons. Réessayez plus tard."
                    }
                }
            },
            onError = {
                runOnUiThread {
                    statusText.text = "Connexion impossible. Vérifiez votre réseau puis réessayez."
                }
            }
        )
    }

    private fun showHouses(houses: List<House>) {
        houseAdapter.setHouses(houses)
        if (houses.isEmpty()) {
            statusText.text = "Aucune maison n’est associée à ce compte."
            return
        }

        statusText.text = ""
    }

}