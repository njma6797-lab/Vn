package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.LocalVnStrings
import com.example.data.UiState
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onMarkRead: (String) -> Unit
) {
    val strings = LocalVnStrings.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.navNotifications,
                subtitle = "Messages, verification updates & team decisions"
            )
        }

        when (notificationsState) {
            is UiState.Loading -> item {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                    CircularProgressIndicator(color = VnRed)
                }
            }
            is UiState.Error -> item {
                VnEmptyState(icon = Icons.Outlined.NotificationsNone, title = "Error", body = notificationsState.message)
            }
            is UiState.Success -> {
                if (notificationsState.data.isEmpty()) {
                    item {
                        VnEmptyState(
                            icon = Icons.Outlined.NotificationsNone,
                            title = "All caught up",
                            body = "You have no new notifications right now."
                        )
                    }
                } else {
                    items(notificationsState.data, key = { it.id }) { notif ->
                        VnCard(
                            accentBorder = !notif.read,
                            modifier = Modifier.clickable {
                                if (!notif.read) onMarkRead(notif.id)
                            }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!notif.read) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(VnRed)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(notif.title, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                                    Text(notif.body, style = MaterialTheme.typography.bodySmall, color = VnGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
