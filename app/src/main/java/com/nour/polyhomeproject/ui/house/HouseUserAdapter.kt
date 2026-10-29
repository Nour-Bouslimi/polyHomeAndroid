package com.nour.polyhomeproject.ui.house

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import com.nour.polyhomeproject.R
import com.nour.polyhomeproject.data.model.HouseUser

class HouseUserAdapter(context: Context) : ArrayAdapter<HouseUser>(context, 0) {
    private val inflater = LayoutInflater.from(context)
    var onRemoveUser: ((HouseUser) -> Unit)? = null

    fun setUsers(users: List<HouseUser>) {
        clear()
        addAll(users)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView
            ?: inflater.inflate(R.layout.list_item_house_user, parent, false)
        val user = getItem(position) ?: return row

        row.findViewById<TextView>(R.id.user_login).text = user.userLogin
        row.findViewById<TextView>(R.id.user_role).text =
            if (user.owner == 1) "Propriétaire" else "Invité"
        row.findViewById<Button>(R.id.remove_user_button).apply {
            visibility = if (user.owner == 1) View.GONE else View.VISIBLE
            setOnClickListener { onRemoveUser?.invoke(user) }
        }
        return row
    }
}