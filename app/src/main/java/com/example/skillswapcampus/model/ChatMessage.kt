package com.example.skillswapcampus.model

data class ChatMessage(
    val id: String,
    val senderEmail: String,
    val partnerEmail: String,
    val message: String,
    val timestamp: Long,
    val skillTitle: String
)
