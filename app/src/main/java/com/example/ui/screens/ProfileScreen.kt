package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalVnStrings
import com.example.data.PublicProfile
import com.example.data.VnDirectoryData
import com.example.ui.components.AvailabilityPill
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnLogoMark
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite
import com.example.util.VnImageUtils
import com.example.util.VnShareCardGenerator
import com.example.util.rememberDataUrlImageBitmap
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: PublicProfile,
    isOwnProfile: Boolean,
    onUpdateProfile: (PublicProfile) -> Unit,
    onUpdateProfileMedia: (avatarDataUrl: String?, bannerDataUrl: String?, successMessage: String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onOpenRecruitment: () -> Unit,
    onOpenVerification: () -> Unit,
    onMessagePeer: (PublicProfile) -> Unit
) {
    val strings = LocalVnStrings.current
    val isArabic = strings.langCode == "ar"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showEdit by remember { mutableStateOf(false) }

    val profileUrl = "${VnDirectoryData.OFFICIAL_DOMAIN}/u/${profile.username}"
    val bannerBmp = rememberDataUrlImageBitmap(profile.bannerDataUrl)

    // Zero-permission Android Photo Picker launchers
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onStatusMessage(strings.updatingMedia)
            scope.launch {
                val compressed = VnImageUtils.compressUriToAvatarDataUrl(context, uri)
                if (compressed != null) {
                    onUpdateProfileMedia(compressed, null, strings.photoUpdated)
                } else {
                    onStatusMessage(strings.mediaTooLarge)
                }
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onStatusMessage(strings.updatingMedia)
            scope.launch {
                val compressed = VnImageUtils.compressUriToBannerDataUrl(context, uri)
                if (compressed != null) {
                    onUpdateProfileMedia(null, compressed, strings.bannerUpdated)
                } else {
                    onStatusMessage(strings.mediaTooLarge)
                }
            }
        }
    }

    fun triggerShareCard() {
        onStatusMessage(strings.shareCardCreating)
        scope.launch {
            VnShareCardGenerator.shareProfileCard(
                context = context,
                profile = profile,
                isArabic = isArabic
            ).onFailure { err ->
                onStatusMessage(err.localizedMessage ?: "Share failed")
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        // Cover + Identity Header
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VnSurface,
                border = BorderStroke(1.dp, VnBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        if (bannerBmp != null) {
                            Image(
                                bitmap = bannerBmp,
                                contentDescription = "Profile banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_vn_social_cover),
                                contentDescription = "Profile cover",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, VnSurface))
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            AvailabilityPill(status = profile.availability)
                        }
                        if (isOwnProfile) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = VnBlack.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, VnBorder),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clickable {
                                            bannerPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("change_banner_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Image,
                                            contentDescription = strings.changeBanner,
                                            tint = VnWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.changeBanner,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VnWhite
                                        )
                                    }
                                }
                                if (profile.bannerDataUrl.isNotBlank()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = VnBlack.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, VnBorder),
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clickable {
                                                onUpdateProfileMedia(null, "", strings.mediaRemoved)
                                            }
                                            .testTag("remove_banner_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = strings.removeImage,
                                                tint = VnRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(72.dp)) {
                                VnAvatar(
                                    name = profile.fullName,
                                    size = 70.dp,
                                    accentRing = true,
                                    avatarDataUrl = profile.avatarDataUrl,
                                    verificationLevel = profile.verificationLevel
                                )
                                if (isOwnProfile) {
                                    Surface(
                                        shape = CircleShape,
                                        color = VnRed,
                                        border = BorderStroke(1.5.dp, VnSurface),
                                        modifier = Modifier
                                            .size(28.dp)
                                            .align(Alignment.BottomEnd)
                                            .clickable {
                                                avatarPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("change_photo_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Outlined.AddAPhoto,
                                                contentDescription = strings.changePhoto,
                                                tint = VnWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.fullName,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VnWhite
                                )
                                Text(
                                    text = "@${profile.username} • ${profile.country}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VnGray
                                )
                                Spacer(Modifier.height(6.dp))
                                VerificationBadge(level = profile.verificationLevel, showLabel = true)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        if (profile.headline.isNotBlank()) {
                            Text(profile.headline, style = MaterialTheme.typography.titleMedium, color = VnRed)
                            Spacer(Modifier.height(6.dp))
                        }
                        if (profile.bio.isNotBlank()) {
                            Text(profile.bio, style = MaterialTheme.typography.bodyMedium, color = VnGray)
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isOwnProfile) {
                                Button(
                                    onClick = { showEdit = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("edit_profile_button")
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.editProfile, color = VnWhite)
                                }
                            } else {
                                Button(
                                    onClick = { onMessagePeer(profile) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(strings.navMessages, color = VnWhite)
                                }
                            }
                            OutlinedButton(
                                onClick = { triggerShareCard() },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, VnBorder),
                                modifier = Modifier.height(48.dp).testTag("share_profile_card_button")
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = strings.shareCardAction, tint = VnWhite)
                            }
                        }
                    }
                }
            }
        }

        // CV / Career Summary Card
        if (profile.cvSummary.isNotBlank() || isOwnProfile) {
            item {
                VnCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null, tint = VnRed)
                        Text(strings.cvSummaryLabel, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = profile.cvSummary.ifBlank { strings.cvSummaryPlaceholder },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (profile.cvSummary.isNotBlank()) VnWhite.copy(alpha = 0.9f) else VnGray
                    )
                }
            }
        }

        // Specializations & Skills
        item {
            VnCard {
                Text("Category & Specialization", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(6.dp))
                Text("${profile.category} — ${profile.specialization}", style = MaterialTheme.typography.bodyMedium, color = VnRed)
                Spacer(Modifier.height(12.dp))
                Text("Skills", style = MaterialTheme.typography.titleMedium, color = VnWhite)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profile.skills.forEach { skill ->
                        Surface(shape = RoundedCornerShape(8.dp), color = VnSurfaceElevated) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelLarge,
                                color = VnWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // VN Ad-Style Share Card (1200x630)
        item {
            VnCard(accentBorder = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VnLogoMark(size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.shareCardTitle, style = MaterialTheme.typography.titleMedium, color = VnWhite)
                    }
                    Text("1200×630 PNG", style = MaterialTheme.typography.labelSmall, color = VnRed)
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VnBlack,
                    border = BorderStroke(1.dp, VnBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { triggerShareCard() }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (bannerBmp != null) {
                            Image(
                                bitmap = bannerBmp,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize(),
                                alpha = 0.35f
                            )
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VnAvatar(
                                    name = profile.fullName,
                                    size = 46.dp,
                                    avatarDataUrl = profile.avatarDataUrl,
                                    verificationLevel = profile.verificationLevel
                                )
                                Column {
                                    Text(profile.fullName, style = MaterialTheme.typography.titleLarge, color = VnWhite)
                                    Text(profile.specialization, style = MaterialTheme.typography.bodySmall, color = VnRed)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            VerificationBadge(level = profile.verificationLevel, showLabel = true)
                            Spacer(Modifier.height(8.dp))
                            Text(profileUrl, style = MaterialTheme.typography.labelSmall, color = VnGray)
                            Spacer(Modifier.height(4.dp))
                            Text(strings.shareCardHint, style = MaterialTheme.typography.labelSmall, color = VnGray.copy(alpha = 0.8f))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { triggerShareCard() },
                    colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareCardAction, color = VnWhite)
                }
            }
        }

        if (isOwnProfile) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onOpenRecruitment,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VnRed.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = VnRed)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.navRecruitment, color = VnWhite, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenVerification,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VnBorder),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Icon(Icons.Outlined.Badge, contentDescription = null, tint = VnWhite)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.navVerification, color = VnWhite, maxLines = 1)
                    }
                }
            }
        }
    }

    if (showEdit) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                onUpdateProfile(updated)
                showEdit = false
            }
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: PublicProfile,
    onDismiss: () -> Unit,
    onSave: (PublicProfile) -> Unit
) {
    val strings = LocalVnStrings.current
    var fullName by remember { mutableStateOf(profile.fullName) }
    var username by remember { mutableStateOf(profile.username) }
    var headline by remember { mutableStateOf(profile.headline) }
    var bio by remember { mutableStateOf(profile.bio) }
    var cvSummary by remember { mutableStateOf(profile.cvSummary) }
    var category by remember { mutableStateOf(profile.category) }
    var specialization by remember { mutableStateOf(profile.specialization) }
    var skillsText by remember { mutableStateOf(profile.skills.joinToString(", ")) }
    var country by remember { mutableStateOf(profile.country) }
    var availability by remember { mutableStateOf(profile.availability) }

    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfile, color = VnWhite) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = cvSummary,
                    onValueChange = { cvSummary = it.take(1500) },
                    label = { Text(strings.cvSummaryLabel) },
                    placeholder = { Text(strings.cvSummaryPlaceholder) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VnDirectoryData.allCategoryNames) { c ->
                        VnFilterChip(label = c, selected = category == c, onClick = {
                            category = c
                            specialization = VnDirectoryData.categories[c]?.firstOrNull() ?: specialization
                        })
                    }
                }
                OutlinedTextField(value = specialization, onValueChange = { specialization = it }, label = { Text("Specialization") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skillsText, onValueChange = { skillsText = it }, label = { Text("Skills (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("available", "open_to_offers", "booked")) { av ->
                        VnFilterChip(label = av.replace('_', ' '), selected = availability == av, onClick = { availability = av })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val skills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSave(
                        profile.copy(
                            fullName = fullName,
                            username = username,
                            headline = headline,
                            bio = bio,
                            cvSummary = cvSummary,
                            category = category,
                            specialization = specialization,
                            skills = skills,
                            country = country,
                            availability = availability
                        )
                    )
                },
                enabled = fullName.trim().length >= 2 && username.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) { Text(strings.save, color = VnWhite) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) } }
    )
}
