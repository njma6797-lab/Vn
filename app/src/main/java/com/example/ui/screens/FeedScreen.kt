package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeedPost
import com.example.data.LocalVnStrings
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.components.resolveVnDrawable
import com.example.ui.components.sortProfilesByRole
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite
import com.example.util.VnShareCardGenerator
import com.example.util.rememberDataUrlImageBitmap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    profilesState: UiState<List<PublicProfile>>,
    postsState: UiState<List<FeedPost>>,
    commentsState: UiState<List<PostComment>>,
    likedPostIds: Set<String>,
    savedPostIds: Set<String>,
    onLikeToggle: (String) -> Unit,
    onSaveToggle: (String) -> Unit,
    onCreatePost: (postType: String, title: String, body: String, imageKey: String) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (String, String) -> Unit,
    onReportPost: (String, String) -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenProfile: (PublicProfile) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val strings = LocalVnStrings.current
    val isArabic = strings.langCode == "ar"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFilter by remember { mutableStateOf("all") }
    var showComposer by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<FeedPost?>(null) }
    var reportTargetId by remember { mutableStateOf<String?>(null) }

    val allProfiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val sortedProfiles = remember(allProfiles) { sortProfilesByRole(allProfiles) }
    val profileByUid = remember(allProfiles) { allProfiles.associateBy { it.userId } }

    val filters = listOf(
        "all" to strings.all,
        "case_study" to "Case Studies",
        "project" to "Projects",
        "achievement" to "Milestones",
        "job" to "Jobs"
    )

    Box(modifier = Modifier.fillMaxSize().background(VnBlack)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // VN Creative Spotlight Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenPortfolio)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vn_social_cover),
                        contentDescription = strings.spotlightTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(VnBlack.copy(alpha = 0.92f), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = VnRed
                        ) {
                            Text(
                                text = strings.spotlightTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = VnWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = VnWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.spotlightSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = VnGray
                        )
                    }
                }
            }

            // Featured Profiles & CVs Carousel (Owner -> Moderators -> Workers -> Users)
            if (sortedProfiles.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        VnSectionHeader(
                            title = strings.profilesSpotlightTitle,
                            subtitle = strings.profilesSpotlightSubtitle
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("feed_profiles_spotlight")
                        ) {
                            items(sortedProfiles.take(16), key = { it.userId }) { member ->
                                ProfileSpotlightCard(
                                    profile = member,
                                    viewLabel = strings.viewProfile,
                                    onClick = { onOpenProfile(member) }
                                )
                            }
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { (key, label) ->
                        VnFilterChip(
                            label = label,
                            selected = selectedFilter == key,
                            onClick = { selectedFilter = key },
                            modifier = Modifier.testTag("feed_filter_$key")
                        )
                    }
                }
            }

            item {
                VnSectionHeader(title = strings.navFeed)
            }

            when (postsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().padding(40.dp)
                        ) {
                            CircularProgressIndicator(color = VnRed)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        VnEmptyState(
                            icon = Icons.Filled.DynamicFeed,
                            title = "Could not load feed",
                            body = postsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = if (selectedFilter == "all") postsState.data
                    else postsState.data.filter { it.postType == selectedFilter }

                    if (filtered.isEmpty()) {
                        item { VnEmptyState(icon = Icons.Filled.DynamicFeed) }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            val authorProfile = profileByUid[post.authorId]
                            FeedPostCard(
                                post = post,
                                authorProfile = authorProfile,
                                liked = post.id in likedPostIds,
                                saved = post.id in savedPostIds,
                                onAuthorClick = { authorProfile?.let(onOpenProfile) },
                                onLike = { onLikeToggle(post.id) },
                                onSave = { onSaveToggle(post.id) },
                                onComment = {
                                    activeCommentPost = post
                                    onOpenComments(post.id)
                                },
                                onShare = {
                                    onStatusMessage(strings.shareCardCreating)
                                    scope.launch {
                                        VnShareCardGenerator.sharePostCard(
                                            context = context,
                                            post = post,
                                            authorAvatarDataUrl = authorProfile?.avatarDataUrl.orEmpty(),
                                            authorBannerDataUrl = authorProfile?.bannerDataUrl.orEmpty(),
                                            isArabic = isArabic
                                        ).onFailure { err ->
                                            onStatusMessage(err.localizedMessage ?: "Share failed")
                                        }
                                    }
                                },
                                onReport = { reportTargetId = post.id }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            containerColor = VnRed,
            contentColor = VnWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("feed_create_post_fab")
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = strings.createPost)
        }
    }

    if (showComposer) {
        CreatePostDialog(
            onDismiss = { showComposer = false },
            onPublish = { type, title, body, imageKey ->
                onCreatePost(type, title, body, imageKey)
                showComposer = false
            }
        )
    }

    activeCommentPost?.let { post ->
        CommentsBottomSheet(
            post = post,
            commentsState = commentsState,
            onDismiss = {
                activeCommentPost = null
                onOpenComments(null)
            },
            onSend = { text -> onAddComment(post.id, text) }
        )
    }

    reportTargetId?.let { targetId ->
        ReportDialog(
            onDismiss = { reportTargetId = null },
            onSubmit = { reason ->
                onReportPost(targetId, reason)
                reportTargetId = null
            }
        )
    }
}

