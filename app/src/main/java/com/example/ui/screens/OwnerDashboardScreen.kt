package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditLogEntry
import com.example.data.FeedPost
import com.example.data.JobListing
import com.example.data.LocalVnStrings
import com.example.data.ModerationReport
import com.example.data.PortfolioProject
import com.example.data.PublicProfile
import com.example.data.TeamApplication
import com.example.data.UiState
import com.example.data.VerificationRequest
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.components.sortProfilesByRole
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnWhite
import com.example.util.rememberDataUrlImageBitmap

@Composable
fun OwnerDashboardScreen(
    isVerifiedOwner: Boolean,
    profilesState: UiState<List<PublicProfile>>,
    postsState: UiState<List<FeedPost>>,
    projectsState: UiState<List<PortfolioProject>>,
    jobsState: UiState<List<JobListing>>,
    teamAppsState: UiState<List<TeamApplication>>,
    verificationReqsState: UiState<List<VerificationRequest>>,
    reportsState: UiState<List<ModerationReport>>,
    auditLogsState: UiState<List<AuditLogEntry>>,
    onOpenProfile: (PublicProfile) -> Unit,
    onMessagePeer: (PublicProfile) -> Unit,
    onUpdateMemberRole: (targetUid: String, targetName: String, newLevel: String) -> Unit,
    onUpdateTeamApp: (id: String, applicantId: String, status: String, note: String) -> Unit,
    onReviewVerification: (id: String, applicantId: String, status: String, grantedLevel: String?, note: String) -> Unit,
    onResolveReport: (id: String, status: String) -> Unit
) {
    val strings = LocalVnStrings.current
    var tab by remember { mutableStateOf("roles") }

    val profiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val sortedProfiles = remember(profiles) { sortProfilesByRole(profiles) }
    val ownerProfile = remember(profiles) { profiles.firstOrNull { it.verificationLevel == "vn_owner" } }
    val teamRoster = remember(sortedProfiles) {
        sortedProfiles.filter { it.verificationLevel == "vn_admin" || it.verificationLevel == "vn_team" }
    }

    val postsCount = (postsState as? UiState.Success)?.data?.size ?: 0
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
                title = strings.ownerShowcaseTitle,
                subtitle = strings.ownerShowcaseSubtitle
            )
        }

        // Public Radiant Owner Hero Card (visible to EVERY signed-in member)
        item {
            OwnerHeroShowcaseCard(
                owner = ownerProfile,
                noOwnerYet = strings.noOwnerYet,
                viewProfileLabel = strings.viewProfile,
                messageLabel = strings.navMessages,
                onOpenProfile = { ownerProfile?.let(onOpenProfile) },
                onMessage = { ownerProfile?.let(onMessagePeer) }
            )
        }

        // Public Network Stats
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(strings.navDiscovery, "${profiles.size}", Modifier.weight(1f))
                KpiCard(strings.navFeed, "$postsCount", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Projects", "$projectsCount", Modifier.weight(1f))
                KpiCard("Open Jobs", "$jobsCount", Modifier.weight(1f))
            }
        }

        // Public Moderators & Team Roster
        item {
            VnSectionHeader(
                title = strings.teamRosterTitle,
                subtitle = "${teamRoster.size}"
            )
        }
        if (teamRoster.isEmpty()) {
            item {
                VnCard {
                    Text(
                        text = strings.emptyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = VnGray
                    )
                }
            }
        } else {
            items(teamRoster, key = { it.userId }) { member ->
                VnCard(modifier = Modifier.clickable { onOpenProfile(member) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VnAvatar(
                            name = member.fullName,
                            size = 48.dp,
                            avatarDataUrl = member.avatarDataUrl,
                            verificationLevel = member.verificationLevel
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.fullName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VnWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            VerificationBadge(level = member.verificationLevel, showLabel = true)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = member.specialization,
                                style = MaterialTheme.typography.bodySmall,
                                color = VnGray
                            )
                        }
                    }
                }
            }
        }

        // Owner-only Admin Controls Section (strictly locked to verified owner)
        item {
            Spacer(Modifier.height(6.dp))
            VnSectionHeader(
                title = strings.adminControlsTitle,
                subtitle = if (isVerifiedOwner) "Server-verified executive console" else strings.ownerAccessNotice
            )
        }

        if (!isVerifiedOwner) {
            item {
                VnCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = VnAmber)
                        Text(
                            text = strings.ownerAccessNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = VnGray
                        )
                    }
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(
                            "roles" to strings.rolesTab,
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
                "roles" -> {
                    item {
                        Text(
                            text = strings.roleManagementTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = VnWhite
                        )
                    }
                    items(sortedProfiles, key = { "role_${it.userId}" }) { member ->
                        VnCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VnAvatar(
                                    name = member.fullName,
                                    size = 42.dp,
                                    avatarDataUrl = member.avatarDataUrl,
                                    verificationLevel = member.verificationLevel
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.fullName, style = MaterialTheme.typography.titleSmall, color = VnWhite)
                                    Text("@${member.username}", style = MaterialTheme.typography.bodySmall, color = VnGray)
                                }
                                VerificationBadge(level = member.verificationLevel, showLabel = true)
                            }
                            if (member.verificationLevel != "vn_owner") {
                                Spacer(Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(
                                        listOf(
                                            "vn_admin" to strings.roleAdmin,
                                            "vn_team" to strings.roleWorker,
                                            "professional" to "Pro",
                                            "none" to strings.roleUser
                                        )
                                    ) { (levelKey, levelLabel) ->
                                        VnFilterChip(
                                            label = levelLabel,
                                            selected = member.verificationLevel == levelKey,
                                            onClick = { onUpdateMemberRole(member.userId, member.fullName, levelKey) }
                                        )
                                    }
                                }
                            }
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
}

