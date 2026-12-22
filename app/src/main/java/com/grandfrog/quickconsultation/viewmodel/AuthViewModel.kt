package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grandfrog.quickconsultation.data.repository.AuthRepository
import com.grandfrog.quickconsultation.data.repository.DoctorRepository
import com.grandfrog.quickconsultation.domain.model.UserProfile
import com.grandfrog.quickconsultation.domain.model.UserRole
import com.grandfrog.quickconsultation.domain.usecase.RegisterUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedInUser: UserProfile? = null
)

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private val registerUserUseCase = RegisterUserUseCase(authRepository, DoctorRepository())

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        val currentUid = authRepository.getCurrentUserId()
        if (currentUid != null) {
            viewModelScope.launch {
                _uiState.value = AuthUiState(isLoading = true)
                val profileResult = runCatching { authRepository.getUserProfile(currentUid) }
                profileResult.onSuccess { profile ->
                    if (profile == null) {
                        authRepository.logout()
                        _uiState.value = AuthUiState()
                    } else {
                        _uiState.value = AuthUiState(loggedInUser = profile)
                    }
                }.onFailure { error ->
                    _uiState.value = AuthUiState(
                        error = error.localizedMessage ?: "Не удалось загрузить профиль"
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _uiState.value = _uiState.value.copy(error = "Введите корректный Email и пароль (от 6 символов)")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.login(email, password)
                .onSuccess { profile -> _uiState.value = AuthUiState(loggedInUser = profile) }
                .onFailure { error ->
                    _uiState.value = AuthUiState(error = error.localizedMessage ?: "Ошибка входа")
                }
        }
    }

    fun register(
        email: String,
        password: String,
        fullName: String,
        isDoctor: Boolean,
        specialty: String,
        experience: String,
        price: String
    ) {
        if (email.isBlank() || password.length < 6 || fullName.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Заполните имя, Email и пароль (минимум 6 символов)")
            return
        }
        val role = if (isDoctor) UserRole.DOCTOR else UserRole.PATIENT
        val experienceYears = if (isDoctor) experience.trim().toIntOrNull() else 0
        val priceValue = if (isDoctor) price.trim().toDoubleOrNull() else 0.0
        if (isDoctor) {
            if (specialty.isBlank()) {
                _uiState.value = _uiState.value.copy(error = "Укажите специальность врача")
                return
            }
            if (experienceYears == null || experienceYears < 0) {
                _uiState.value = _uiState.value.copy(error = "Укажите корректный стаж в годах")
                return
            }
            if (priceValue == null || priceValue < 0) {
                _uiState.value = _uiState.value.copy(error = "Укажите корректную цену консультации")
                return
            }
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            registerUserUseCase.execute(
                email = email,
                password = password,
                fullName = fullName,
                role = role,
                specialty = specialty,
                experienceYears = experienceYears ?: 0,
                price = priceValue ?: 0.0
            )
                .onSuccess { profile -> _uiState.value = AuthUiState(loggedInUser = profile) }
                .onFailure { error ->
                    _uiState.value = AuthUiState(error = error.localizedMessage ?: "Ошибка регистрации")
                }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState()
    }
}
