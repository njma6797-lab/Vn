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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuditLogEntry
import com.example.data.JobListing
import com.example.data.LocalVnStrings
import com.example.data.ModerationReport
import com.example.data.PortfolioProject
import com.example.data.PublicProfile
import com.example.data.TeamApplication
import com.example.data.UiState
import com.example.data.VerificationRequest
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite

@Composable
fun OwnerDashboardScreen(
    isVerifiedOwner: Boolean,
    profilesState: UiState<List<PublicProfile>>,
    projectsState: UiState<List<PortfolioProject>>,
    jobsState: UiState<List<JobListing>>,
    teamAppsState: UiState<List<TeamApplication>>,
    verificationReqsState: UiState<List<VerificationRequest>>,
    reportsState: UiState<List<ModerationReport>>,
    auditLogsState: UiState<List<AuditLogEntry>>,
    onUpdateTeamApp: (id: String, applicantId: String, status: String, note: String) -> Unit,
    onReviewVerification: (id: String, applicantId: String, status: String, grantedLevel: String?, note: String) -> Unit,
    onResolveReport: (id: String, status: String) -> Unit
) {
    val strings = LocalVnStrings.current
    var tab by remember { mutableStateOf("overview") }

    if (!isVerifiedOwner) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VnBlack)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            VnEmptyState(
                icon = Icons.Filled.AdminPanelSettings,
                title = strings.ownerDashboardTitle,
                body = strings.ownerAccessNotice
            )
        }
        return
    }

    val profilesCount = (profilesState as? UiState.Success)?.data?.size ?: 0
    val teamCount = (profilesState as? UiState.Success)?.data?.count { it.verificationLevel == "vn_team" } ?: 0
    val projectsCount = (projectsState as? UiState.Success)?.data?.size ?: 0
    val jobsCount = (jobsState as? UiState.Success)?.data?.size ?: 0
    val teamApps = (teamAppsState as? UiState.Success)?.data.orEmpty()
    val verifReqs = (verificationReqsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        item {
            VnSectionHeader(
                title = strings.ownerDashboardTitle,
                subtitle = "Server-verified executive console"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    listOf(
                        "overview" to strings.overview,
                        "recruitment" to strings.recruitment,
                        "verification" to strings.verification,
                        "moderation" to strings.moderation,
                        "audit" to strings.auditLog
                    )
                ) { (k, label) ->
                    VnFilterChip(label = label, selected = tab == k, onClick = { tab = k })
                }
            }
        }

        when (tab) {
            "overview" -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiCard("Professionals", "$profilesCount", Modifier.weight(1f))
                        KpiCard("VN Team", "$teamCount", Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiCard("Projects", "$projectsCount", Modifier.weight(1f))
                        KpiCard("Open Jobs", "$jobsCount", Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiCard("Team Apps", "${teamApps.size}", Modifier.weight(1f))
                        KpiCard("Open Reports", "${reports.count { it.status == "open" }}", Modifier.weight(1f))
                    }
                }
            }
            "recruitment" -> {
                if (teamApps.isEmpty()) {
                    item { VnEmptyState(icon = Icons.Filled.AdminPanelSettings, title = "No team applications") }
                } else {
                    items(teamApps, key = { it.id }) { app ->
                        VnCard {
                            Text("${app.applicantName} • ${app.specialization}", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Text("Status: ${app.status} • ${app.experienceYears} yrs", style = MaterialTheme.typography.bodySmall, color = VnRed)
                            Spacer(Modifier.height(4.dp))
                            Text(app.message, style = MaterialTheme.typography.bodySmall, color = VnGray)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onUpdateTeamApp(app.id, app.applicantId, "approved", "Approved by VN Owner") },
                                    colors = ButtonDefaults.buttonColors(containerColor = VnEmerald)
                                ) { Text(strings.approve, color = VnBlack) }
                                OutlinedButton(
                                    onClick = { onUpdateTeamApp(app.id, app.applicantId, "interview_requested", "Interview requested") }
                                ) { Text(strings.interview, color = VnWhite) }
                                OutlinedButton(
                                    onClick = { onUpdateTeamApp(app.id, app.applicantId, "rejected", "Not selected at this time") }
                                ) { Text(strings.reject, color = VnRed) }
                            }
                        }
                    }
                }
            }
            "verification" -> {
                if (verifReqs.isEmpty()) {
                    item { VnEmptyState(icon = Icons.Filled.AdminPanelSettings, title = "No verification requests") }
                } else {
                    items(verifReqs, key = { it.id }) { req ->
                        VnCard {
                            Text("${req.applicantName} — ${req.requestedLevel}", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                            Text(req.evidenceSummary, style = MaterialTheme.typography.bodySmall, color = VnGray)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onReviewVerification(req.id, req.applicantId, "approved", req.requestedLevel, "Verified") },
                                    colors = ButtonDefaults.buttonColors(containerColor = VnEmerald)
                                ) { Text(strings.approve, color = VnBlack) }
                                OutlinedButton(
                                    onClick = { onReviewVerification(req.id, req.applicantId, "revoked", "none", "Revoked") }
                                ) { Text(strings.revoke, color = VnRed) }
                            }
                        }
                    }
                }
            }
            "moderation" -> {
                if (reports.isEmpty()) {
                    item { VnEmptyState(icon = Icons.Filled.AdminPanelSettings, title = "Moderation queue clear") }
                } else {
                    items(reports, key = { it.id }) { report ->
                        VnCard {
                            Text("${report.targetType.uppercase()} • ${report.status}", style = MaterialTheme.typography.titleSmall, color = VnRed)
                            Text(report.reason, style = MaterialTheme.typography.bodyMedium, color = VnWhite)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onResolveReport(report.id, "resolved") },
                                    colors = ButtonDefaults.buttonColors(containerColor = VnRed)
                                ) { Text("Resolve", color = VnWhite) }
                                OutlinedButton(onClick = { onResolveReport(report.id, "dismissed") }) {
                                    Text("Dismiss", color = VnGray)
                                }
                            }
                        }
                    }
                }
            }
            "audit" -> {
                if (auditLogs.isEmpty()) {
                    item { VnEmptyState(icon = Icons.Filled.AdminPanelSettings, title = "No audit records yet") }
                } else {
                    items(auditLogs, key = { it.id }) { log ->
                        VnCard {
                            Text(log.action, style = MaterialTheme.typography.titleSmall, color = VnWhite)
                            Text(log.summary, style = MaterialTheme.typography.bodySmall, color = VnGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    VnCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = VnGray)
        Spacer(Modifier.height(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = VnWhite
        )
    }
}
