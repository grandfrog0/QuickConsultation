package com.grandfrog.quickconsultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grandfrog.quickconsultation.data.repository.ChatRepository
import com.grandfrog.quickconsultation.domain.model.Message
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val chatRepository = ChatRepository()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var messagesJob: Job? = null

    fun loadMessages(chatId: String) {
        messagesJob?.cancel()
        _messages.value = emptyList()
        _error.value = null
        val currentUserId = chatRepository.getCurrentUserId()
        if (currentUserId == null) {
            _error.value = "Требуется авторизация"
            return
        }
        messagesJob = viewModelScope.launch {
            chatRepository.getMessagesFlow(chatId, currentUserId)
                .catch { exception ->
                    _error.value = exception.localizedMessage ?: "Ошибка загрузки сообщений"
                }
                .collect { messages ->
                    _messages.value = messages
                }
        }
    }

    fun sendMessage(chatId: String, text: String) {
        val trimmedText = text.trim()
        if (trimmedText.isBlank()) return
        viewModelScope.launch {
            chatRepository.sendMessage(chatId, trimmedText)
                .onSuccess { _error.value = null }
                .onFailure { exception ->
                    _error.value = exception.localizedMessage ?: "Ошибка отправки сообщения"
                }
        }
    }
}
