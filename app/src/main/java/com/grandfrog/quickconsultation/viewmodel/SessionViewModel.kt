package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import com.grandfrog.quickconsultation.data.repository.AuthRepository

class SessionViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    fun logout() {
        authRepository.logout()
    }
}

