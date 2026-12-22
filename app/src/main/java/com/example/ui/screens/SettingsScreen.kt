package com.example.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.VnDirectoryData
import com.example.ui.components.VnCard
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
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
    val strings = LocalVnStrings.current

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.reducedMotionLabel, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                        Text("Minimize splash beam and transitions", style = MaterialTheme.typography.bodySmall, color = VnGray)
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
                Text("Security, Privacy & Eligibility", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Private account records (email, region) are strictly isolated from public profiles. Contractual engagements and commercial transactions are restricted to legally eligible users.",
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
