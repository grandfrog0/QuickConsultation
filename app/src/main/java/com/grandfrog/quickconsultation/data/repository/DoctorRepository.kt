package com.grandfrog.quickconsultation.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.grandfrog.quickconsultation.data.model.DoctorDto
import com.grandfrog.quickconsultation.domain.model.Doctor
import com.grandfrog.quickconsultation.domain.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class DoctorRepository {
    private val db = FirebaseFirestore.getInstance()
    private val doctorsCollection = db.collection("doctors")

    fun getDoctorsFlow(): Flow<List<Doctor>> = callbackFlow {
        val listener = doctorsCollection.addSnapshotListener { snapshots, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }
            val doctors = runCatching {
                snapshots?.documents?.mapNotNull { document ->
                    document.toObject(DoctorDto::class.java)
                        ?.copy(id = document.id)
                        ?.toDomain()
                } ?: emptyList()
            }.getOrElse { error ->
                close(error)
                return@addSnapshotListener
            }
            trySend(doctors)
        }
        awaitClose { listener.remove() }
    }

    fun getDoctorFlow(doctorId: String): Flow<Doctor?> = callbackFlow {
        val listener = doctorsCollection.document(doctorId).addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }
            val doctor = runCatching {
                snapshot?.toObject(DoctorDto::class.java)
                    ?.copy(id = snapshot.id)
                    ?.toDomain()
            }.getOrElse { error ->
                close(error)
                return@addSnapshotListener
            }
            trySend(doctor)
        }
        awaitClose { listener.remove() }
    }

    suspend fun createDoctorCard(profile: UserProfile): Result<Unit> = runCatching {
        val doctorDto = DoctorDto(
            id = profile.uid,
            fullName = profile.fullName,
            speciality = profile.specialty.ifBlank { "Терапевт" },
            experienceYears = profile.experienceYears,
            rating = 5.0,
            online = false,
            busy = false,
            price = profile.price
        )
        doctorsCollection.document(profile.uid).set(doctorDto).await()
    }

    suspend fun setDoctorOnlineStatus(doctorId: String, isOnline: Boolean): Result<Unit> = runCatching {
        doctorsCollection.document(doctorId).update("online", isOnline).await()
    }
}
