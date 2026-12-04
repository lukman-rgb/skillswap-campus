package com.example.skillswapcampus

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer
import com.example.skillswapcampus.repository.SwapRepository
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

class AddSkillActivity : AppCompatActivity() {

    private var isEditMode = false
    private var editingSkillId: String? = null

    private var selectedLat: Double = 5.1802
    private var selectedLng: Double = 97.1437

    private lateinit var tvTitle: TextView
    private lateinit var tilOffer: TextInputLayout
    private lateinit var tilWant: TextInputLayout
    private lateinit var tilSchedule: TextInputLayout
    private lateinit var tilContact: TextInputLayout
    private lateinit var etOffer: EditText
    private lateinit var etWant: EditText
    private lateinit var etSchedule: EditText
    private lateinit var etContact: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var progressBarAddSkill: ProgressBar

    private lateinit var btnLocLib: Button
    private lateinit var btnLocEng: Button
    private lateinit var btnLocPark: Button
    private lateinit var btnLocCanteen: Button
    private lateinit var btnLocGps: Button

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            fetchGpsLocation()
        } else {
            Toast.makeText(this, "Izin lokasi ditolak, menggunakan koordinat default kampus.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_skill)

        initViews()

        // Setup Date & Time picker for Schedule
        etSchedule.setOnClickListener {
            showDateTimePicker()
        }
        tilSchedule.setEndIconOnClickListener {
            showDateTimePicker()
        }

        isEditMode = intent.getBooleanExtra("IS_EDIT", false)
        editingSkillId = intent.getStringExtra("SKILL_ID")

        if (isEditMode && editingSkillId != null) {
            tvTitle.text = "Edit Penawaran Skill"
            btnSave.text = "Update Penawaran"

            if (savedInstanceState == null) {
                etOffer.setText(intent.getStringExtra("SKILL_OFFER") ?: "")
                etWant.setText(intent.getStringExtra("SKILL_WANT") ?: "")
                etSchedule.setText(intent.getStringExtra("SKILL_SCHEDULE") ?: "")
                etContact.setText(intent.getStringExtra("SKILL_CONTACT") ?: "")
            }
        }

        // Location quick selection listeners
        btnLocLib.setOnClickListener {
            etContact.setText("Perpustakaan Utama Unimal Lt. 2")
            selectedLat = 5.1802
            selectedLng = 97.1437
            Toast.makeText(this, "Lokasi diset ke Perpustakaan Utama", Toast.LENGTH_SHORT).show()
        }

        btnLocEng.setOnClickListener {
            etContact.setText("Gedung Kuliah Fakultas Teknik Ruang 3")
            selectedLat = 5.1815
            selectedLng = 97.1450
            Toast.makeText(this, "Lokasi diset ke Gedung Teknik", Toast.LENGTH_SHORT).show()
        }

        btnLocPark.setOnClickListener {
            etContact.setText("Taman Kampus Utama Unimal")
            selectedLat = 5.1790
            selectedLng = 97.1420
            Toast.makeText(this, "Lokasi diset ke Taman Kampus", Toast.LENGTH_SHORT).show()
        }

        btnLocCanteen.setOnClickListener {
            etContact.setText("Kantin Pusat Kampus Unimal")
            selectedLat = 5.1798
            selectedLng = 97.1440
            Toast.makeText(this, "Lokasi diset ke Kantin Pusat", Toast.LENGTH_SHORT).show()
        }

        btnLocGps.setOnClickListener {
            checkAndFetchGpsLocation()
        }

        btnSave.setOnClickListener {
            val offer = etOffer.text.toString().trim()
            val want = etWant.text.toString().trim()
            val schedule = etSchedule.text.toString().trim()
            val contact = etContact.text.toString().trim()

            clearErrors()

            if (!validateForm(offer, want, schedule, contact)) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setLoading(true)

            try {
                val currentUser = FirebaseAuth.getInstance().currentUser
                val userId = currentUser?.uid ?: ""
                val userEmail = currentUser?.email ?: ""

                if (isEditMode && editingSkillId != null) {
                    val updatedSkill = SkillModel(
                        id = editingSkillId!!,
                        userId = userId,
                        userEmail = userEmail,
                        skillOffer = offer,
                        skillWant = want,
                        schedule = schedule,
                        contact = contact,
                        latitude = selectedLat,
                        longitude = selectedLng
                    )
                    SwapRepository.updateSkill(this, updatedSkill)

                    Toast.makeText(this, "Berhasil mengupdate penawaran skill!", Toast.LENGTH_SHORT).show()
                } else {
                    val newId = System.currentTimeMillis().toString()
                    val newSkill = SkillModel(
                        id = newId,
                        userId = userId,
                        userEmail = userEmail,
                        skillOffer = offer,
                        skillWant = want,
                        schedule = schedule,
                        contact = contact,
                        latitude = selectedLat,
                        longitude = selectedLng
                    )
                    SwapRepository.addSkill(this, newSkill)

                    val newOffer = SwapOffer(
                        id = newId,
                        userId = userId,
                        userEmail = userEmail,
                        skillOffer = offer,
                        skillWant = want,
                        partnerName = if (userEmail.isNotEmpty()) userEmail else "Anda (Pengaju)",
                        schedule = schedule,
                        location = contact,
                        status = OfferStatus.MENUNGGU,
                        latitude = selectedLat,
                        longitude = selectedLng,
                        acceptedBy = ""
                    )
                    SwapRepository.addOffer(this, newOffer)

                    Toast.makeText(this, "Berhasil menambahkan penawaran skill!", Toast.LENGTH_SHORT).show()
                }

                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                setLoading(false)
                Toast.makeText(this, "Gagal menyimpan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val dateCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val days = arrayOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
                val dayOfWeek = days[dateCal.get(Calendar.DAY_OF_WEEK) - 1]

                val months = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agt", "Sep", "Okt", "Nov", "Des")
                val monthName = months[month]

                TimePickerDialog(
                    this,
                    { _, startHour, startMinute ->
                        val startTimeStr = String.format("%02d:%02d", startHour, startMinute)
                        TimePickerDialog(
                            this,
                            { _, endHour, endMinute ->
                                val endTimeStr = String.format("%02d:%02d", endHour, endMinute)
                                val finalSchedule = "$dayOfWeek, $dayOfMonth $monthName $year • $startTimeStr - $endTimeStr"
                                etSchedule.setText(finalSchedule)
                            },
                            startHour + 1, startMinute, true
                        ).apply {
                            setTitle("Pilih Jam Selesai")
                            show()
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).apply {
                    setTitle("Pilih Jam Mulai")
                    show()
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun initViews() {
        tvTitle = findViewById(R.id.tvAddSkillTitle)
        tilOffer = findViewById(R.id.tilSkillOffer)
        tilWant = findViewById(R.id.tilSkillWant)
        tilSchedule = findViewById(R.id.tilSchedule)
        tilContact = findViewById(R.id.tilContact)
        etOffer = findViewById(R.id.etSkillOffer)
        etWant = findViewById(R.id.etSkillWant)
        etSchedule = findViewById(R.id.etSchedule)
        etContact = findViewById(R.id.etContact)
        btnSave = findViewById(R.id.btnSaveSkill)
        btnCancel = findViewById(R.id.btnCancelAddSkill)
        progressBarAddSkill = findViewById(R.id.progressBarAddSkill)

        btnLocLib = findViewById(R.id.btnLocLib)
        btnLocEng = findViewById(R.id.btnLocEng)
        btnLocPark = findViewById(R.id.btnLocPark)
        btnLocCanteen = findViewById(R.id.btnLocCanteen)
        btnLocGps = findViewById(R.id.btnLocGps)
    }

    private fun checkAndFetchGpsLocation() {
        val finePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarsePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (finePermission == PackageManager.PERMISSION_GRANTED || coarsePermission == PackageManager.PERMISSION_GRANTED) {
            fetchGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchGpsLocation() {
        try {
            val finePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            val coarsePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            if (finePermission == PackageManager.PERMISSION_GRANTED || coarsePermission == PackageManager.PERMISSION_GRANTED) {
                val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
                val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

                if (location != null) {
                    selectedLat = location.latitude
                    selectedLng = location.longitude
                    etContact.setText("Lokasi GPS (Lat: $selectedLat, Lng: $selectedLng)")
                    Toast.makeText(this, "Berhasil mendapatkan lokasi GPS!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Lokasi GPS belum tersedia, menggunakan default kampus.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Izin lokasi belum diberikan.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
            Toast.makeText(this, "Akses GPS dibatasi izin: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal mengambil GPS: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearErrors() {
        tilOffer.error = null
        tilWant.error = null
        tilSchedule.error = null
        tilContact.error = null
    }

    private fun validateForm(offer: String, want: String, schedule: String, contact: String): Boolean {
        var isValid = true
        if (offer.isEmpty()) {
            tilOffer.error = "Skill yang ditawarkan tidak boleh kosong"
            isValid = false
        }
        if (want.isEmpty()) {
            tilWant.error = "Skill yang ingin dipelajari tidak boleh kosong"
            isValid = false
        }
        if (schedule.isEmpty()) {
            tilSchedule.error = "Jadwal tidak boleh kosong"
            isValid = false
        }
        if (contact.isEmpty()) {
            tilContact.error = "Lokasi/Kontak tidak boleh kosong"
            isValid = false
        }
        return isValid
    }

    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBarAddSkill.visibility = View.VISIBLE
            btnSave.isEnabled = false
            btnCancel.isEnabled = false
        } else {
            progressBarAddSkill.visibility = View.GONE
            btnSave.isEnabled = true
            btnCancel.isEnabled = true
        }
    }
}
