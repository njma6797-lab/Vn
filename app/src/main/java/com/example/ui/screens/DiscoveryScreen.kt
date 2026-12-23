package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.data.VnDirectoryData
import com.example.ui.components.AvailabilityPill
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.components.sortProfilesByRole
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite
import com.example.util.VnSearchUtils
import com.example.util.rememberDataUrlImageBitmap

private data class DirectoryRoleEntry(
    val category: String,
    val role: String
)

private val QUICK_SEARCH_ROLES = listOf(
    "Creative Director",
    "UI/UX Designer",
    "Performance Marketer",
    "Photographer",
    "Video Editor",
    "Brand Identity Designer"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoveryScreen(
    profilesState: UiState<List<PublicProfile>>,
    initialQuery: String = "",
    onProfileSelected: (PublicProfile) -> Unit,
    onMessagePeer: (PublicProfile) -> Unit
) {
    val strings = LocalVnStrings.current
    val isArabic = strings.langCode == "ar"
    var query by remember { mutableStateOf(initialQuery) }
    var selectedDiscipline by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) query = initialQuery
    }

    val allRoles = remember {
        VnDirectoryData.categories.flatMap { (cat, roles) ->
            roles.map { role -> DirectoryRoleEntry(category = cat, role = role) }
        }
    }

    val filteredRoles by remember(query, selectedCategory, selectedDiscipline) {
        derivedStateOf {
            allRoles.filter { entry ->
                val matchCat = selectedCategory == "All" ||
                    entry.category.equals(selectedCategory, ignoreCase = true)
                val matchDisc = VnSearchUtils.matchesDiscipline(selectedDiscipline, entry.role, entry.category)
                val matchQuery = VnSearchUtils.fuzzyMatches(query, entry.role, entry.category)
                matchCat && matchDisc && matchQuery
            }
        }
    }

    val profiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val filtered by remember(profiles, query, selectedCategory, selectedDiscipline) {
        derivedStateOf {
            val matches = profiles.filter { p ->
                val matchCat = selectedCategory == "All" ||
                    p.category.equals(selectedCategory, ignoreCase = true)
                val matchDisc = VnSearchUtils.matchesDiscipline(
                    selectedDiscipline,
                    p.category, p.specialization, p.headline, p.cvSummary, p.skills.joinToString(" ")
                )
                val matchQuery = VnSearchUtils.fuzzyMatches(
                    query,
                    p.fullName, p.username, p.specialization, p.category, p.country, p.cvSummary, p.headline, p.skills.joinToString(" ")
                )
                matchCat && matchDisc && matchQuery
            }
            sortProfilesByRole(matches)
        }
    }

    val hasActiveFilter = query.isNotBlank() || selectedCategory != "All" || selectedDiscipline != "All"

    // Compute live VN Skill Map distribution from actual loaded profiles
    val skillMap = remember(profiles) {
        VnDirectoryData.allCategoryNames.map { cat ->
            cat to profiles.count { it.category.equals(cat, ignoreCase = true) }
        }
    }
    val maxCount = (skillMap.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        // Real-time search filter bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) {
                                "ابحث فوراً عن تخصص أو دور إبداعي أو موهبة..."
                            } else {
                                "Search creative roles, specializations, skills..."
                            },
                            color = VnGray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search directory",
                            tint = VnRed
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = query.isNotBlank(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.testTag("discovery_clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isArabic) "مسح البحث" else "Clear search",
                                    tint = VnWhite
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VnRed,
                        unfocusedBorderColor = VnBorder,
                        focusedContainerColor = VnSurface,
                        unfocusedContainerColor = VnSurface,
                        cursorColor = VnRed,
                        focusedTextColor = VnWhite,
                        unfocusedTextColor = VnWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discovery_search_input")
                )

                // Live status & quick reset row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = VnRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isArabic) {
                                "${filteredRoles.size} من ${allRoles.size} تخصصاً • ${filtered.size} محترفاً"
                            } else {
                                "${filteredRoles.size}/${allRoles.size} roles • ${filtered.size} professionals"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = VnGray
                        )
                    }
                    if (hasActiveFilter) {
                        TextButton(
                            onClick = {
                                query = ""
                                selectedDiscipline = "All"
                                selectedCategory = "All"
                            },
                            modifier = Modifier.testTag("discovery_reset_filters_button")
                        ) {
                            Text(
                                text = if (isArabic) "إعادة ضبط" else "Reset",
                                color = VnRed,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Skill & Discipline filter bar (Motion Graphics, UI/UX, Direction, Copywriting)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VnSearchUtils.DISCIPLINE_FILTERS) { disc ->
                    VnFilterChip(
                        label = if (disc == "All") strings.all else disc,
                        selected = selectedDiscipline == disc,
                        onClick = { selectedDiscipline = disc },
                        modifier = Modifier.testTag("discovery_discipline_${disc.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                    )
                }
            }
        }

        // Category filter chips with real-time counts
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    VnFilterChip(
                        label = "${strings.all} (${allRoles.size})",
                        selected = selectedCategory == "All",
                        onClick = { selectedCategory = "All" }
                    )
                }
                items(VnDirectoryData.allCategoryNames) { cat ->
                    val count = VnDirectoryData.categories[cat]?.size ?: 0
                    VnFilterChip(
                        label = "$cat ($count)",
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        // Quick-tap popular creative role pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QUICK_SEARCH_ROLES) { role ->
                    val active = query.equals(role, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = if (active) VnRed.copy(alpha = 0.2f) else VnSurfaceElevated,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = if (active) VnRed else VnBorder,
                                shape = RoundedCornerShape(50.dp)
                            )
                            .clip(RoundedCornerShape(50.dp))
                            .clickable {
                                query = if (active) "" else role
                                selectedCategory = "All"
                            }
                            .testTag("quick_role_${role.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                    ) {
                        Text(
                            text = role,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) VnWhite else VnGray,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }

        // Instant Creative Roles & Specializations Directory
        item {
            VnCard {
                VnSectionHeader(
                    title = if (isArabic) "دليل التخصصات الإبداعية" else "Creative Roles Directory",
                    subtitle = if (isArabic) {
                        "اضغط على أي تخصص لتصفية المواهب فوراً"
                    } else {
                        "Tap any role to instantly filter matching professionals"
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (filteredRoles.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SearchOff,
                            contentDescription = null,
                            tint = VnRed,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = if (isArabic) "لا توجد تخصصات مطابقة لـ \"$query\"" else "No roles match \"$query\"",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = VnWhite
                        )
                        TextButton(onClick = {
                            query = ""
                            selectedCategory = "All"
                        }) {
                            Text(
                                text = if (isArabic) "عرض جميع التخصصات" else "Show all 34 specializations",
                                color = VnRed
                            )
                        }
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredRoles.forEach { entry ->
                            val isSelectedRole = query.equals(entry.role, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelectedRole) VnRed.copy(alpha = 0.2f) else VnSurfaceElevated,
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelectedRole) VnRed else VnBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        query = if (isSelectedRole) "" else entry.role
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = entry.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VnRed
                                    )
                                    Text(
                                        text = entry.role,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = VnWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // VN Skill Map
        item {
            VnCard {
                VnSectionHeader(
                    title = strings.skillMapTitle,
                    subtitle = if (isArabic) {
                        "توزيع الشبكة المباشر حسب التخصص"
                    } else {
                        "Live network distribution by specialization category"
                    }
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    skillMap.forEach { (category, count) ->
                        val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.06f, 1f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedCategory = if (selectedCategory == category) "All" else category
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(category, style = MaterialTheme.typography.bodySmall, color = VnWhite)
                                Text("$count", style = MaterialTheme.typography.labelMedium, color = VnGray)
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(VnSurfaceElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (category == selectedCategory) VnRed else VnRed.copy(alpha = 0.65f))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            VnSectionHeader(
                title = strings.talentMatchTitle,
                subtitle = if (isArabic) {
                    "${filtered.size} من المحترفين المبدعين المطابقين"
                } else {
                    "${filtered.size} matching creative professionals"
                }
            )
        }

        when (profilesState) {
            is UiState.Loading -> {
                item {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                        CircularProgressIndicator(color = VnRed)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    VnEmptyState(
                        icon = Icons.Filled.PersonSearch,
                        title = "Directory unavailable",
                        body = profilesState.message
                    )
                }
            }
            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        VnEmptyState(
                            icon = Icons.Filled.PersonSearch,
                            title = if (isArabic) "لا توجد ملفات مطابقة" else "No matching professionals",
                            body = if (isArabic) {
                                "جرّب مسح البحث أو اختيار فئة إبداعية أخرى."
                            } else {
                                "Try clearing your search or selecting another category."
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.userId }) { profile ->
                        val bannerBmp = rememberDataUrlImageBitmap(profile.bannerDataUrl)
                        VnCard(
                            modifier = Modifier.clickable { onProfileSelected(profile) }
                        ) {
                            if (bannerBmp != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    Image(
                                        bitmap = bannerBmp,
                                        contentDescription = profile.fullName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(Color.Transparent, VnSurface)))
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VnAvatar(
                                    name = profile.fullName,
                                    size = 50.dp,
                                    accentRing = profile.verificationLevel != "none",
                                    avatarDataUrl = profile.avatarDataUrl,
                                    verificationLevel = profile.verificationLevel
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.fullName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = VnWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    VerificationBadge(level = profile.verificationLevel, showLabel = true)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = profile.specialization,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VnRed
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = VnGray,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = profile.country,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VnGray
                                        )
                                    }
                                }
                                AvailabilityPill(status = profile.availability)
                            }

                            val excerpt = profile.cvSummary.ifBlank { profile.headline.ifBlank { profile.bio } }
                            if (excerpt.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = excerpt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VnGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profile.skills.take(5).forEach { skill ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = VnSurfaceElevated,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { query = skill }
                                    ) {
                                        Text(
                                            text = skill,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VnWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = VnRed,
                                    modifier = Modifier
                                        .clickable { onProfileSelected(profile) }
                                ) {
                                    Text(
                                        text = if (isArabic) "عرض الملف" else "View Profile",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VnWhite,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = VnSurfaceElevated,
                                    modifier = Modifier
                                        .clickable { onMessagePeer(profile) }
                                ) {
                                    Text(
                                        text = strings.navMessages,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VnWhite,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
