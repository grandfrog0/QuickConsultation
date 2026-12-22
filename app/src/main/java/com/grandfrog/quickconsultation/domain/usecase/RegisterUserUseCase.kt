package com.grandfrog.quickconsultation.domain.usecase

import com.grandfrog.quickconsultation.data.repository.AuthRepository
import com.grandfrog.quickconsultation.data.repository.DoctorRepository
import com.grandfrog.quickconsultation.domain.model.UserProfile
import com.grandfrog.quickconsultation.domain.model.UserRole

class RegisterUserUseCase(
    private val authRepository: AuthRepository,
    private val doctorRepository: DoctorRepository
) {
    suspend fun execute(
        email: String,
        password: String,
        fullName: String,
        role: UserRole,
        specialty: String,
        experienceYears: Int,
        price: Double
    ): Result<UserProfile> {
        val registerResult = authRepository.register(
            email = email,
            password = password,
            fullName = fullName,
            role = role,
            specialty = specialty,
            experienceYears = experienceYears,
            price = price
        )
        val profile = registerResult.getOrElse { return Result.failure(it) }
        if (role == UserRole.DOCTOR) {
            val doctorResult = doctorRepository.createDoctorCard(profile)
            if (doctorResult.isFailure) {
                authRepository.deleteAccount(profile.uid)
                return Result.failure(doctorResult.exceptionOrNull() ?: IllegalStateException("Не удалось создать карточку врача"))
            }
        }
        return Result.success(profile)
    }
}
