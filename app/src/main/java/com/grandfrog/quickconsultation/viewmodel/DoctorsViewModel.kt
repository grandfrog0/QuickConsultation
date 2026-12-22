package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grandfrog.quickconsultation.data.utils.ChatIds
import com.grandfrog.quickconsultation.data.repository.AuthRepository
import com.grandfrog.quickconsultation.data.repository.DoctorRepository
import com.grandfrog.quickconsultation.domain.model.Doctor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DoctorsUiState(
    val doctors: List<Doctor> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class DoctorsViewModel : ViewModel() {
    private val doctorRepository = DoctorRepository()
    private val authRepository = AuthRepository()

    val uiState: StateFlow<DoctorsUiState> = doctorRepository.getDoctorsFlow()
        .map { doctors ->
            DoctorsUiState(doctors = doctors, isLoading = false)
        }
        .catch { exception ->
            emit(
                DoctorsUiState(
                    isLoading = false,
                    error = exception.localizedMessage ?: "Не удалось загрузить список врачей"
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DoctorsUiState()
        )

    fun createChatId(doctorId: String): String? {
        val patientId = authRepository.getCurrentUserId() ?: return null
        if (doctorId.isBlank() || patientId.isBlank()) return null
        return ChatIds.create(doctorId, patientId)
    }
}
