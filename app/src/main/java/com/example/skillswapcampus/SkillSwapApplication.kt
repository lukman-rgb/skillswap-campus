package com.example.skillswapcampus

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class SkillSwapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Paksa aplikasi menggunakan mode terang (Light Mode) secara global
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
