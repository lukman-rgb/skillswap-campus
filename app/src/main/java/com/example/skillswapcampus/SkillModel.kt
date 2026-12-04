package com.example.skillswapcampus

data class SkillModel(
    val id: String,
    val userId: String = "",
    val userEmail: String = "",
    val skillOffer: String,
    val skillWant: String,
    val schedule: String,
    val contact: String,
    val latitude: Double = 5.1802,
    val longitude: Double = 97.1437
)
