package com.example.skillswapcampus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer
import com.example.skillswapcampus.repository.SwapRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ActivityActivity : AppCompatActivity() {

    private lateinit var rvActivityList: RecyclerView
    private lateinit var tvEmptyActivity: TextView
    private lateinit var adapter: ActivityAdapter
    private val offerList = mutableListOf<SwapOffer>()

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private var offersListener: ListenerRegistration? = null

    override fun onStart() {
        super.onStart()
        startRealtimeOffersListener()
    }

    override fun onStop() {
        super.onStop()
        offersListener?.remove()
        offersListener = null
    }

    private fun startRealtimeOffersListener() {
        offersListener?.remove()
        offersListener = firestore.collection("offers")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    for (doc in snapshot.documents) {
                        val id = doc.getString("id") ?: doc.id
                        val userId = doc.getString("userId") ?: ""
                        val userEmail = doc.getString("userEmail") ?: ""
                        val skillOffer = doc.getString("skillOffer") ?: ""
                        val skillWant = doc.getString("skillWant") ?: ""
                        val partnerName = doc.getString("partnerName") ?: ""
                        val schedule = doc.getString("schedule") ?: ""
                        val location = doc.getString("location") ?: ""
                        val statusStr = doc.getString("status") ?: "MENUNGGU"
                        val status = try { OfferStatus.valueOf(statusStr) } catch (e: Exception) { OfferStatus.MENUNGGU }
                        val latitude = doc.getDouble("latitude") ?: 5.1802
                        val longitude = doc.getDouble("longitude") ?: 97.1437
                        val acceptedBy = doc.getString("acceptedBy") ?: ""

                        val offer = SwapOffer(id, userId, userEmail, skillOffer, skillWant, partnerName, schedule, location, status, latitude, longitude, acceptedBy)
                        SwapRepository.addOffer(this, offer)
                    }
                    loadData()
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activity)

        // Setup Bottom Navigation Bar
        setupBottomNavigation()

        rvActivityList = findViewById(R.id.rvActivityList)
        tvEmptyActivity = findViewById(R.id.tvEmptyActivity)

        rvActivityList.layoutManager = LinearLayoutManager(this)

        adapter = ActivityAdapter(
            offerList = offerList,
            onAcceptClick = { offer ->
                handleAcceptOffer(offer)
            },
            onRejectClick = { offer ->
                handleRejectOffer(offer)
            },
            onCompleteClick = { offer ->
                handleCompleteOffer(offer)
            },
            onCancelClick = { offer ->
                handleCancelOffer(offer)
            },
            onDirectionsClick = { offer ->
                handleDirections(offer)
            },
            onChatClick = { offer ->
                handleChat(offer)
            }
        )

        rvActivityList.adapter = adapter

        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        offerList.clear()
        offerList.addAll(SwapRepository.getOffers(this))

        if (offerList.isEmpty()) {
            tvEmptyActivity.visibility = View.VISIBLE
            rvActivityList.visibility = View.GONE
        } else {
            tvEmptyActivity.visibility = View.GONE
            rvActivityList.visibility = View.VISIBLE
            adapter.notifyDataSetChanged()
        }
    }

    private fun handleAcceptOffer(offer: SwapOffer) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val acceptorEmail = currentUser?.email ?: "Penerima"
        val success = SwapRepository.acceptOffer(this, offer.id, acceptorEmail)
        if (success) {
            Toast.makeText(
                this,
                "Penawaran dari ${offer.partnerName} diterima! Waktu & lokasi telah dikonfirmasi.",
                Toast.LENGTH_SHORT
            ).show()
            loadData()
        }
    }

    private fun handleRejectOffer(offer: SwapOffer) {
        val success = SwapRepository.updateStatus(this, offer.id, OfferStatus.DITOLAK)
        if (success) {
            Toast.makeText(
                this,
                "Penawaran dari ${offer.partnerName} ditolak.",
                Toast.LENGTH_SHORT
            ).show()
            loadData()
        }
    }

    private fun handleCompleteOffer(offer: SwapOffer) {
        val success = SwapRepository.updateStatus(this, offer.id, OfferStatus.SELESAI)
        if (success) {
            Toast.makeText(
                this,
                "Aktivitas pertukaran skill bersama ${offer.partnerName} telah selesai!",
                Toast.LENGTH_SHORT
            ).show()
            loadData()
        }
    }

    private fun handleCancelOffer(offer: SwapOffer) {
        AlertDialog.Builder(this)
            .setTitle("Batalkan Pertukaran Skill")
            .setMessage("Apakah Anda yakin ingin membatalkan penawaran pertukaran skill ini?")
            .setPositiveButton("Ya, Batalkan") { dialog, _ ->
                val success = SwapRepository.updateStatus(this, offer.id, OfferStatus.DIBATALKAN)
                if (success) {
                    Toast.makeText(
                        this,
                        "Penawaran skill telah dibatalkan.",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadData()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun handleDirections(offer: SwapOffer) {
        val gmmIntentUri = Uri.parse("google.navigation:q=${offer.latitude},${offer.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${offer.latitude},${offer.longitude}")
            )
            startActivity(webIntent)
        }
    }

    private fun handleChat(offer: SwapOffer) {
        val partner = if (offer.userEmail.isNotEmpty()) offer.userEmail else offer.partnerName
        val intent = Intent(this, MessageActivity::class.java).apply {
            putExtra("EXTRA_PARTNER_EMAIL", partner)
            putExtra("EXTRA_SKILL_TITLE", offer.skillOffer)
        }
        startActivity(intent)
    }

    private fun setupBottomNavigation() {
        // Navigasi ke Beranda
        findViewById<View>(R.id.navBeranda)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // Navigasi ke Pesan
        findViewById<View>(R.id.navPesan)?.setOnClickListener {
            startActivity(Intent(this, MessageActivity::class.java))
            finish()
        }

        // Navigasi ke Profil
        findViewById<View>(R.id.navProfil)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}
