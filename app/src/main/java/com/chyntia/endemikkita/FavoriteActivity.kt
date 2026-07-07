package com.chyntia.endemikkita

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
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
    private var isDataLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite)

        initRecyclerView()
        loadFavorites()
        setupAdapter()
        setupBottomNav()
        setupSwipeToDelete()

        // Tambahkan tombol hapus semua di toolbar/actionbar jika ada
        supportActionBar?.let {
            it.title = "Favorit"
            it.setDisplayHomeAsUpEnabled(true)
        }
    }

    // ========== 1. INISIALISASI RECYCLERVIEW ==========
    private fun initRecyclerView() {
        recyclerView = findViewById(R.id.rvFavorite)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Tambahkan spacing antar item
        recyclerView.addItemDecoration(SpacingItemDecoration(8))
    }

    // ========== 2. SETUP ADAPTER ==========
    private fun setupAdapter() {
        adapter = EndemikAdapter(
            list = listFavorite,
            onClick = { item ->
                navigateToDetail(item)
            },
            onFavoriteRemove = { item ->
                removeFromFavorites(item)
            }
        )
        recyclerView.adapter = adapter
    }

    // ========== 3. LOAD FAVORITES ==========
    private fun loadFavorites() {
        try {
            val prefs = getSharedPreferences("favorite", MODE_PRIVATE)
            val json = prefs.getString("data", null)

            listFavorite = if (json != null && json.isNotEmpty()) {
                val type = object : TypeToken<ArrayList<Endemik>>() {}.type
                Gson().fromJson(json, type) ?: ArrayList()
            } else {
                ArrayList()
            }
            isDataLoaded = true
        } catch (e: Exception) {
            e.printStackTrace()
            listFavorite = ArrayList()
            Toast.makeText(this, "Gagal memuat data favorit", Toast.LENGTH_SHORT).show()
        }
    }

    // ========== 4. REMOVE FROM FAVORITES ==========
    private fun removeFromFavorites(item: Endemik) {
        // Cek apakah item ada di list
        if (!listFavorite.contains(item)) {
            Toast.makeText(this, "Item tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        // Hapus dari list
        listFavorite.remove(item)

        // Update shared preferences
        saveFavoritesToPrefs()

        // Update adapter
        adapter.updateData(listFavorite)

        // Tampilkan pesan sesuai kondisi
        if (listFavorite.isEmpty()) {
            Toast.makeText(this, "Belum ada favorit", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "${item.nama} dihapus dari favorit", Toast.LENGTH_SHORT).show()
        }
    }

    // ========== 5. SAVE FAVORITES TO PREFERENCES ==========
    private fun saveFavoritesToPrefs() {
        try {
            val prefs = getSharedPreferences("favorite", MODE_PRIVATE)
            val editor = prefs.edit()

            if (listFavorite.isEmpty()) {
                editor.remove("data")
            } else {
                val json = Gson().toJson(listFavorite)
                editor.putString("data", json)
            }
            editor.apply() // Menggunakan apply() untuk async
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
        }
    }

    // ========== 6. NAVIGASI ==========
    private fun navigateToDetail(item: Endemik) {
        try {
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("DATA", item)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal membuka detail", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToHome() {
        try {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToProfile() {
        try {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ========== 7. BOTTOM NAVIGATION ==========
    private fun setupBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.menu_favorite

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.menu_home -> {
                    navigateToHome()
                    true
                }
                R.id.menu_favorite -> true
                R.id.menu_profile -> {
                    navigateToProfile()
                    true
                }
                else -> false
            }
        }
    }

    // ========== 8. SWIPE TO DELETE ==========
    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                // Validasi posisi
                if (position != RecyclerView.NO_POSITION && position < listFavorite.size) {
                    val item = listFavorite[position]
                    showDeleteConfirmation(item, position)
                } else {
                    // Jika posisi tidak valid, refresh adapter
                    adapter.notifyItemChanged(position)
                }
            }

            // Background merah saat di-swipe
            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val background = ColorDrawable(ContextCompat.getColor(this@FavoriteActivity, R.color.red))

                if (dX > 0) { // Swipe ke kanan
                    background.setBounds(
                        itemView.left,
                        itemView.top,
                        itemView.left + dX.toInt(),
                        itemView.bottom
                    )
                } else if (dX < 0) { // Swipe ke kiri
                    background.setBounds(
                        itemView.right + dX.toInt(),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )
                } else {
                    background.setBounds(0, 0, 0, 0)
                }
                background.draw(c)

                // Gambar icon delete di atas background
                val deleteIcon = ContextCompat.getDrawable(this@FavoriteActivity, R.drawable.ic_delete)
                if (deleteIcon != null) {
                    val iconMargin = (itemView.height - deleteIcon.intrinsicHeight) / 2
                    val iconTop = itemView.top + iconMargin
                    val iconBottom = itemView.top + iconMargin + deleteIcon.intrinsicHeight

                    if (dX > 0) {
                        val iconLeft = itemView.left + iconMargin
                        val iconRight = itemView.left + iconMargin + deleteIcon.intrinsicWidth
                        deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                    } else if (dX < 0) {
                        val iconLeft = itemView.right - iconMargin - deleteIcon.intrinsicWidth
                        val iconRight = itemView.right - iconMargin
                        deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                    }
                    deleteIcon.draw(c)
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        })

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    // ========== 9. DIALOG KONFIRMASI ==========
    private fun showDeleteConfirmation(item: Endemik, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Favorit")
            .setMessage("Apakah Anda yakin ingin menghapus \"${item.nama}\" dari favorit?")
            .setIcon(R.drawable.ic_delete) // Menambahkan icon pada dialog
            .setPositiveButton("Hapus") { _, _ ->
                removeFromFavorites(item)
            }
            .setNegativeButton("Batal") { _, _ ->
                // Kembalikan item jika batal
                adapter.notifyItemChanged(position)
                Toast.makeText(this, "Penghapusan dibatalkan", Toast.LENGTH_SHORT).show()
            }
            .setCancelable(true)
            .show()
    }

    // ========== 10. CLEAR ALL FAVORITES ==========
    fun clearAllFavorites() {
        if (listFavorite.isEmpty()) {
            Toast.makeText(this, "Tidak ada favorit untuk dihapus", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus Semua Favorit")
            .setMessage("Apakah Anda yakin ingin menghapus semua favorit?")
            .setIcon(R.drawable.ic_delete)
            .setPositiveButton("Hapus Semua") { _, _ ->
                listFavorite.clear()
                saveFavoritesToPrefs()
                adapter.updateData(listFavorite)
                Toast.makeText(this, "Semua favorit telah dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ========== 11. FITUR TAMBAHAN ==========
    fun hasFavorites(): Boolean = listFavorite.isNotEmpty()

    fun getFavoriteCount(): Int = listFavorite.size

    // ========== 12. REFRESH DATA ==========
    override fun onResume() {
        super.onResume()
        refreshData()
    }

    override fun onRestart() {
        super.onRestart()
        refreshData()
    }

    private fun refreshData() {
        // Simpan posisi scroll saat ini
        val currentPosition = (recyclerView.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition() ?: 0

        // Load ulang data
        loadFavorites()

        // Update adapter
        adapter.updateData(listFavorite)

        // Kembalikan posisi scroll
        if (listFavorite.isNotEmpty()) {
            recyclerView.scrollToPosition(currentPosition)
        }

        // Tampilkan pesan jika kosong
        if (listFavorite.isEmpty() && isDataLoaded) {
            Toast.makeText(this, "Belum ada favorit", Toast.LENGTH_SHORT).show()
        }
    }

    // ========== 13. OPTIONS MENU ==========
    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.favorite_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_clear_all -> {
                clearAllFavorites()
                true
            }
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}