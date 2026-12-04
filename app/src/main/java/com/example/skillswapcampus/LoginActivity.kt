package com.example.skillswapcampus

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var progressBarLogin: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Jika user sudah login sebelumnya, langsung arahkan ke MainActivity
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)
        progressBarLogin = findViewById(R.id.progressBarLogin)

        // Fitur Login dengan Validasi & State Management
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (!validateInputs(email, password, isRegister = false)) {
                return@setOnClickListener
            }

            setLoading(true)

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    setLoading(false)
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Login Berhasil! Selamat datang.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        val errorMsg = task.exception?.localizedMessage ?: "Login Gagal. Periksa email dan password."
                        Toast.makeText(this, "Login Gagal: $errorMsg", Toast.LENGTH_LONG).show()
                        tilPassword.error = "Email atau password salah!"
                    }
                }
        }

        // Fitur Registrasi Akun Baru dengan Validasi & State Management
        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (!validateInputs(email, password, isRegister = true)) {
                return@setOnClickListener
            }

            setLoading(true)

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    setLoading(false)
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Registrasi Berhasil! Akun telah dibuat.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        val errorMsg = task.exception?.localizedMessage ?: "Registrasi gagal."
                        Toast.makeText(this, "Registrasi Gagal: $errorMsg", Toast.LENGTH_LONG).show()
                        tilEmail.error = "Email mungkin sudah terdaftar atau tidak valid."
                    }
                }
        }
    }

    private fun validateInputs(email: String, password: String, isRegister: Boolean): Boolean {
        var isValid = true
        tilEmail.error = null
        tilPassword.error = null

        if (email.isEmpty()) {
            tilEmail.error = "Email tidak boleh kosong!"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Format email tidak valid! (contoh: user@unimal.ac.id)"
            isValid = false
        }

        if (password.isEmpty()) {
            tilPassword.error = "Password tidak boleh kosong!"
            isValid = false
        } else if (isRegister && password.length < 6) {
            tilPassword.error = "Password minimal 6 karakter untuk pendaftaran!"
            isValid = false
        }

        return isValid
    }

    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBarLogin.visibility = View.VISIBLE
            btnLogin.isEnabled = false
            btnRegister.isEnabled = false
        } else {
            progressBarLogin.visibility = View.GONE
            btnLogin.isEnabled = true
            btnRegister.isEnabled = true
        }
    }
}
