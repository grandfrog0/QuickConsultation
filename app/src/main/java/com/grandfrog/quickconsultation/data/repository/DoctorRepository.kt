package com.grandfrog.quickconsultation.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.grandfrog.quickconsultation.data.model.DoctorDto
import com.grandfrog.quickconsultation.domain.model.Doctor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class DoctorRepository {
    private val db = FirebaseFirestore.getInstance()
    private val doctorsCollection = db.collection("doctors")

    fun getDoctorsFlow(): Flow<List<Doctor>> = callbackFlow {
        var listener = doctorsCollection.addSnapshotListener { snapshots, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }
            val doctors = snapshots?.documents?.mapNotNull { doc ->
                doc.toObject(DoctorDto::class.java)?.copy(id = doc.id)?.toDomain()
            } ?: emptyList()

            trySend(doctors)
        }
        awaitClose { listener.remove() }
    }

    fun seedTestDoctorsIfEmpty() {
        doctorsCollection.limit(1).get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val testDoctors = listOf(
                    DoctorDto(
                        fullName = "Д-р Иванов Иван",
                        speciality = "Терапевт",
                        experienceYears = 8,
                        rating = 4.9,
                        isOnline = true,
                        price = 300.0
                    ),

                    DoctorDto(
                        fullName = "Д-р Кирилл Кузнецов",
                        speciality = "Психолог",
                        experienceYears = 9,
                        rating = 4.8,
                        isOnline = true,
                        price = 450.0
                    ),

                    DoctorDto(
                        fullName = "Д-р Александра Ревва",
                        speciality = "Дерматолог",
                        experienceYears = 6,
                        rating = 4.9,
                        isOnline = false,
                        price = 800.0
                    ),
                )

                testDoctors.forEach { doctorsCollection.add(it) }
            }
        }
    }
}