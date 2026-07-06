package com.chyntia.endemikkita

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.chyntia.endemikkita.model.Endemik
import android.widget.Button
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DetailActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val data = intent.getSerializableExtra("DATA") as Endemik

        val img = findViewById<ImageView>(R.id.imgDetail)
        val nama = findViewById<TextView>(R.id.tvNama)
        val latin = findViewById<TextView>(R.id.tvLatin)
        val status = findViewById<TextView>(R.id.tvStatus)
        val asal = findViewById<TextView>(R.id.tvAsal)
        val sebaran = findViewById<TextView>(R.id.tvSebaran)
        val famili = findViewById<TextView>(R.id.tvFamili)
        val genus = findViewById<TextView>(R.id.tvGenus)
        val deskripsi = findViewById<TextView>(R.id.tvDeskripsi)

        val btnFavorite = findViewById<Button>(R.id.btnFavorite)

        btnFavorite.setOnClickListener {

            val prefs = getSharedPreferences("favorite", MODE_PRIVATE)

            val json = prefs.getString("data", null)

            val type = object : TypeToken<ArrayList<Endemik>>() {}.type

            val list = if (json == null)
                ArrayList<Endemik>()
            else
                Gson().fromJson<ArrayList<Endemik>>(json, type)

            data?.let {

                list.add(it)

            }

            prefs.edit().putString("data", Gson().toJson(list)).apply()

            Toast.makeText(this, "Ditambahkan ke Favorite", Toast.LENGTH_SHORT).show()

        }


        Glide.with(this)
            .load(data.foto)
            .into(img)

        nama.text = data.nama
        latin.text = data.nama_latin
        status.text = "Status : ${data.status}"
        asal.text = "Asal : ${data.asal}"
        sebaran.text = "Sebaran : ${data.sebaran}"
        famili.text = "Famili : ${data.famili}"
        genus.text = "Genus : ${data.genus}"
        deskripsi.text = data.deskripsi
    }
}