package com.example.skillswapcampus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer
import com.example.skillswapcampus.repository.SwapRepository
import com.google.firebase.auth.FirebaseAuth

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val tvOffer = findViewById<TextView>(R.id.tvDetailOffer)
        val tvWant = findViewById<TextView>(R.id.tvDetailWant)
        val tvSchedule = findViewById<TextView>(R.id.tvDetailSchedule)
        val tvDetailUserEmail = findViewById<TextView>(R.id.tvDetailUserEmail)
        val tvDetailContact = findViewById<TextView>(R.id.tvDetailContact)
        val btnNavigate = findViewById<Button>(R.id.btnNavigate)
        val btnChatDetail = findViewById<Button>(R.id.btnChatDetail)

        val etRequestSchedule = findViewById<EditText>(R.id.etRequestSchedule)
        val etRequestLocation = findViewById<EditText>(R.id.etRequestLocation)
        val btnRequestSwap = findViewById<Button>(R.id.btnRequestSwap)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val layoutOwnerActions = findViewById<LinearLayout>(R.id.layoutDetailOwnerActions)
        val btnEditDetail = findViewById<Button>(R.id.btnEditDetail)
        val btnDeleteDetail = findViewById<Button>(R.id.btnDeleteDetail)

        val skillId = intent.getStringExtra("SKILL_ID") ?: ""
        val userId = intent.getStringExtra("USER_ID") ?: ""
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""
        val offer = intent.getStringExtra("OFFER") ?: "-"
        val want = intent.getStringExtra("WANT") ?: "-"
        val schedule = intent.getStringExtra("SCHEDULE") ?: "-"
        val contact = intent.getStringExtra("CONTACT") ?: "-"
        val latitude = intent.getDoubleExtra("LATITUDE", 5.1802)
        val longitude = intent.getDoubleExtra("LONGITUDE", 97.1437)

        tvOffer.text = "Menawarkan: $offer"
        tvWant.text = if (want.startsWith("Ingin belajar")) want else "Ingin Belajar: $want"
        tvSchedule.text = "Jadwal Default: $schedule"

        if (userEmail.isNotEmpty()) {
            tvDetailUserEmail.text = "👤 Pemilik Penawaran: $userEmail"
            tvDetailUserEmail.visibility = View.VISIBLE
        } else {
            tvDetailUserEmail.visibility = View.GONE
        }
        tvDetailContact.text = "📍 Lokasi Kampus / Kontak: $contact (Klik untuk Peta)"

        // Pre-fill input usulan dengan jadwal dan lokasi default (hanya jika belum ada savedInstanceState)
        if (savedInstanceState == null) {
            etRequestSchedule.setText(schedule)
            etRequestLocation.setText(contact)
        }

        // Tombol Arahkan ke Lokasi (Navigasi Rute)
        btnNavigate.setOnClickListener {
            val gmmIntentUri = Uri.parse("google.navigation:q=$latitude,$longitude")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                )
                startActivity(webIntent)
            }
        }

        // Tombol Tanya Lokasi / Chat
        btnChatDetail.setOnClickListener {
            val partner = if (userEmail.isNotEmpty()) userEmail else "Kampus"
            val intent = Intent(this, MessageActivity::class.java).apply {
                putExtra("EXTRA_PARTNER_EMAIL", partner)
                putExtra("EXTRA_SKILL_TITLE", offer)
            }
            startActivity(intent)
        }

        // Check ownership for logged in user
        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentUid = currentUser?.uid ?: ""
        val currentEmail = currentUser?.email ?: ""
        val isOwner = (userId.isNotEmpty() && userId == currentUid) ||
                (userEmail.isNotEmpty() && userEmail.equals(currentEmail, ignoreCase = true))

        if (isOwner && skillId.isNotEmpty()) {
            layoutOwnerActions.visibility = View.VISIBLE

            btnEditDetail.setOnClickListener {
                val intent = Intent(this, AddSkillActivity::class.java).apply {
                    putExtra("IS_EDIT", true)
                    putExtra("SKILL_ID", skillId)
                    putExtra("SKILL_OFFER", offer)
                    putExtra("SKILL_WANT", want)
                    putExtra("SKILL_SCHEDULE", schedule)
                    putExtra("SKILL_CONTACT", contact)
                }
                startActivity(intent)
                finish()
            }

            btnDeleteDetail.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Hapus Skill")
                    .setMessage("Apakah Anda yakin ingin menghapus penawaran skill '$offer'?")
                    .setPositiveButton("Hapus") { dialog, _ ->
                        SwapRepository.deleteSkill(this, skillId)
                        Toast.makeText(this, "Skill berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        finish()
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        } else {
            layoutOwnerActions.visibility = View.GONE
        }

        // Fitur klik lokasi untuk membuka Google Maps secara otomatis
        tvDetailContact.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(contact)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val browserIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(contact)}")
                )
                startActivity(browserIntent)
            }
        }

        // Tombol Ajukan Tukar Skill
        btnRequestSwap.setOnClickListener {
            val customSchedule = etRequestSchedule.text.toString().trim().ifEmpty { schedule }
            val customLocation = etRequestLocation.text.toString().trim().ifEmpty { contact }

            val requesterEmail = currentUser?.email ?: "Pengaju Skill (Anda)"
            val requesterUid = currentUser?.uid ?: ""

            val newOffer = SwapOffer(
                id = System.currentTimeMillis().toString(),
                userId = requesterUid,
                userEmail = requesterEmail,
                skillOffer = offer,
                skillWant = want,
                partnerName = requesterEmail,
                schedule = customSchedule,
                location = customLocation,
                status = OfferStatus.MENUNGGU,
                latitude = latitude,
                longitude = longitude
            )

            // Simpan ke SwapRepository lokal (SQLite)
            SwapRepository.addOffer(this, newOffer)

            Toast.makeText(
                this,
                "Berhasil mengajukan pertukaran skill! Status: MENUNGGU",
                Toast.LENGTH_LONG
            ).show()

            // Langsung buka ActivityActivity agar pengguna bisa melihat pengajuannya
            val intent = Intent(this, ActivityActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Tombol Kembali berjalan normal
        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}
