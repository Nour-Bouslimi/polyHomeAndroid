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
import com.nour.polyhomeproject.HouseUsersActivity
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.Api
import com.nour.polyhomeproject.data.model.Device
import com.nour.polyhomeproject.data.model.DeviceCommandRequest
import com.nour.polyhomeproject.data.model.DeviceListResponse
import com.nour.polyhomeproject.data.storage.TokenStorage

class DevicesActivity : AppCompatActivity() {
    private var houseId: Int = -1
    private lateinit var devicesList: ListView
    private lateinit var statusText: TextView
    private lateinit var deviceAdapter: DeviceAdapter
    private lateinit var actionSpinner: Spinner
    private lateinit var applyButton: Button
    private var loadedDevices: List<Device> = emptyList()
    private val bulkCommands = listOf("OPEN", "CLOSE", "STOP")
    private val bulkCommandLabels = listOf("Ouvrir tout", "Fermer tout", "Arrêter tout")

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
        findViewById<Button>(R.id.users_button).setOnClickListener {
            startActivity(
                Intent(this, HouseUsersActivity::class.java)
                    .putExtra(HouseUsersActivity.EXTRA_HOUSE_ID, houseId)
            )
        }
        actionSpinner = findViewById(R.id.action_spinner)
        applyButton = findViewById(R.id.apply_button)
        actionSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            bulkCommandLabels
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        actionSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                updateBulkCommandButton()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                applyButton.isEnabled = false
            }
        }
        applyButton.setOnClickListener {
            val command = bulkCommands[actionSpinner.selectedItemPosition]
            confirmBulkCommand(command)
        }
        applyButton.isEnabled = false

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
        updateBulkCommandButton()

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
        updateBulkCommandButton()
    }

    private fun confirmBulkCommand(command: String) {
        val token = TokenStorage(applicationContext).get()
        if (token.isNullOrBlank()) {
            finish()
            return
        }

        val devices = loadedDevices.filter { device ->
            device.availableCommands.any { it.equals(command, ignoreCase = true) }
        }
        if (devices.isEmpty()) {
            Toast.makeText(this, "Aucun appareil ne propose cette commande.", Toast.LENGTH_SHORT).show()
            return
        }

        val label = bulkCommandLabels[bulkCommands.indexOf(command)]
        AlertDialog.Builder(this)
            .setTitle("Confirmer l’action")
            .setMessage("$label sur ${devices.size} appareil(s) ?")
            .setPositiveButton("Confirmer") { _, _ ->
                setBulkControlsEnabled(false)
                deviceAdapter.setCommandsEnabled(false)
                devicesList.isEnabled = false
                statusText.text = "Envoi de la commande aux appareils…"
                sendBulkCommand(command, devices, token)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun sendBulkCommand(
        command: String,
        devices: List<Device>,
        token: String,
        index: Int = 0,
        failedCount: Int = 0
    ) {
        if (index >= devices.size) {
            deviceAdapter.setCommandsEnabled(true)
            devicesList.isEnabled = true
            setBulkControlsEnabled(true)
            updateBulkCommandButton()
            statusText.text = ""
            val succeededCount = devices.size - failedCount
            Toast.makeText(
                this,
                "$succeededCount/${devices.size} appareils ont reçu la commande.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val device = devices[index]
        Api().post(
            path = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/${device.id}/command",
            data = DeviceCommandRequest(command),
            securityToken = token,
            onSuccess = { responseCode ->
                runOnUiThread {
                    sendBulkCommand(
                        command,
                        devices,
                        token,
                        index + 1,
                        failedCount + if (responseCode == 200) 0 else 1
                    )
                }
            },
            onError = {
                runOnUiThread {
                    sendBulkCommand(command, devices, token, index + 1, failedCount + 1)
                }
            }
        )
    }

    private fun updateBulkCommandButton() {
        if (!::applyButton.isInitialized || !::actionSpinner.isInitialized) return
        val position = actionSpinner.selectedItemPosition
        applyButton.isEnabled =
            position in bulkCommands.indices && hasDevicesForCommand(bulkCommands[position])
    }

    private fun setBulkControlsEnabled(enabled: Boolean) {
        actionSpinner.isEnabled = enabled
        applyButton.isEnabled = enabled &&
            actionSpinner.selectedItemPosition in bulkCommands.indices &&
            hasDevicesForCommand(bulkCommands[actionSpinner.selectedItemPosition])
    }

    private fun hasDevicesForCommand(command: String): Boolean =
        loadedDevices.any { device ->
            device.availableCommands.any { it.equals(command, ignoreCase = true) }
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

    companion object {
        const val EXTRA_HOUSE_ID = "house_id"
    }
}