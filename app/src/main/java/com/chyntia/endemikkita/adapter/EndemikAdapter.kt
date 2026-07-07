package com.chyntia.endemikkita.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.chyntia.endemikkita.R
import com.chyntia.endemikkita.model.Endemik

class EndemikAdapter(
    private var list: List<Endemik>,
    private val onFavoriteRemove: ((Endemik) -> Unit)? = null,
    private val onClick: (Endemik) -> Unit
) : RecyclerView.Adapter<EndemikAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val foto: ImageView = itemView.findViewById(R.id.imgFoto)
        val nama: TextView = itemView.findViewById(R.id.tvNama)
        val latin: TextView = itemView.findViewById(R.id.tvLatin)
        val asal: TextView = itemView.findViewById(R.id.tvAsal)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
        val btnHapus: ImageView = itemView.findViewById(R.id.btnHapusFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_endemik, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]
        val context = holder.itemView.context

        holder.apply {
            nama.text = data.nama
            latin.text = data.nama_latin
            asal.text = context.getString(R.string.asal_format, data.asal)
            status.text = data.status

            when {
                data.status.contains("Terancam", true) ||
                        data.status.contains("Kritis", true) -> {
                    status.setTextColor(context.getColor(R.color.red))
                }
                data.status.contains("Dilindungi", true) -> {
                    status.setTextColor(context.getColor(R.color.orange))
                }
                else -> {
                    status.setTextColor(context.getColor(R.color.green))
                }
            }
        }

        holder.itemView.setOnClickListener {
            onClick(data)
        }

        if (onFavoriteRemove == null) {
            holder.btnHapus.visibility = View.GONE
        } else {
            holder.btnHapus.visibility = View.VISIBLE
            holder.btnHapus.setOnClickListener {
                showDeleteConfirmation(holder, data)
            }
        }

        Glide.with(context)
            .load(data.foto)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerCrop()
            .into(holder.foto)
    }

    private fun showDeleteConfirmation(holder: ViewHolder, data: Endemik) {
        val context = holder.itemView.context
        AlertDialog.Builder(context)
            .setTitle("Hapus Favorit")
            .setMessage(context.getString(R.string.hapus_favorit_confirm, data.nama))
            .setPositiveButton("Hapus") { _, _ ->
                deleteItem(holder.bindingAdapterPosition, data, holder.itemView)
            }
            .setNegativeButton("Batal", null)
            .setCancelable(true)
            .show()
    }

    private fun deleteItem(position: Int, data: Endemik, itemView: View) {
        if (position == RecyclerView.NO_POSITION || position >= list.size) {
            return
        }

        val mutableList = list.toMutableList()
        mutableList.removeAt(position)
        list = mutableList

        notifyItemRemoved(position)
        notifyItemRangeChanged(position, list.size)

        onFavoriteRemove?.invoke(data)

        Toast.makeText(
            itemView.context,
            itemView.context.getString(R.string.hapus_favorit_success, data.nama),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun updateData(newList: List<Endemik>) {
        list = newList
        notifyDataSetChanged()
    }

    fun getCurrentList(): List<Endemik> = list
}
