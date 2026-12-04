package com.example.skillswapcampus.model

enum class OfferStatus {
    MENUNGGU,
    DITERIMA,
    DITOLAK,
    SELESAI,
    DIBATALKAN
}

data class SwapOffer(
    val id: String,
    val userId: String = "",
    val userEmail: String = "",
    val skillOffer: String,
    val skillWant: String,
    val partnerName: String,
    val schedule: String,
    val location: String,
    var status: OfferStatus = OfferStatus.MENUNGGU,
    val latitude: Double = 5.1802,
    val longitude: Double = 97.1437,
    val acceptedBy: String = ""
)
