package com.example.skillswapcampus.model

data class ChatConversation(
    val partnerEmail: String,
    val skillTitle: String,
    val lastMessage: String,
    val timestamp: Long,
    val roomId: String = ""
)
