package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.LocalVnStrings
import com.example.data.UiState
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

@Composable
fun MessagingScreen(
    currentUserId: String,
    conversationsState: UiState<List<Conversation>>,
    activeConversation: Conversation?,
    messagesState: UiState<List<ChatMessage>>,
    onSelectConversation: (Conversation?) -> Unit,
    onSendMessage: (String) -> Unit
) {
    val strings = LocalVnStrings.current

    if (activeConversation != null) {
        BackHandler { onSelectConversation(null) }
        var draft by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VnBlack)
        ) {
            Surface(color = VnSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(onClick = { onSelectConversation(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to inbox", tint = VnWhite)
                    }
                    VnAvatar(name = activeConversation.peerTitle, size = 36.dp, accentRing = true)
                    Spacer(Modifier.width(10.dp))
                    Text(activeConversation.peerTitle, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (messagesState) {
                    is UiState.Loading -> CircularProgressIndicator(color = VnRed, modifier = Modifier.align(Alignment.Center))
                    is UiState.Error -> Text(messagesState.message, color = VnRed, modifier = Modifier.align(Alignment.Center))
                    is UiState.Success -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(messagesState.data, key = { it.id }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                Row(
                                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isMine) 14.dp else 4.dp,
                                            bottomEnd = if (isMine) 4.dp else 14.dp
                                        ),
                                        color = if (isMine) VnRed else VnSurfaceElevated,
                                        modifier = Modifier.widthIn(max = 280.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                            if (!isMine) {
                                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = VnRed)
                                                Spacer(Modifier.height(2.dp))
                                            }
                                            Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = VnWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = VnSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(strings.sendMessageHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(draft)
                                draft = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = VnRed)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.navMessages,
                subtitle = "Private 1:1 creative collaboration threads"
            )
        }
        when (conversationsState) {
            is UiState.Loading -> item {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                    CircularProgressIndicator(color = VnRed)
                }
            }
            is UiState.Error -> item {
                VnEmptyState(icon = Icons.Outlined.Forum, title = "Inbox error", body = conversationsState.message)
            }
            is UiState.Success -> {
                if (conversationsState.data.isEmpty()) {
                    item {
                        VnEmptyState(
                            icon = Icons.Outlined.Forum,
                            title = "No messages yet",
                            body = strings.noMessages
                        )
                    }
                } else {
                    items(conversationsState.data, key = { it.id }) { conv ->
                        VnCard(modifier = Modifier.clickable { onSelectConversation(conv) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VnAvatar(name = conv.peerTitle, size = 44.dp, accentRing = true)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(conv.peerTitle, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                                    Text(conv.lastMessage, style = MaterialTheme.typography.bodySmall, color = VnGray, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
