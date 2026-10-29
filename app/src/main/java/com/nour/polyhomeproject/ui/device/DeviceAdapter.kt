package com.nour.polyhomeproject.ui.device

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.model.Device

class DeviceAdapter(context: Context) :
    ArrayAdapter<Device>(context, 0) {
    private val inflater = LayoutInflater.from(context)
    var onCommandClick: ((Device) -> Unit)? = null
    private var commandsEnabled = true

    fun setCommandsEnabled(enabled: Boolean) {
        commandsEnabled = enabled
        notifyDataSetChanged()
    }

    fun setDevices(devices: List<Device>) {
        clear()
        addAll(devices)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView
            ?: inflater.inflate(R.layout.list_item_device, parent, false)
        val device = getItem(position) ?: return row

        val details = mutableListOf(device.type, "Identifiant : ${device.id}")
        device.opening?.let { details += "Ouverture : $it" }
        device.power?.let { details += "Puissance : $it" }
        row.findViewById<TextView>(R.id.device_details).text = details.joinToString("\n")

        row.findViewById<Button>(R.id.device_commands_button).apply {
            isEnabled = commandsEnabled && device.availableCommands.isNotEmpty()
            setOnClickListener { onCommandClick?.invoke(device) }
        }
        return row
    }
}