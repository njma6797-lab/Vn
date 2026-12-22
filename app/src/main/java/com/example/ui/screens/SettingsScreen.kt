package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.VnDirectoryData
import com.example.data.VnNotificationHelper
import com.example.ui.components.VnCard
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite

@Composable
fun SettingsScreen(
    language: String,
    reducedMotion: Boolean,
    isRemoteBacked: Boolean,
    isVerifiedOwner: Boolean,
    onLanguageChange: (String) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onOpenOwnerCenter: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalVnStrings.current
    val isArabic = language == "ar"
    var notificationsEnabled by remember { mutableStateOf(VnNotificationHelper.hasPermission(context)) }
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        if (granted) {
            VnNotificationHelper.showAlert(
                context,
                "VN DIGITAL",
                if (isArabic) "تم تفعيل إشعارات التطبيق بنجاح." else "App notifications are now active."
            )
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.navSettings,
                subtitle = "${strings.brandName} • ${VnDirectoryData.OFFICIAL_DOMAIN}"
            )
        }

        item {
            VnCard {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    VnFilterChip(
                        label = "English (LTR)",
                        selected = language == "en",
                        onClick = { onLanguageChange("en") },
                        modifier = Modifier.testTag("settings_lang_en")
                    )
                    VnFilterChip(
                        label = "العربية (RTL)",
                        selected = language == "ar",
                        onClick = { onLanguageChange("ar") },
                        modifier = Modifier.testTag("settings_lang_ar")
                    )
                }
            }
        }

        item {
            VnCard {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = if (notificationsEnabled) VnEmerald else VnRed
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "إشعارات التطبيق الفورية" else "Push Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                color = VnWhite
                            )
                            Text(
                                text = if (notificationsEnabled) {
                                    if (isArabic) "مفعّلة للرسائل والتحديثات" else "Enabled for messages & updates"
                                } else {
                                    if (isArabic) "اضغط لتفعيل الإشعارات" else "Tap to enable alerts"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = VnGray
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (!notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                VnNotificationHelper.showAlert(
                                    context,
                                    "VN DIGITAL",
                                    if (isArabic) "إشعار تجريبي من تطبيق VN Digital." else "Test alert from VN Digital app."
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("settings_notifications_button")
                    ) {
                        Text(
                            text = if (notificationsEnabled) {
                                if (isArabic) "اختبار" else "Test"
                            } else {
                                if (isArabic) "تفعيل" else "Enable"
                            },
                            color = VnWhite
                        )
                    }
                }
            }
        }

        item {
            VnCard {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.reducedMotionLabel, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                        Text(
                            text = if (isArabic) "تقليل حركة البداية والانتقالات" else "Minimize splash beam and transitions",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnGray
                        )
                    }
                    Switch(
                        checked = reducedMotion,
                        onCheckedChange = onReducedMotionChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = VnRed)
                    )
                }
            }
        }

        item {
            VnCard(accentBorder = !isRemoteBacked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isRemoteBacked) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = if (isRemoteBacked) VnEmerald else VnRed
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isRemoteBacked) strings.firebaseConnectedLabel else strings.firebaseNotConfiguredBanner,
                            style = MaterialTheme.typography.titleSmall,
                            color = VnWhite
                        )
                        Text(
                            text = "Owner verification email: ${VnDirectoryData.OWNER_EMAIL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VnGray
                        )
                    }
                }
            }
        }

        // About VN Digital (Information section mirroring the Web App Settings → About)
        item {
            VnCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = VnRed)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "حول منصة VN Digital" else "About VN Digital",
                        style = MaterialTheme.typography.titleMedium,
                        color = VnWhite
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isArabic) {
                        "الشبكة العالمية للمحترفين المبدعين — تجمع 5 مجالات رئيسية و34 تخصصاً دقيقاً، معارض الأعمال، اكتشاف المواهب، التوظيف الرسمي (5 خطوات)، و4 مستويات توثيق محمية."
                    } else {
                        "The Global Network for Creative Professionals — uniting 5 creative pillars, 34 specializations, portfolios, talent discovery, 5-step team recruitment, and 4 server-verified trust tiers."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = VnGray
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Web: ${VnDirectoryData.OFFICIAL_DOMAIN}\nOwner: ${VnDirectoryData.OWNER_EMAIL}\nSlogan: CREATE. CONNECT. INSPIRE.",
                    style = MaterialTheme.typography.labelSmall,
                    color = VnWhite
                )
            }
        }

        if (isVerifiedOwner) {
            item {
                OutlinedButton(
                    onClick = onOpenOwnerCenter,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, VnRed),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(strings.navOwnerCenter, color = VnRed)
                }
            }
        }

        item {
            VnCard {
                Text(
                    text = if (isArabic) "الأمان والخصوصية والأهلية" else "Security, Privacy & Eligibility",
                    style = MaterialTheme.typography.titleMedium,
                    color = VnWhite
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isArabic) {
                        "تُعزل بيانات الحساب الخاصة تماماً عن الملفات العامة، وتقتصر التعاقدات والمعاملات على المستخدمين المؤهلين قانونياً."
                    } else {
                        "Private account records (email, region) are strictly isolated from public profiles. Contractual engagements and commercial transactions are restricted to legally eligible users."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = VnGray
                )
            }
        }

        item {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("settings_sign_out")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut, color = VnWhite)
            }
        }
    }
}