@Composable
private fun OwnerHeroShowcaseCard(
    owner: PublicProfile?,
    noOwnerYet: String,
    viewProfileLabel: String,
    messageLabel: String,
    onOpenProfile: () -> Unit,
    onMessage: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "owner_hero_pulse")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val bannerBmp = rememberDataUrlImageBitmap(owner?.bannerDataUrl)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VnSurface,
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.linearGradient(
                listOf(VnAmber.copy(alpha = glowAlpha), VnRed.copy(alpha = glowAlpha), VnAmber.copy(alpha = 0.65f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 14.dp, shape = RoundedCornerShape(22.dp), ambientColor = VnRed, spotColor = VnAmber)
    ) {
        if (owner == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                VerificationBadge(level = "vn_owner", showLabel = true)
                Text(
                    text = noOwnerYet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VnGray
                )
            }
        } else {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                ) {
                    if (bannerBmp != null) {
                        Image(
                            bitmap = bannerBmp,
                            contentDescription = owner.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(VnRed.copy(alpha = 0.65f), VnAmber.copy(alpha = 0.35f), VnBlack)
                                    )
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, VnSurface)))
                    )
                }

                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VnAvatar(
                            name = owner.fullName,
                            size = 66.dp,
                            avatarDataUrl = owner.avatarDataUrl,
                            verificationLevel = "vn_owner"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = owner.fullName,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = VnWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            VerificationBadge(level = "vn_owner", showLabel = true)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = owner.specialization,
                                style = MaterialTheme.typography.labelLarge,
                                color = VnAmber
                            )
                        }
                    }

                    val description = owner.cvSummary.ifBlank { owner.headline.ifBlank { owner.bio } }
                    if (description.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VnWhite.copy(alpha = 0.9f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenProfile,
                            colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(viewProfileLabel, color = VnWhite)
                        }
                        OutlinedButton(
                            onClick = onMessage,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, VnAmber.copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(messageLabel, color = VnAmber)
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
