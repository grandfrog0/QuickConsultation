package com.grandfrog.quickconsultation.domain.model

data class UserProfile(
    val uid: String,
    val email: String,
    val fullName: String,
    val role: UserRole,
    val specialty: String,
    val experienceYears: Int,
    val price: Double
)
