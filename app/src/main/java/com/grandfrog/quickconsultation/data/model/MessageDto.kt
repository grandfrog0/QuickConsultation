package com.grandfrog.quickconsultation.data.model

import com.grandfrog.quickconsultation.domain.model.Message

data class MessageDto (
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
) {
    fun toDomain(currentUserId: String) = Message(
        id = id,
        senderId = senderId,
        text = text,
        timestamp = timestamp,
        isFromMe = senderId == currentUserId
    )
}