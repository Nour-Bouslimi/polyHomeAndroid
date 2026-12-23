package com.nour.polyhomeproject.ui.device

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.Device
import com.nour.polyhomeproject.data.model.DeviceCommandRequest
import com.nour.polyhomeproject.data.model.DeviceListResponse
import com.nour.polyhomeproject.data.storage.TokenStorage

class DevicesActivity : AppCompatActivity() {
    private var houseId: Int = -1 // initialisé à -1 pour indiquer qu'il n'a pas encore été défini
    private lateinit var devicesList: ListView
    private lateinit var statusText: TextView
    private lateinit var deviceAdapter: DeviceAdapter
    private var loadedDevices: List<Device> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_devices)

        houseId = intent.getIntExtra(EXTRA_HOUSE_ID, -1)
        if (houseId < 0) {
            finish()
            return
        }

        findViewById<Button>(R.id.back_button).setOnClickListener {
            finish()
        }
        devicesList = findViewById(R.id.devices_list)
        statusText = findViewById(R.id.devices_status)

        deviceAdapter = DeviceAdapter(this).apply {
            onCommandClick = ::showDeviceCommands
        }
        devicesList.adapter = deviceAdapter

        loadDevices()
    }

    private fun loadDevices() {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        loadedDevices = emptyList()
        deviceAdapter.setDevices(emptyList())

        Api().get<DeviceListResponse>(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices",
            securityToken = token,
            onSuccess = { responseCode, response ->
                runOnUiThread {
                    when {
                        responseCode == 200 && response != null -> showDevices(response.devices)
                        responseCode == 403 -> statusText.text =
                            "Accès refusé. Vérifiez votre session et vos droits sur cette maison."
                        else -> statusText.text =
                            "Impossible de charger les appareils. Réessayez plus tard."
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

    private fun showDevices(devices: List<Device>) {
        loadedDevices = devices
        deviceAdapter.setDevices(devices)
        statusText.text = if (devices.isEmpty()) "Aucun appareil dans cette maison." else ""
    }


    private fun sendCommand(device: Device, command: String) {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        Api().post(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/${device.id}/command",
            data = DeviceCommandRequest(command),
            securityToken = token,
            onSuccess = { responseCode ->
                runOnUiThread {
                    val message = when (responseCode) {
                        200 -> "Commande envoyée."
                        403 -> "Accès refusé pour cette commande."
                        else -> "La commande n’a pas pu être envoyée."
                    }
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            },
            onError = {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Connexion impossible pendant l’envoi.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun showDeviceCommands(device: Device) {
        val commands = device.availableCommands
        if (commands.isEmpty()) {
            Toast.makeText(this, "Aucune commande disponible.", Toast.LENGTH_SHORT).show()
            return
        }

// une map pour traduire les commandes en français pour l'affichage dans la boîte de dialogue
        val labels = commands.map { command ->
            when (command.uppercase()) {
                "OPEN" -> "Ouvrir"
                "CLOSE" -> "Fermer"
                "STOP" -> "Arrêter"
                else -> command
            }
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("${device.type} · ${device.id}")
            .setItems(labels) { _, selectedIndex ->
                sendCommand(device, commands[selectedIndex])
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    // compagnon object pour définir la clé de l'extra
    companion object {
        const val EXTRA_HOUSE_ID = "house_id"
    }
}