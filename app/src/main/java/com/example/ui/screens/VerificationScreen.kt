package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.LocalVnStrings
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.data.VerificationRequest
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnCard
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite

@Composable
fun VerificationScreen(
    currentProfile: PublicProfile,
    requestsState: UiState<List<VerificationRequest>>,
    onSubmitRequest: (level: String, evidence: String, portfolioUrl: String) -> Unit
) {
    val strings = LocalVnStrings.current
    var level by remember { mutableStateOf("professional") }
    var evidence by remember { mutableStateOf("") }
    var portfolioUrl by remember { mutableStateOf("https://vndigital.duckdns.org/u/${currentProfile.username}") }

    val requests = (requestsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.verificationTitle,
                subtitle = "Earned through auditable owner verification — never self-assigned"
            )
        }

        item {
            VnCard {
                Text("Verification Tiers", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VerificationBadge("identity", showLabel = true)
                    VerificationBadge("professional", showLabel = true)
                    VerificationBadge("vn_team", showLabel = true)
                    VerificationBadge("vn_owner", showLabel = true)
                }
            }
        }

        item {
            VnCard {
                Text("Request Verification", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("identity" to "Identity", "professional" to "Professional")) { (k, label) ->
                        VnFilterChip(label = label, selected = level == k, onClick = { level = k })
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = evidence,
                    onValueChange = { evidence = it },
                    label = { Text("Evidence & career highlights") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = portfolioUrl,
                    onValueChange = { portfolioUrl = it },
                    label = { Text("Portfolio / Reference URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSubmitRequest(level, evidence, portfolioUrl)
                        evidence = ""
                    },
                    enabled = evidence.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(strings.submitApplication, color = VnWhite)
                }
            }
        }

        if (requests.isNotEmpty()) {
            item { Text("My Verification History", style = MaterialTheme.typography.titleMedium, color = VnWhite) }
            items(requests, key = { it.id }) { req ->
                val color = when (req.status) {
                    "approved" -> VnEmerald
                    "rejected", "revoked" -> VnRed
                    else -> VnAmber
                }
                VnCard {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(req.requestedLevel.uppercase(), style = MaterialTheme.typography.titleSmall, color = VnWhite)
                        Surface(shape = RoundedCornerShape(50.dp), color = color.copy(alpha = 0.16f)) {
                            Text(
                                req.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(req.evidenceSummary, style = MaterialTheme.typography.bodySmall, color = VnGray)
                }
            }
        }
    }
}
