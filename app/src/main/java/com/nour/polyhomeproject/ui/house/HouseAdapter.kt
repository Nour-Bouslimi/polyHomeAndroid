package com.nour.polyhomeproject.ui.house

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.model.House

class HouseAdapter(context: Context) : ArrayAdapter<House>(context, 0) {
    private val inflater = LayoutInflater.from(context)

    fun setHouses(houses: List<House>) {
        clear()
        addAll(houses)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView
            ?: inflater.inflate(R.layout.list_item_house, parent, false)
        val house = getItem(position) ?: return row
        row.findViewById<TextView>(R.id.house_name).text =
            "Maison ${house.houseId} · ${if (house.owner) "Propriétaire" else "Partagée"}"
        return row
    }
}