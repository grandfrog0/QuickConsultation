package com.grandfrog.quickconsultation.data.model

import com.grandfrog.quickconsultation.domain.model.Doctor

data class DoctorDto(
    val id: String = "",
    val fullName: String = "",
    val speciality: String = "",
    val experienceYears: Int = 0,
    val rating: Double = 5.0,
    val online: Boolean = false,
    val busy: Boolean = false,
    val price: Double = 0.0
) {
    fun toDomain() = Doctor(
        id = id,
        fullName = fullName,
        speciality = speciality,
        experienceYears = experienceYears,
        rating = rating,
        isOnline = online,
        isBusy = busy,
        price = price
    )
}
