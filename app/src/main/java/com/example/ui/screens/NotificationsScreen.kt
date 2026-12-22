package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.LocalVnStrings
import com.example.data.UiState
import com.example.data.VnNotificationHelper
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onMarkRead: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalVnStrings.current
    val isArabic = strings.langCode == "ar"
    var permissionGranted by remember { mutableStateOf(VnNotificationHelper.hasPermission(context)) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        feedbackMessage = if (granted) {
            VnNotificationHelper.showAlert(
                context,
                "VN DIGITAL",
                if (isArabic) "تم تفعيل إشعارات الشبكة بنجاح." else "Network notifications are now active."
            )
            if (isArabic) "تم تفعيل الإشعارات بنجاح." else "Notifications enabled."
        } else {
            if (isArabic) "تم رفض الإذن — يمكنك تفعيله من إعدادات الهاتف." else "Permission denied — enable it in Android Settings."
        }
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
                title = strings.navNotifications,
                subtitle = if (isArabic) {
                    "الرسائل وتحديثات التوثيق وقرارات الفريق"
                } else {
                    "Messages, verification updates & team decisions"
                }
            )
        }

        item {
            VnCard(accentBorder = !permissionGranted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = if (permissionGranted) VnEmerald else VnRed
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (permissionGranted) {
                                if (isArabic) "الإشعارات الفورية مفعلة" else "Instant Alerts Enabled"
                            } else {
                                if (isArabic) "تفعيل إشعارات VN Digital" else "Enable VN Digital Alerts"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = VnWhite
                        )
                        Text(
                            text = feedbackMessage ?: if (isArabic) {
                                "استلم تنبيهات الرسائل والوظائف وطلبات التوثيق فور وصولها."
                            } else {
                                "Receive real-time alerts for messages, jobs, and verification updates."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = VnGray
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("enable_notifications_button")
                        ) {
                            Text(if (isArabic) "تفعيل الإشعارات" else "Allow Notifications", color = VnWhite)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val sent = VnNotificationHelper.showAlert(
                                    context,
                                    "VN DIGITAL",
                                    if (isArabic) "إشعار تجريبي: نظام التنبيهات يعمل بنجاح." else "Test alert: VN Digital notifications are working."
                                )
                                feedbackMessage = if (sent) {
                                    if (isArabic) "تم إرسال إشعار تجريبي." else "Test alert sent."
                                } else {
                                    if (isArabic) "الإشعارات معطلة في إعدادات النظام." else "Notifications disabled in system settings."
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("test_notification_button")
                        ) {
                            Text(if (isArabic) "إشعار تجريبي" else "Send Test Alert", color = VnWhite)
                        }
                    }
                }
            }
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
                            title = if (isArabic) "كل شيء محدّث" else "All caught up",
                            body = if (isArabic) "لا توجد إشعارات جديدة حالياً." else "You have no new notifications right now."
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
