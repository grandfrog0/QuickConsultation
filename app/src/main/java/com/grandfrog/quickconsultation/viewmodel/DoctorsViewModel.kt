package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grandfrog.quickconsultation.data.repository.ChatRepository
import com.grandfrog.quickconsultation.data.repository.DoctorRepository
import com.grandfrog.quickconsultation.domain.model.Doctor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DoctorsViewModel : ViewModel() {
    private val doctorRepository = DoctorRepository()
    private val chatRepository = ChatRepository()

    val doctors: StateFlow<List<Doctor>> = doctorRepository.getDoctorsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            chatRepository.ensureSignedIn()
            doctorRepository.seedTestDoctorsIfEmpty()
        }
    }

    suspend fun getOrCreateChatId(doctorId: String): String {
        val patientId = chatRepository.ensureSignedIn()
        return "${doctorId}_${patientId}"
    }
}