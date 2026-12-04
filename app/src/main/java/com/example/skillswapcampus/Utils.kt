package com.example.skillswapcampus

fun formatPrivacyName(email: String?): String {
    if (email.isNullOrBlank()) return "Anggota Kampus"
    if (!email.contains("@")) return email.replaceFirstChar { it.uppercase() }
    val parts = email.split("@")
    val username = parts[0]
    val capitalized = username.replaceFirstChar { it.uppercase() }
    return if (username.length > 2) {
        "$capitalized (${username.take(2)}***)"
    } else {
        "$capitalized (***)"
    }
}
