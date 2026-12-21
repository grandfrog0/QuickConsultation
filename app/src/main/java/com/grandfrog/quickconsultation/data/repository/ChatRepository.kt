package com.grandfrog.quickconsultation.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.grandfrog.quickconsultation.data.model.MessageDto
import com.grandfrog.quickconsultation.domain.model.Message
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    suspend fun ensureSignedIn(): String {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            return currentUser.uid
        }
        val result = auth.signInAnonymously().await()
        return result.user?.uid ?: ""
    }

    fun getMessagesFlow(chatId: String): Flow<List<Message>> = callbackFlow {
        val currentUserId = auth.currentUser?.uid ?: ""

        val messagesCollection = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
        val listener = messagesCollection.addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                close(exception)
                return@addSnapshotListener
            }

            val messages = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(MessageDto::class.java)?.copy(id = doc.id)?.toDomain(currentUserId)
            } ?: emptyList()

            trySend(messages)
        }

        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(chatId: String, text: String) {
        val currentUserId = ensureSignedIn()

        val messagesRef = db.collection("chats").document(chatId)
            .collection("messages")
        val newDoc = messagesRef.document()

        val message = MessageDto(
            id = newDoc.id,
            senderId = currentUserId,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        newDoc.set(message).await()
    }
}