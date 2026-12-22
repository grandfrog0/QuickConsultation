package com.grandfrog.quickconsultation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grandfrog.quickconsultation.domain.model.ChatSummary
import com.grandfrog.quickconsultation.viewmodel.DoctorDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    doctorId: String,
    doctorName: String,
    onOpenChat: (chatId: String, title: String) -> Unit,
    onLogout: () -> Unit,
    viewModel: DoctorDashboardViewModel = viewModel()
) {
    val doctor by viewModel.doctor.collectAsState()
    val chats by viewModel.chats.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(doctorId) {
        viewModel.bind(doctorId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Кабинет: ${doctor?.fullName ?: doctorName}") },
                actions = {
                    TextButton(
                        onClick = { viewModel.logout(onLogout) }
                    ) {
                        Text("Выйти", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val statusText = when {
                        doctor == null -> "Статус: Загрузка..."
                        doctor?.isAvailable == true -> "Статус: На линии (Свободен)"
                        doctor?.isOnline == true -> "Статус: На линии (Занят)"
                        else -> "Статус: Не в сети"
                    }
                    Text(
                        text = statusText,
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = doctor?.isOnline == true,
                        onCheckedChange = { isChecked ->
                            viewModel.setOnline(isChecked)
                        }
                    )
                }
            }

            error?.let { errorMessage ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Активные консультации (${chats.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (chats.isEmpty()) {
                Text("Пока нет обращений от пациентов", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chats, key = { it.chatId }) { chat ->
                        ChatItemCard(chat) {
                            onOpenChat(chat.chatId, "Пациент #${chat.patientId.take(5)}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatItemCard(chat: ChatSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Пациент #${chat.patientId.take(5)}", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Последнее: ${chat.lastMessage}", maxLines = 1)
        }
    }
}
