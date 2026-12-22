package com.grandfrog.quickconsultation.data.utils

object ChatIds {
    fun create(doctorId: String, patientId: String): String {
        require(doctorId.isNotBlank()) { "Не указан врач" }
        require(patientId.isNotBlank()) { "Не указан пациент" }
        return "${doctorId}_${patientId}"
    }

    fun parse(chatId: String): Pair<String, String>? {
        val parts = chatId.split("_")
        if (parts.size != 2) return null
        val doctorId = parts[0]
        val patientId = parts[1]
        if (doctorId.isBlank() || patientId.isBlank()) return null
        return doctorId to patientId
    }
}
