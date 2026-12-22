package com.grandfrog.quickconsultation.domain.model

data class Doctor(
    val id: String,
    val fullName: String,
    val speciality: String,
    val experienceYears: Int,
    val rating: Double,
    val isOnline: Boolean,
    val isBusy: Boolean,
    val price: Double
) {
    val isAvailable: Boolean
        get() = isOnline && !isBusy
}
