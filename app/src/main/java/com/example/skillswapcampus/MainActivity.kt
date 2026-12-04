package com.example.skillswapcampus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.repository.SwapRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MainActivity : AppCompatActivity() {

    private lateinit var skillAdapter: SkillAdapter
    private val masterSkillList = mutableListOf<SkillModel>()
    private val displayedSkillList = mutableListOf<SkillModel>()
    private lateinit var mapView: MapView

    private lateinit var etSearchSkill: EditText
    private lateinit var recyclerViewSkills: RecyclerView
    private lateinit var progressBarLoading: ProgressBar
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvEmptySubtitle: TextView
    private lateinit var layoutErrorState: LinearLayout
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: Button

    private var currentSearchQuery: String = ""

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            Toast.makeText(this, "Izin lokasi diberikan.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Izin lokasi ditolak. Peta menampilkan posisi default.", Toast.LENGTH_SHORT).show()
        }
    }

    private val addSkillLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshSkillsFromRepository()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Restore state query jika terjadi rotasi layar
        savedInstanceState?.let {
            currentSearchQuery = it.getString("SEARCH_QUERY", "")
        }

        // 1. Inisialisasi konfigurasi OSMDroid terlebih dahulu
        val osmConfig = Configuration.getInstance()
        osmConfig.load(applicationContext, getSharedPreferences("osm_pref", MODE_PRIVATE))
        osmConfig.userAgentValue = packageName

        setContentView(R.layout.activity_main)

        // Request runtime permission lokasi secara aman
        checkAndRequestLocationPermissions()

        // Setup views & state
        initViews()

        // Setup Navigation Listener
        setupBottomNavigation()

        // Inisialisasi Peta menggunakan OpenTopoMap secara aman
        setupMap()

        // Setup RecyclerView
        recyclerViewSkills.layoutManager = LinearLayoutManager(this)

        skillAdapter = SkillAdapter(
            skillList = displayedSkillList,
            onItemClick = { selectedSkill ->
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("SKILL_ID", selectedSkill.id)
                    putExtra("USER_ID", selectedSkill.userId)
                    putExtra("USER_EMAIL", selectedSkill.userEmail)
                    putExtra("OFFER", selectedSkill.skillOffer)
                    putExtra("WANT", selectedSkill.skillWant)
                    putExtra("SCHEDULE", selectedSkill.schedule)
                    putExtra("CONTACT", selectedSkill.contact)
                    putExtra("LATITUDE", selectedSkill.latitude)
                    putExtra("LONGITUDE", selectedSkill.longitude)
                }
                startActivity(intent)
            },
            onEditClick = { selectedSkill ->
                val intent = Intent(this, AddSkillActivity::class.java).apply {
                    putExtra("IS_EDIT", true)
                    putExtra("SKILL_ID", selectedSkill.id)
                    putExtra("SKILL_OFFER", selectedSkill.skillOffer)
                    putExtra("SKILL_WANT", selectedSkill.skillWant)
                    putExtra("SKILL_SCHEDULE", selectedSkill.schedule)
                    putExtra("SKILL_CONTACT", selectedSkill.contact)
                }
                addSkillLauncher.launch(intent)
            },
            onDeleteClick = { selectedSkill ->
                showDeleteConfirmationDialog(selectedSkill)
            }
        )
        recyclerViewSkills.adapter = skillAdapter

        // Setup Real-time Search Listener
        setupSearchListener()

        // Tombol Retry pada Error State
        btnRetry.setOnClickListener {
            refreshSkillsFromRepository()
        }

        // Muat data awal dari SwapRepository lokal
        refreshSkillsFromRepository()

        // Tombol Tambah Skill
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddSkill)
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddSkillActivity::class.java)
            addSkillLauncher.launch(intent)
        }
    }

    private fun initViews() {
        etSearchSkill = findViewById(R.id.etSearchSkill)
        recyclerViewSkills = findViewById(R.id.recyclerViewSkills)
        progressBarLoading = findViewById(R.id.progressBarLoading)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvEmptySubtitle = findViewById(R.id.tvEmptySubtitle)
        layoutErrorState = findViewById(R.id.layoutErrorState)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)
        btnRetry = findViewById(R.id.btnRetry)

        if (currentSearchQuery.isNotEmpty()) {
            etSearchSkill.setText(currentSearchQuery)
        }
    }

    private fun checkAndRequestLocationPermissions() {
        val finePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarsePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (finePermission != PackageManager.PERMISSION_GRANTED && coarsePermission != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun setupMap() {
        try {
            mapView = findViewById(R.id.mapView)
            mapView.setTileSource(
                XYTileSource(
                    "OpenTopo",
                    0, 17, 256, ".png", arrayOf(
                        "https://a.tile.opentopomap.org/",
                        "https://b.tile.opentopomap.org/",
                        "https://c.tile.opentopomap.org/"
                    ),
                    "Map data: © OpenStreetMap contributors, SRTM | Map style: © OpenTopoMap (CC-BY-SA)"
                )
            )
            mapView.setMultiTouchControls(true)

            val mapController = mapView.controller
            mapController.setZoom(16.0)
            mapController.setCenter(GeoPoint(5.1802, 97.1437))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateMapMarkers() {
        try {
            if (!::mapView.isInitialized) return
            // Hapus marker lama, pertahankan overlay tile dasar
            mapView.overlays.clear()

            for (skill in displayedSkillList) {
                val marker = Marker(mapView)
                marker.position = GeoPoint(skill.latitude, skill.longitude)
                marker.title = skill.skillOffer
                marker.snippet = "Pemilik: ${formatPrivacyName(skill.userEmail)}\nLokasi: ${skill.contact}"
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                mapView.overlays.add(marker)
            }
            mapView.invalidate()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupSearchListener() {
        etSearchSkill.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString() ?: ""
                filterSkills(currentSearchQuery)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterSkills(query: String) {
        val cleanQuery = query.trim().lowercase()
        displayedSkillList.clear()

        if (cleanQuery.isEmpty()) {
            displayedSkillList.addAll(masterSkillList)
        } else {
            for (skill in masterSkillList) {
                if (skill.skillOffer.lowercase().contains(cleanQuery) ||
                    skill.skillWant.lowercase().contains(cleanQuery) ||
                    skill.schedule.lowercase().contains(cleanQuery) ||
                    skill.contact.lowercase().contains(cleanQuery) ||
                    skill.userEmail.lowercase().contains(cleanQuery)
                ) {
                    displayedSkillList.add(skill)
                }
            }
        }

        if (displayedSkillList.isEmpty()) {
            if (masterSkillList.isEmpty()) {
                showEmpty("Belum ada penawaran skill. Klik tombol + untuk menambah baru.")
            } else {
                showEmpty("Skill '$query' tidak ditemukan. Coba kata kunci lain.")
            }
        } else {
            showContent()
            skillAdapter.notifyDataSetChanged()
        }
        updateMapMarkers()
    }

    private fun refreshSkillsFromRepository() {
        showLoading()
        try {
            val repositorySkills = SwapRepository.getSkills(this)
            val repositoryOffers = SwapRepository.getOffers(this)
            val canceledSkillIds = repositoryOffers.filter { it.status == OfferStatus.DIBATALKAN }.map { it.id }.toSet()

            masterSkillList.clear()

            for (skill in repositorySkills) {
                if (canceledSkillIds.contains(skill.id)) continue

                val wantText = if (skill.skillWant.startsWith("Ingin belajar")) {
                    skill.skillWant
                } else {
                    "Ingin belajar: ${skill.skillWant}"
                }
                masterSkillList.add(
                    SkillModel(
                        id = skill.id,
                        userId = skill.userId,
                        userEmail = skill.userEmail,
                        skillOffer = skill.skillOffer,
                        skillWant = wantText,
                        schedule = skill.schedule,
                        contact = skill.contact,
                        latitude = skill.latitude,
                        longitude = skill.longitude
                    )
                )
            }

            filterSkills(currentSearchQuery)

        } catch (e: Exception) {
            showError("Gagal memuat data skill: ${e.localizedMessage}")
        }
    }

    private fun showLoading() {
        progressBarLoading.visibility = View.VISIBLE
        recyclerViewSkills.visibility = View.GONE
        layoutEmptyState.visibility = View.GONE
        layoutErrorState.visibility = View.GONE
    }

    private fun showContent() {
        progressBarLoading.visibility = View.GONE
        recyclerViewSkills.visibility = View.VISIBLE
        layoutEmptyState.visibility = View.GONE
        layoutErrorState.visibility = View.GONE
    }

    private fun showEmpty(message: String) {
        progressBarLoading.visibility = View.GONE
        recyclerViewSkills.visibility = View.GONE
        layoutEmptyState.visibility = View.VISIBLE
        layoutErrorState.visibility = View.GONE
        tvEmptySubtitle.text = message
        updateMapMarkers()
    }

    private fun showError(message: String) {
        progressBarLoading.visibility = View.GONE
        recyclerViewSkills.visibility = View.GONE
        layoutEmptyState.visibility = View.GONE
        layoutErrorState.visibility = View.VISIBLE
        tvErrorMessage.text = message
    }

    private fun showDeleteConfirmationDialog(skill: SkillModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Penawaran Skill")
            .setMessage("Apakah Anda yakin ingin menghapus penawaran skill '${skill.skillOffer}'?")
            .setPositiveButton("Hapus") { dialog, _ ->
                SwapRepository.deleteSkill(this, skill.id)
                Toast.makeText(this, "Skill berhasil dihapus!", Toast.LENGTH_SHORT).show()
                refreshSkillsFromRepository()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun setupBottomNavigation() {
        findViewById<View>(R.id.navBeranda)?.setOnClickListener {
            // Sudah berada di Beranda
        }

        findViewById<View>(R.id.navAktivitas)?.setOnClickListener {
            startActivity(Intent(this, ActivityActivity::class.java))
        }

        findViewById<View>(R.id.navPesan)?.setOnClickListener {
            startActivity(Intent(this, MessageActivity::class.java))
        }

        findViewById<View>(R.id.navProfil)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("SEARCH_QUERY", currentSearchQuery)
    }

    override fun onResume() {
        super.onResume()
        if (::mapView.isInitialized) {
            mapView.onResume()
        }
        refreshSkillsFromRepository()
    }

    override fun onPause() {
        super.onPause()
        if (::mapView.isInitialized) {
            mapView.onPause()
        }
    }
}
