package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalVnStrings
import com.example.data.PortfolioProject
import com.example.data.PublicProfile
import com.example.data.VnDirectoryData
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnBorderSubtle
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite
import com.example.util.VnSearchUtils

/**
 * Compact premium top navigation bar (per Spec 14: NO crowded bottom navigation bar).
 */
@Composable
fun VnTopBar(
    userName: String,
    unreadCount: Int,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    avatarDataUrl: String = "",
    verificationLevel: String = "none",
    profiles: List<PublicProfile> = emptyList(),
    projects: List<PortfolioProject> = emptyList(),
    onOpenProfilePeer: (PublicProfile) -> Unit = {},
    onOpenDirectoryQuery: (String) -> Unit = { onSearchClick() },
    onOpenPortfolioQuery: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalVnStrings.current
    val isArabic = strings.langCode == "ar"
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val matchedMembers = remember(profiles, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else profiles.filter { p ->
            VnSearchUtils.fuzzyMatches(
                searchQuery,
                p.fullName, p.username, p.specialization, p.category, p.headline, p.cvSummary, p.country, p.skills.joinToString(" ")
            )
        }.take(4)
    }

    val matchedTags = remember(profiles, projects, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else buildSet {
            addAll(VnDirectoryData.allSpecializations)
            profiles.forEach { addAll(it.skills) }
            projects.forEach { addAll(it.skills) }
        }.filter { VnSearchUtils.fuzzyMatches(searchQuery, it) }.take(6)
    }

    val matchedProjects = remember(projects, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else projects.filter { proj ->
            VnSearchUtils.fuzzyMatches(
                searchQuery,
                proj.title, proj.category, proj.description, proj.ownerName, proj.skills.joinToString(" "), proj.tools.joinToString(" ")
            )
        }.take(4)
    }

    Surface(
        color = VnBlack.copy(alpha = 0.96f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("top_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Open navigation menu",
                        tint = VnWhite
                    )
                }

                VnLogoMark(size = 30.dp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "VN",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = VnWhite
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "DIGITAL",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            ),
                            color = VnRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { searchOpen = !searchOpen },
                    modifier = Modifier.testTag("top_search_button")
                ) {
                    Icon(
                        imageVector = if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                        contentDescription = if (isArabic) "بحث شامل" else "Global search",
                        tint = if (searchOpen) VnRed else VnWhite
                    )
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("top_notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = VnWhite
                        )
                        if (unreadCount > 0) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(VnRed)
                            ) {
                                Text(
                                    text = unreadCount.coerceAtMost(9).toString(),
                                    color = VnWhite,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("top_profile_avatar")
                ) {
                    VnAvatar(
                        name = userName,
                        size = 32.dp,
                        accentRing = true,
                        avatarDataUrl = avatarDataUrl,
                        verificationLevel = verificationLevel
                    )
                }
            }

            if (searchOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (isArabic) "ابحث عن مبدعين، وسوم، أو مشاريع..." else "Search talent, tags, agency projects...",
                                color = VnGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = VnRed) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = VnGray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VnRed,
                            unfocusedBorderColor = VnBorder,
                            focusedContainerColor = VnSurface,
                            unfocusedContainerColor = VnSurface,
                            focusedTextColor = VnWhite,
                            unfocusedTextColor = VnWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_header_search_input")
                    )

                    if (searchQuery.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VnSurface,
                            border = BorderStroke(1.dp, VnBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (matchedMembers.isEmpty() && matchedTags.isEmpty() && matchedProjects.isEmpty()) {
                                    Text(
                                        text = if (isArabic) "لا توجد نتائج فورية لـ \"$searchQuery\"" else "No instant matches for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VnGray
                                    )
                                }
                                if (matchedMembers.isNotEmpty()) {
                                    Text(
                                        text = if (isArabic) "المبدعون" else "CREATIVE PROFESSIONALS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VnGray
                                    )
                                    matchedMembers.forEach { member ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    searchOpen = false
                                                    onOpenProfilePeer(member)
                                                }
                                                .padding(8.dp)
                                        ) {
                                            VnAvatar(
                                                name = member.fullName,
                                                size = 32.dp,
                                                avatarDataUrl = member.avatarDataUrl,
                                                verificationLevel = member.verificationLevel
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(member.fullName, style = MaterialTheme.typography.labelLarge, color = VnWhite)
                                                Text(member.specialization, style = MaterialTheme.typography.labelSmall, color = VnGray)
                                            }
                                            VerificationBadge(level = member.verificationLevel)
                                        }
                                    }
                                }
                                if (matchedTags.isNotEmpty()) {
                                    HorizontalDivider(color = VnBorderSubtle)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.Tag, contentDescription = null, tint = VnRed, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = if (isArabic) "التخصصات والوسوم" else "TAGS & DISCIPLINES",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VnGray
                                        )
                                    }
                                    matchedTags.forEach { tag ->
                                        Text(
                                            text = "# $tag",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = VnWhite,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    searchOpen = false
                                                    onOpenDirectoryQuery(tag)
                                                }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                if (matchedProjects.isNotEmpty()) {
                                    HorizontalDivider(color = VnBorderSubtle)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.Collections, contentDescription = null, tint = VnRed, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = if (isArabic) "مشاريع الوكالة" else "AGENCY PROJECTS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VnGray
                                        )
                                    }
                                    matchedProjects.forEach { proj ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    searchOpen = false
                                                    onOpenPortfolioQuery(proj.title)
                                                }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(proj.title, style = MaterialTheme.typography.labelLarge, color = VnWhite)
                                            Text("${proj.category} • ${proj.ownerName}", style = MaterialTheme.typography.labelSmall, color = VnGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(VnBorderSubtle)
            )
        }
    }
}

@Composable
fun VnCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VnSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (accentBorder) VnRed.copy(alpha = 0.45f) else VnBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun VnSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(VnRed)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = VnWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VnGray
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = VnSurfaceElevated,
                border = BorderStroke(1.dp, VnBorder),
                modifier = Modifier.clickable(onClick = onActionClick)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = VnWhite,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun VnFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = if (selected) VnRed else VnSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) VnRed else VnBorder),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) VnWhite else VnGray,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VnEmptyState(
    icon: ImageVector,
    title: String = LocalVnStrings.current.emptyTitle,
    body: String = LocalVnStrings.current.emptyBody,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(VnSurface, VnBlack))
            )
            .border(1.dp, VnBorderSubtle, RoundedCornerShape(18.dp))
            .padding(vertical = 36.dp, horizontal = 24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(VnRed.copy(alpha = 0.14f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = VnRed,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = VnWhite)
        Spacer(Modifier.height(4.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = VnGray)
    }
}
