package com.grandfrog.quickconsultation.data.model

import com.grandfrog.quickconsultation.domain.model.UserProfile
import com.grandfrog.quickconsultation.domain.model.UserRole

data class UserProfileDto(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "PATIENT",
    val specialty: String = "",
    val experienceYears: Int = 0,
    val price: Double = 0.0
) {
    fun toDomain() = UserProfile(
        uid = uid,
        email = email,
        fullName = fullName,
        role = if (role.equals("DOCTOR", ignoreCase = true)) UserRole.DOCTOR else UserRole.PATIENT,
        specialty = specialty,
        experienceYears = experienceYears,
        price = price
    )
}
