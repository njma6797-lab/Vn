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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.PublicProfile
import com.example.data.TeamApplication
import com.example.data.UiState
import com.example.data.VnDirectoryData
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

@Composable
fun RecruitmentScreen(
    profilesState: UiState<List<PublicProfile>>,
    applicationsState: UiState<List<TeamApplication>>,
    onSubmitApplication: (
        specialization: String,
        experienceYears: Int,
        skills: List<String>,
        portfolioUrl: String,
        message: String
    ) -> Unit
) {
    val strings = LocalVnStrings.current
    var activeTab by remember { mutableStateOf("apply") }
    var step by remember { mutableIntStateOf(1) }

    var selectedSpec by remember { mutableStateOf("Creative Director") }
    var expYearsText by remember { mutableStateOf("4") }
    var skillsText by remember { mutableStateOf("Brand Strategy, Campaigns") }
    var portfolioUrl by remember { mutableStateOf("https://vndigital.duckdns.org") }
    var message by remember { mutableStateOf("") }

    val myApps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val officialTeam = (profilesState as? UiState.Success)?.data
        .orEmpty()
        .filter { it.verificationLevel == "vn_team" || it.verificationLevel == "vn_owner" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.joinTeamTitle,
                subtitle = "Official 5-step VN Digital recruitment pipeline"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VnFilterChip(label = "Join Application", selected = activeTab == "apply", onClick = { activeTab = "apply" })
                VnFilterChip(label = strings.teamDirectoryTitle, selected = activeTab == "dir", onClick = { activeTab = "dir" })
            }
        }

        if (activeTab == "apply") {
            if (myApps.isNotEmpty()) {
                items(myApps, key = { it.id }) { app ->
                    val statusColor = when (app.status) {
                        "approved" -> VnEmerald
                        "rejected" -> VnRed
                        else -> VnAmber
                    }
                    VnCard(accentBorder = app.status == "submitted") {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(app.specialization, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Surface(shape = RoundedCornerShape(50.dp), color = statusColor.copy(alpha = 0.16f)) {
                                Text(
                                    app.status.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        if (app.status == "submitted" || app.status == "under_review") {
                            Text(strings.joinTeamReviewNotice, style = MaterialTheme.typography.bodySmall, color = VnAmber)
                        }
                        if (app.reviewNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Reviewer note: ${app.reviewNote}", style = MaterialTheme.typography.bodySmall, color = VnGray)
                        }
                    }
                }
            }

            item {
                VnCard {
                    Text("Step $step of 5", style = MaterialTheme.typography.labelLarge, color = VnRed)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { step / 5f },
                        color = VnRed,
                        trackColor = VnSurfaceElevated,
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                    Spacer(Modifier.height(14.dp))

                    when (step) {
                        1 -> {
                            Text("Choose Professional Specialization", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(VnDirectoryData.allSpecializations.take(18)) { spec ->
                                    VnFilterChip(label = spec, selected = selectedSpec == spec, onClick = { selectedSpec = spec })
                                }
                            }
                        }
                        2 -> {
                            Text("Experience & Core Skills", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = expYearsText,
                                onValueChange = { expYearsText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Years of experience") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = skillsText,
                                onValueChange = { skillsText = it },
                                label = { Text("Skills (comma-separated)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        3 -> {
                            Text("Portfolio Links / Samples", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = portfolioUrl,
                                onValueChange = { portfolioUrl = it },
                                label = { Text("Portfolio URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        4 -> {
                            Text("Application Message", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text("Tell the VN team why you'd like to join (min 10 chars)") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            Text("Review & Submit", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = VnWhite)
                            Spacer(Modifier.height(6.dp))
                            Text("Specialization: $selectedSpec", style = MaterialTheme.typography.bodyMedium, color = VnGray)
                            Text("Experience: ${expYearsText.ifBlank { "0" }} years", style = MaterialTheme.typography.bodyMedium, color = VnGray)
                            Text("Portfolio: $portfolioUrl", style = MaterialTheme.typography.bodyMedium, color = VnGray)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Approval is strictly reviewed by the VN Digital owner — roles are never assigned automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VnAmber
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        if (step > 1) {
                            OutlinedButton(
                                onClick = { step -= 1 },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Back", color = VnWhite) }
                        }
                        if (step < 5) {
                            Button(
                                onClick = { step += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Next", color = VnWhite) }
                        } else {
                            Button(
                                onClick = {
                                    val skills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    onSubmitApplication(
                                        selectedSpec,
                                        expYearsText.toIntOrNull() ?: 0,
                                        skills.ifEmpty { listOf(selectedSpec) },
                                        portfolioUrl,
                                        message.ifBlank { "Interested in joining the official VN Digital global team." }
                                    )
                                    step = 1
                                    message = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("submit_team_application_btn")
                            ) { Text(strings.submitApplication, color = VnWhite) }
                        }
                    }
                }
            }
        } else {
            if (officialTeam.isEmpty()) {
                item {
                    VnEmptyState(icon = Icons.Filled.Groups, title = "No verified team members yet", body = "Approved VN team members appear here.")
                }
            } else {
                items(officialTeam, key = { it.userId }) { member ->
                    VnCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VnAvatar(name = member.fullName, size = 48.dp, accentRing = true)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.fullName, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                                Text("${member.specialization} • ${member.country}", style = MaterialTheme.typography.bodySmall, color = VnGray)
                                Spacer(Modifier.height(4.dp))
                                VerificationBadge(level = member.verificationLevel, showLabel = true)
                            }
                        }
                    }
                }
            }
        }
    }
}
