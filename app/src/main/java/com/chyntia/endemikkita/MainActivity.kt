package com.chyntia.endemikkita

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chyntia.endemikkita.adapter.EndemikAdapter
import com.chyntia.endemikkita.model.Endemik
import com.chyntia.endemikkita.network.ApiClient
import android.widget.ProgressBar
import android.view.View
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EndemikAdapter
    private lateinit var searchView: SearchView
    private lateinit var spinner: Spinner
    private lateinit var progressBar: ProgressBar

    private val listEndemik = ArrayList<Endemik>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.rvEndemik)
        recyclerView.layoutManager = LinearLayoutManager(this)

        searchView = findViewById(R.id.searchView)
        spinner = findViewById(R.id.spFilter)

        progressBar = findViewById(R.id.progressBar)

        val pilihan = arrayOf("Semua", "Flora", "Fauna")
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.setOnItemSelectedListener {

            when(it.itemId){

                R.id.menu_home -> true

                R.id.menu_favorite ->{

                    startActivity(
                        Intent(this, FavoriteActivity::class.java)
                    )

                    true
                }

                R.id.menu_profile ->{

                    startActivity(
                        Intent(this, ProfileActivity::class.java)
                    )

                    true
                }

                else -> false

            }

        }

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            pilihan
        )

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    when (position) {
                        0 -> tampilkanSemua()
                        1 -> filterTipe("Tumbuhan")
                        2 -> filterTipe("Hewan")
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterData(newText ?: "")
                return true
            }
        })

        getData()
    }

    private fun getData() {
        progressBar.visibility = View.VISIBLE

        ApiClient.instance.getEndemik().enqueue(object : Callback<List<Endemik>> {

            override fun onResponse(
                call: Call<List<Endemik>>,
                response: Response<List<Endemik>>

            ) {

                if (response.isSuccessful && response.body() != null) {

                    listEndemik.clear()
                    listEndemik.addAll(response.body()!!)
                    progressBar.visibility = View.GONE
                    tampilkanSemua()

                } else {

                    Toast.makeText(
                        this@MainActivity,
                        "Data tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()

                }

            }

            override fun onFailure(call: Call<List<Endemik>>, t: Throwable) {

                Toast.makeText(
                    this@MainActivity,
                    "Error : ${t.message}",
                    Toast.LENGTH_LONG
                ).show()

            }

        })

    }

    private fun tampilkanSemua() {

        adapter = EndemikAdapter(listEndemik) { item ->

            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("DATA", item)
            startActivity(intent)

        }

        recyclerView.adapter = adapter

    }

    private fun filterData(keyword: String) {

        val hasil = listEndemik.filter {

            it.nama.contains(keyword, true) ||
                    it.nama_latin.contains(keyword, true)

        }

        adapter = EndemikAdapter(hasil) { item ->

            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("DATA", item)
            startActivity(intent)

        }

        recyclerView.adapter = adapter

    }

    private fun filterTipe(tipe: String) {

        val hasil = listEndemik.filter {

            it.tipe.equals(tipe, true)

        }

        adapter = EndemikAdapter(hasil) { item ->

            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("DATA", item)
            startActivity(intent)

        }

        recyclerView.adapter = adapter

    }

}