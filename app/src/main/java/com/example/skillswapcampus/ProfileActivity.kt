package com.example.skillswapcampus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.skillswapcampus.repository.SwapRepository
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivProfileAvatar: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var btnLogout: Button

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val uid = currentUser?.uid ?: "default_user"

            // Simpan URI ke SharedPreferences berdasarkan UID agar persisten
            val prefs = getSharedPreferences("profile_prefs", MODE_PRIVATE)
            prefs.edit().putString("profile_uri_$uid", uri.toString()).apply()

            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                // Ignore if persistable permission not supported by provider
            }

            ivProfileAvatar.setImageURI(uri)
            Toast.makeText(this, "Foto profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        ivProfileAvatar = findViewById(R.id.ivProfileAvatar)
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        tvCompletedCount = findViewById(R.id.tvCompletedCount)
        tvActiveCount = findViewById(R.id.tvActiveCount)
        btnLogout = findViewById(R.id.btnLogout)

        setupBottomNavigation()
        displayUserInfo()
        loadProfileStats()
        loadSavedProfileImage()

        ivProfileAvatar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "Berhasil Keluar", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        displayUserInfo()
        loadProfileStats()
        loadSavedProfileImage()
    }

    private fun displayUserInfo() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null && !currentUser.email.isNullOrEmpty()) {
            val email = currentUser.email!!
            tvUserEmail.text = formatPrivacyName(email)
            tvUserName.text = formatPrivacyName(email.substringBefore("@"))
        } else {
            tvUserName.text = "Pengguna SkillSwap"
            tvUserEmail.text = "Pengguna Belum Login"
        }
    }

    private fun loadProfileStats() {
        val completedCount = SwapRepository.getCompletedCount(this)
        val activeCount = SwapRepository.getActiveCount(this)

        tvCompletedCount.text = completedCount.toString()
        tvActiveCount.text = activeCount.toString()
    }

    private fun loadSavedProfileImage() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val uid = currentUser?.uid ?: "default_user"
        val prefs = getSharedPreferences("profile_prefs", MODE_PRIVATE)
        val savedUriStr = prefs.getString("profile_uri_$uid", null)

        if (!savedUriStr.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(savedUriStr)
                ivProfileAvatar.setImageURI(uri)
            } catch (e: Exception) {
                ivProfileAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            }
        }
    }

    private fun setupBottomNavigation() {
        findViewById<View>(R.id.navBeranda)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<View>(R.id.navAktivitas)?.setOnClickListener {
            startActivity(Intent(this, ActivityActivity::class.java))
            finish()
        }

        findViewById<View>(R.id.navPesan)?.setOnClickListener {
            startActivity(Intent(this, MessageActivity::class.java))
            finish()
        }

        findViewById<View>(R.id.navProfil)?.setOnClickListener {
            // Sudah berada di halaman Profil
        }
    }
}