@Composable
private fun ProfileSpotlightCard(
    profile: PublicProfile,
    viewLabel: String,
    onClick: () -> Unit
) {
    val bannerBmp = rememberDataUrlImageBitmap(profile.bannerDataUrl)
    val isOwner = profile.verificationLevel == "vn_owner"
    val isAdmin = profile.verificationLevel == "vn_admin"
    val borderColor = when {
        isOwner -> VnAmber.copy(alpha = 0.7f)
        isAdmin -> Color(0xFFCBD5E1).copy(alpha = 0.55f)
        else -> VnBorder
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VnSurface,
        border = BorderStroke(if (isOwner) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(236.dp)
            .clickable(onClick = onClick)
            .testTag("spotlight_profile_${profile.userId}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                if (bannerBmp != null) {
                    Image(
                        bitmap = bannerBmp,
                        contentDescription = profile.fullName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    when {
                                        isOwner -> listOf(VnRed.copy(alpha = 0.55f), VnAmber.copy(alpha = 0.35f), VnSurface)
                                        isAdmin -> listOf(Color(0xFF64748B).copy(alpha = 0.45f), VnSurface)
                                        else -> listOf(VnSurfaceElevated, VnSurface)
                                    }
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

            Column(
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VnAvatar(
                        name = profile.fullName,
                        size = 44.dp,
                        avatarDataUrl = profile.avatarDataUrl,
                        verificationLevel = profile.verificationLevel
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VnWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        VerificationBadge(level = profile.verificationLevel, showLabel = true)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = profile.specialization,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = VnRed,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                val excerpt = profile.cvSummary.ifBlank { profile.headline.ifBlank { profile.bio } }
                    .ifBlank { profile.country }
                Text(
                    text = excerpt,
                    style = MaterialTheme.typography.bodySmall,
                    color = VnGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$viewLabel →",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isOwner) VnAmber else VnWhite
                )
            }
        }
    }
}

@Composable
private fun FeedPostCard(
    post: FeedPost,
    authorProfile: PublicProfile?,
    liked: Boolean,
    saved: Boolean,
    onAuthorClick: () -> Unit,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit
) {
    val effectiveLevel = authorProfile?.verificationLevel ?: post.authorVerification
    VnCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAuthorClick)
        ) {
            VnAvatar(
                name = post.authorName,
                size = 42.dp,
                accentRing = effectiveLevel != "none",
                avatarDataUrl = authorProfile?.avatarDataUrl.orEmpty(),
                verificationLevel = effectiveLevel
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VnWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    VerificationBadge(level = effectiveLevel, showLabel = true)
                }
                Text(
                    text = "${post.authorHeadline.ifBlank { authorProfile?.specialization.orEmpty() }} • @${post.authorUsername}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VnGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = VnSurfaceElevated
            ) {
                Text(
                    text = post.postType.replace('_', ' ').uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = VnRed,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = post.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = VnWhite
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = post.body,
            style = MaterialTheme.typography.bodyMedium,
            color = VnGray
        )

        if (post.imageKey.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Image(
                painter = painterResource(id = resolveVnDrawable(post.imageKey)),
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onLike) {
                    Icon(
                        imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like post",
                        tint = if (liked) VnRed else VnGray
                    )
                }
                Text(text = post.likesCount.toString(), style = MaterialTheme.typography.labelMedium, color = VnGray)

                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onComment) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = VnGray
                    )
                }
                Text(text = post.commentsCount.toString(), style = MaterialTheme.typography.labelMedium, color = VnGray)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSave) {
                    Icon(
                        imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save post",
                        tint = if (saved) VnRed else VnGray
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share ad card",
                        tint = VnWhite
                    )
                }
                IconButton(onClick = onReport) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = "Report post",
                        tint = VnGray
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePostDialog(
    onDismiss: () -> Unit,
    onPublish: (type: String, title: String, body: String, imageKey: String) -> Unit
) {
    val strings = LocalVnStrings.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var postType by remember { mutableStateOf("update") }
    var imageKey by remember { mutableStateOf("") }

    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text(strings.createPost, color = VnWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("update", "project", "case_study", "achievement", "job")) { type ->
                        VnFilterChip(
                            label = type.replace('_', ' '),
                            selected = postType == type,
                            onClick = { postType = type }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Details or insight") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("" to "No Media", "branding" to "Branding", "campaign" to "Studio", "digital" to "3D")) { (k, label) ->
                        VnFilterChip(
                            label = label,
                            selected = imageKey == k,
                            onClick = { imageKey = k }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.trim().length >= 2 && body.trim().isNotEmpty()) onPublish(postType, title.trim(), body.trim(), imageKey) },
                enabled = title.trim().length >= 2 && body.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) {
                Text(strings.publish, color = VnWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    post: FeedPost,
    commentsState: UiState<List<PostComment>>,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    val strings = LocalVnStrings.current
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(strings.comment, style = MaterialTheme.typography.titleLarge, color = VnWhite)
            Text(post.title, style = MaterialTheme.typography.bodySmall, color = VnGray)
            Spacer(Modifier.height(12.dp))

            when (commentsState) {
                is UiState.Loading -> CircularProgressIndicator(color = VnRed)
                is UiState.Error -> Text(commentsState.message, color = VnRed)
                is UiState.Success -> {
                    if (commentsState.data.isEmpty()) {
                        Text("No comments yet. Start the discussion.", color = VnGray, style = MaterialTheme.typography.bodySmall)
                    } else {
                        commentsState.data.forEach { comment ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(comment.authorName, style = MaterialTheme.typography.labelLarge, color = VnWhite)
                                Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = VnGray)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Add a professional comment...") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VnRed)
                ) {
                    Text("Send", color = VnWhite)
                }
            }
        }
    }
}

@Composable
private fun ReportDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val strings = LocalVnStrings.current
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text(strings.report, color = VnWhite) },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for moderation review") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (reason.trim().length >= 4) onSubmit(reason) },
                enabled = reason.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) {
                Text("Submit", color = VnWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) }
        }
    )
}
