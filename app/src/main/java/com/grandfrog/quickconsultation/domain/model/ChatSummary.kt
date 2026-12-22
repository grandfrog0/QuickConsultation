package com.grandfrog.quickconsultation.domain.model

data class ChatSummary(
    val chatId: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val lastMessage: String = "",
    val updatedAt: Long = 0L
)
