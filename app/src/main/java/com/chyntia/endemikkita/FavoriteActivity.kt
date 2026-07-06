package com.chyntia.endemikkita

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chyntia.endemikkita.adapter.EndemikAdapter
import com.chyntia.endemikkita.model.Endemik
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FavoriteActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EndemikAdapter
    private var listFavorite = ArrayList<Endemik>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite)

        recyclerView = findViewById(R.id.rvFavorite)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val prefs = getSharedPreferences("favorite", MODE_PRIVATE)
        val json = prefs.getString("data", null)

        if (json != null) {

            val type = object : TypeToken<ArrayList<Endemik>>() {}.type
            listFavorite = Gson().fromJson(json, type)

        }

        adapter = EndemikAdapter(listFavorite) { item ->

            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("DATA", item)
            startActivity(intent)

        }

        recyclerView.adapter = adapter

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.selectedItemId = R.id.menu_favorite

        bottomNav.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.menu_home -> {

                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true

                }

                R.id.menu_favorite -> true

                R.id.menu_profile -> {

                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true

                }

                else -> false

            }

        }

    }

}