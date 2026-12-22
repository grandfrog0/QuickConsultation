package com.grandfrog.quickconsultation.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.grandfrog.quickconsultation.data.utils.ChatIds
import com.grandfrog.quickconsultation.data.model.ChatSummaryDto
import com.grandfrog.quickconsultation.data.model.MessageDto
import com.grandfrog.quickconsultation.domain.model.ChatSummary
import com.grandfrog.quickconsultation.domain.model.Message
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun getMessagesFlow(chatId: String, currentUserId: String): Flow<List<Message>> = callbackFlow {
        val messagesCollection = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
        val listener = messagesCollection.addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }
            val messages = runCatching {
                snapshot?.documents?.mapNotNull { document ->
                    document.toObject(MessageDto::class.java)
                        ?.copy(id = document.id)
                        ?.toDomain(currentUserId)
                } ?: emptyList()
            }.getOrElse { error ->
                close(error)
                return@addSnapshotListener
            }
            trySend(messages)
        }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(chatId: String, text: String): Result<Unit> = runCatching {
        val currentUserId = auth.currentUser?.uid
            ?: throw IllegalStateException("Требуется авторизация")
        val (doctorId, patientId) = ChatIds.parse(chatId)
            ?: throw IllegalArgumentException("Некорректный идентификатор чата")
        if (currentUserId != doctorId && currentUserId != patientId) {
            throw IllegalStateException("Нет доступа к этому чату")
        }
        val chatRef = db.collection("chats").document(chatId)
        val newMessageRef = chatRef.collection("messages").document()
        val now = System.currentTimeMillis()
        val batch = db.batch()
        batch.set(
            newMessageRef,
            MessageDto(
                id = newMessageRef.id,
                senderId = currentUserId,
                text = text,
                timestamp = now
            )
        )
        batch.set(
            chatRef,
            ChatSummaryDto(
                chatId = chatId,
                doctorId = doctorId,
                patientId = patientId,
                lastMessage = text,
                updatedAt = now
            ),
            SetOptions.merge()
        )
        batch.commit().await()
    }

    fun getDoctorChatsFlow(doctorId: String): Flow<List<ChatSummary>> = callbackFlow {
        val listener = db.collection("chats")
            .whereEqualTo("doctorId", doctorId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val chats = runCatching {
                    snapshot?.documents?.mapNotNull { document ->
                        document.toObject(ChatSummaryDto::class.java)?.let { dto ->
                            dto.copy(chatId = dto.chatId.ifBlank { document.id }).toDomain()
                        }
                    }?.sortedByDescending { it.updatedAt } ?: emptyList()
                }.getOrElse { mappingError ->
                    close(mappingError)
                    return@addSnapshotListener
                }
                trySend(chats)
            }
        awaitClose { listener.remove() }
    }
}
