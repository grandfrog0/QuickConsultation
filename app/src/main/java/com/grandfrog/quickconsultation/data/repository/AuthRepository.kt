package com.grandfrog.quickconsultation.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.grandfrog.quickconsultation.data.model.UserProfileDto
import com.grandfrog.quickconsultation.domain.model.UserProfile
import com.grandfrog.quickconsultation.domain.model.UserRole
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun logout() {
        auth.signOut()
    }

    suspend fun login(email: String, password: String): Result<UserProfile> = runCatching {
        val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val uid = authResult.user?.uid ?: throw IllegalStateException("Не удалось получить ID пользователя")
        try {
            val profile = getUserProfile(uid) ?: throw IllegalStateException("Профиль пользователя не найден")
            profile
        } catch (error: Throwable) {
            auth.signOut()
            throw error
        }
    }

    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        role: UserRole,
        specialty: String,
        experienceYears: Int,
        price: Double
    ): Result<UserProfile> = runCatching {
        val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = authResult.user ?: throw IllegalStateException("Не удалось создать аккаунт")
        val isDoctor = role == UserRole.DOCTOR
        val profileDto = UserProfileDto(
            uid = user.uid,
            email = email.trim(),
            fullName = fullName.trim(),
            role = role.name,
            specialty = if (isDoctor) specialty.trim() else "",
            experienceYears = if (isDoctor) experienceYears else 0,
            price = if (isDoctor) price else 0.0
        )
        try {
            db.collection("users").document(user.uid).set(profileDto).await()
        } catch (error: Throwable) {
            runCatching { user.delete().await() }
            throw error
        }
        profileDto.toDomain()
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val document = db.collection("users").document(uid).get().await()
        return document.toObject(UserProfileDto::class.java)?.toDomain()
    }

    suspend fun deleteAccount(uid: String) {
        runCatching { db.collection("users").document(uid).delete().await() }
        val currentUser = auth.currentUser
        if (currentUser != null && currentUser.uid == uid) {
            runCatching { currentUser.delete().await() }
        }
    }
}
