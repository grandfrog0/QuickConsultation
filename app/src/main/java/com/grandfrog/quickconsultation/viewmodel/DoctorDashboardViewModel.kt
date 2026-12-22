package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grandfrog.quickconsultation.data.repository.ChatRepository
import com.grandfrog.quickconsultation.data.repository.DoctorRepository
import com.grandfrog.quickconsultation.domain.model.ChatSummary
import com.grandfrog.quickconsultation.domain.model.Doctor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class DoctorDashboardViewModel : ViewModel() {
    private val doctorRepository = DoctorRepository()
    private val chatRepository = ChatRepository()

    private val _doctor = MutableStateFlow<Doctor?>(null)
    val doctor: StateFlow<Doctor?> = _doctor.asStateFlow()

    private val _chats = MutableStateFlow<List<ChatSummary>>(emptyList())
    val chats: StateFlow<List<ChatSummary>> = _chats.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var doctorId: String = ""
    private var doctorJob: Job? = null
    private var chatsJob: Job? = null

    fun bind(doctorId: String) {
        if (this.doctorId == doctorId) return
        this.doctorId = doctorId
        doctorJob?.cancel()
        chatsJob?.cancel()
        _doctor.value = null
        _chats.value = emptyList()
        _error.value = null
        doctorJob = viewModelScope.launch {
            doctorRepository.getDoctorFlow(doctorId)
                .catch { exception ->
                    _error.value = exception.localizedMessage ?: "Не удалось загрузить профиль врача"
                }
                .collect { doctor ->
                    _doctor.value = doctor
                }
        }
        chatsJob = viewModelScope.launch {
            chatRepository.getDoctorChatsFlow(doctorId)
                .catch { exception ->
                    _error.value = exception.localizedMessage ?: "Не удалось загрузить консультации"
                }
                .collect { chats ->
                    _chats.value = chats
                }
        }
        setOnline(true)
    }

    fun setOnline(isOnline: Boolean) {
        if (doctorId.isBlank()) return
        viewModelScope.launch {
            doctorRepository.setDoctorOnlineStatus(doctorId, isOnline)
                .onSuccess { _error.value = null }
                .onFailure { exception ->
                    _error.value = exception.localizedMessage ?: "Не удалось изменить статус"
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            if (doctorId.isNotBlank()) {
                runCatching { doctorRepository.setDoctorOnlineStatus(doctorId, false).getOrThrow() }
            }
            onLoggedOut()
        }
    }
}
