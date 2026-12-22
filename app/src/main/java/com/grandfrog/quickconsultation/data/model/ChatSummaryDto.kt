package com.grandfrog.quickconsultation.data.model

import com.grandfrog.quickconsultation.domain.model.ChatSummary

data class ChatSummaryDto(
    val chatId: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val lastMessage: String = "",
    val updatedAt: Long = 0L
) {
    fun toDomain() = ChatSummary(
        chatId = chatId,
        doctorId = doctorId,
        patientId = patientId,
        lastMessage = lastMessage,
        updatedAt = updatedAt
    )
}
