package com.chyntia.endemikkita.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.chyntia.endemikkita.R
import com.chyntia.endemikkita.model.Endemik

class EndemikAdapter(
    private val list: List<Endemik>,
    private val onClick: (Endemik) -> Unit
) : RecyclerView.Adapter<EndemikAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val foto: ImageView = itemView.findViewById(R.id.imgFoto)
        val nama: TextView = itemView.findViewById(R.id.tvNama)
        val latin: TextView = itemView.findViewById(R.id.tvLatin)
        val asal: TextView = itemView.findViewById(R.id.tvAsal)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_endemik, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.nama.text = data.nama
        holder.latin.text = data.nama_latin
        holder.asal.text = data.asal
        holder.status.text = data.status

        if (data.status.contains("Terancam", true)) {
            holder.status.setTextColor(
                holder.itemView.context.getColor(R.color.red)
            )
        } else {
            holder.status.setTextColor(
                holder.itemView.context.getColor(R.color.green)
            )
        }
        holder.asal.text = "Asal : ${data.asal}"

        holder.itemView.setOnClickListener {

            android.util.Log.d("TEST_CLICK", "Klik : ${data.nama}")

            onClick(data)

        }

        Glide.with(holder.itemView.context)
            .load(data.foto)
            .into(holder.foto)
    }
}
