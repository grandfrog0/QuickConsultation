package com.grandfrog.quickconsultation.data.model

import com.grandfrog.quickconsultation.domain.model.Doctor

data class DoctorDto (
    val id: String = "",
    val fullName: String = "",
    val speciality: String = "",
    val experienceYears: Int = 0,
    val rating: Double = 5.0,
    val isOnline: Boolean = false,
    val isBusy: Boolean = false,
    val price: Double = 0.0
) {
    fun toDomain() = Doctor(
        id = id,
        fullName = fullName,
        speciality = speciality,
        experienceYears = experienceYears,
        rating = rating,
        isAvailable = isOnline && !isBusy,
        price = price
    )
}