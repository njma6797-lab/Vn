package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.LocalVnStrings
import com.example.data.UiState
import com.example.ui.components.VerificationBadge
import com.example.ui.components.VnAvatar
import com.example.ui.components.VnLogoMark
import com.example.ui.components.VnTopBar
import com.example.ui.screens.DiscoveryScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.MessagingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecruitmentScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VerificationScreen
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnWhite
import kotlinx.coroutines.launch

@Composable
fun VnAppShell(
    viewModel: VnViewModel,
    onSignOut: () -> Unit
) {
    val strings = LocalVnStrings.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: VnRoutes.FEED
    var directoryQuery by remember { mutableStateOf("") }
    var portfolioQuery by remember { mutableStateOf("") }

    val profile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val peerProfile by viewModel.selectedProfilePeer.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val reducedMotion by viewModel.reducedMotion.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val savedPostIds by viewModel.savedPostIds.collectAsStateWithLifecycle()

    val profilesState by viewModel.profilesState.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val commentsState by viewModel.activeCommentsState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val jobsState by viewModel.jobsState.collectAsStateWithLifecycle()
    val myJobAppsState by viewModel.myJobApplicationsState.collectAsStateWithLifecycle()
    val teamAppsState by viewModel.teamApplicationsState.collectAsStateWithLifecycle()
    val verificationReqsState by viewModel.verificationRequestsState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConversation by viewModel.activeConversation.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    fun navigateTo(route: String) {
        scope.launch { drawerState.close() }
        if (route == VnRoutes.PROFILE) {
            viewModel.selectProfilePeer(null)
        }
        if (currentRoute != route) {
            navController.navigate(route) {
                launchSingleTop = true
                restoreState = true
                popUpTo(VnRoutes.FEED) { saveState = true }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = VnSurface,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VnLogoMark(size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "VN DIGITAL",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 1.6.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VnWhite
                            )
                            Text(
                                text = strings.slogan,
                                style = MaterialTheme.typography.labelSmall,
                                color = VnRed
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(VnBlack)
                            .clickable { navigateTo(VnRoutes.PROFILE) }
                            .padding(12.dp)
                    ) {
                        VnAvatar(
                            name = profile.fullName,
                            size = 44.dp,
                            accentRing = true,
                            avatarDataUrl = profile.avatarDataUrl,
                            verificationLevel = profile.verificationLevel
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.fullName, style = MaterialTheme.typography.titleSmall, color = VnWhite)
                            Text("@${profile.username}", style = MaterialTheme.typography.labelSmall, color = VnGray)
                            VerificationBadge(level = profile.verificationLevel, showLabel = true)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = VnBorder)
                    Spacer(Modifier.height(10.dp))

                    DrawerItem(Icons.Outlined.DynamicFeed, strings.navFeed, currentRoute == VnRoutes.FEED) {
                        navigateTo(VnRoutes.FEED)
                    }
                    DrawerItem(Icons.Outlined.Explore, strings.navDiscovery, currentRoute == VnRoutes.DISCOVERY) {
                        navigateTo(VnRoutes.DISCOVERY)
                    }
                    DrawerItem(Icons.Outlined.Collections, strings.navPortfolio, currentRoute == VnRoutes.PORTFOLIO) {
                        navigateTo(VnRoutes.PORTFOLIO)
                    }
                    DrawerItem(Icons.Outlined.WorkOutline, strings.navJobs, currentRoute == VnRoutes.JOBS) {
                        navigateTo(VnRoutes.JOBS)
                    }
                    DrawerItem(Icons.Outlined.Forum, strings.navMessages, currentRoute == VnRoutes.MESSAGES) {
                        navigateTo(VnRoutes.MESSAGES)
                    }
                    DrawerItem(Icons.Outlined.Notifications, strings.navNotifications, currentRoute == VnRoutes.NOTIFICATIONS) {
                        navigateTo(VnRoutes.NOTIFICATIONS)
                    }
                    DrawerItem(Icons.Outlined.Person, strings.navProfile, currentRoute == VnRoutes.PROFILE) {
                        navigateTo(VnRoutes.PROFILE)
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = VnBorder)
                    Spacer(Modifier.height(8.dp))

                    DrawerItem(Icons.Outlined.GroupAdd, strings.navRecruitment, currentRoute == VnRoutes.RECRUITMENT) {
                        navigateTo(VnRoutes.RECRUITMENT)
                    }
                    DrawerItem(Icons.Outlined.Badge, strings.navVerification, currentRoute == VnRoutes.VERIFICATION) {
                        navigateTo(VnRoutes.VERIFICATION)
                    }
                    DrawerItem(Icons.Outlined.Settings, strings.navSettings, currentRoute == VnRoutes.SETTINGS) {
                        navigateTo(VnRoutes.SETTINGS)
                    }
                    DrawerItem(
                        Icons.Outlined.AdminPanelSettings,
                        strings.navOwnerCenter,
                        currentRoute == VnRoutes.OWNER_CENTER,
                        accent = true
                    ) {
                        navigateTo(VnRoutes.OWNER_CENTER)
                    }

                    Spacer(Modifier.height(18.dp))
                    DrawerItem(Icons.AutoMirrored.Filled.Logout, strings.signOut, false) {
                        scope.launch { drawerState.close() }
                        onSignOut()
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = VnBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        containerColor = VnSurface,
                        contentColor = VnWhite,
                        snackbarData = data
                    )
                }
            },
            topBar = {
                Column {
                    VnTopBar(
                        userName = profile.fullName,
                        unreadCount = unreadCount,
                        avatarDataUrl = profile.avatarDataUrl,
                        verificationLevel = profile.verificationLevel,
                        profiles = (profilesState as? UiState.Success)?.data.orEmpty(),
                        projects = (projectsState as? UiState.Success)?.data.orEmpty(),
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onSearchClick = { navigateTo(VnRoutes.DISCOVERY) },
                        onNotificationsClick = { navigateTo(VnRoutes.NOTIFICATIONS) },
                        onProfileClick = { navigateTo(VnRoutes.PROFILE) },
                        onOpenProfilePeer = { peer ->
                            viewModel.selectProfilePeer(peer)
                            navController.navigate(VnRoutes.PROFILE)
                        },
                        onOpenDirectoryQuery = { q ->
                            directoryQuery = q
                            navigateTo(VnRoutes.DISCOVERY)
                        },
                        onOpenPortfolioQuery = { q ->
                            portfolioQuery = q
                            navigateTo(VnRoutes.PORTFOLIO)
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = VnRoutes.FEED,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(VnRoutes.FEED) {
                    FeedScreen(
                        profilesState = profilesState,
                        postsState = postsState,
                        commentsState = commentsState,
                        likedPostIds = likedPostIds,
                        savedPostIds = savedPostIds,
                        onLikeToggle = viewModel::toggleLikePost,
                        onSaveToggle = viewModel::toggleSavedPost,
                        onCreatePost = viewModel::createPost,
                        onOpenComments = viewModel::setActiveCommentPost,
                        onAddComment = viewModel::addComment,
                        onReportPost = { id, reason -> viewModel.submitReport("post", id, reason) },
                        onOpenPortfolio = { navigateTo(VnRoutes.PORTFOLIO) },
                        onOpenProfile = { peer ->
                            viewModel.selectProfilePeer(peer)
                            navController.navigate(VnRoutes.PROFILE)
                        },
                        onStatusMessage = viewModel::showMessage
                    )
                }
                composable(VnRoutes.DISCOVERY) {
                    DiscoveryScreen(
                        profilesState = profilesState,
                        initialQuery = directoryQuery,
                        onProfileSelected = { peer ->
                            viewModel.selectProfilePeer(peer)
                            navController.navigate(VnRoutes.PROFILE)
                        },
                        onMessagePeer = { peer ->
                            viewModel.startConversation(peer) { navigateTo(VnRoutes.MESSAGES) }
                        }
                    )
                }
                composable(VnRoutes.PORTFOLIO) {
                    PortfolioScreen(
                        currentUserId = viewModel.user.uid,
                        projectsState = projectsState,
                        initialQuery = portfolioQuery,
                        onCreateProject = viewModel::createProject,
                        onDeleteProject = viewModel::deleteProject
                    )
                }
                composable(VnRoutes.JOBS) {
                    JobsScreen(
                        jobsState = jobsState,
                        myApplicationsState = myJobAppsState,
                        onCreateJob = viewModel::createJob,
                        onApply = viewModel::applyToJob,
                        onWithdraw = viewModel::withdrawJobApplication
                    )
                }
                composable(VnRoutes.MESSAGES) {
                    MessagingScreen(
                        currentUserId = viewModel.user.uid,
                        conversationsState = conversationsState,
                        activeConversation = activeConversation,
                        messagesState = activeMessagesState,
                        onSelectConversation = viewModel::setActiveConversation,
                        onSendMessage = viewModel::sendMessage
                    )
                }
                composable(VnRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notificationsState = notificationsState,
                        onMarkRead = viewModel::markNotificationRead
                    )
                }
                composable(VnRoutes.PROFILE) {
                    val active = peerProfile ?: profile
                    ProfileScreen(
                        profile = active,
                        isOwnProfile = active.userId == viewModel.user.uid,
                        onUpdateProfile = viewModel::updateProfile,
                        onUpdateProfileMedia = viewModel::updateProfileMedia,
                        onStatusMessage = viewModel::showMessage,
                        onOpenRecruitment = { navigateTo(VnRoutes.RECRUITMENT) },
                        onOpenVerification = { navigateTo(VnRoutes.VERIFICATION) },
                        onMessagePeer = { peer ->
                            viewModel.startConversation(peer) { navigateTo(VnRoutes.MESSAGES) }
                        }
                    )
                }
                composable(VnRoutes.RECRUITMENT) {
                    RecruitmentScreen(
                        profilesState = profilesState,
                        applicationsState = teamAppsState,
                        onSubmitApplication = viewModel::submitTeamApplication
                    )
                }
                composable(VnRoutes.VERIFICATION) {
                    VerificationScreen(
                        currentProfile = profile,
                        requestsState = verificationReqsState,
                        onSubmitRequest = viewModel::submitVerificationRequest
                    )
                }
                composable(VnRoutes.SETTINGS) {
                    SettingsScreen(
                        language = language,
                        reducedMotion = reducedMotion,
                        isRemoteBacked = viewModel.isRemoteBacked,
                        isVerifiedOwner = viewModel.isVerifiedOwner,
                        onLanguageChange = viewModel::setLanguage,
                        onReducedMotionChange = viewModel::setReducedMotion,
                        onOpenOwnerCenter = { navigateTo(VnRoutes.OWNER_CENTER) },
                        onSignOut = onSignOut
                    )
                }
                composable(VnRoutes.OWNER_CENTER) {
                    OwnerDashboardScreen(
                        isVerifiedOwner = viewModel.isVerifiedOwner,
                        profilesState = profilesState,
                        postsState = postsState,
                        projectsState = projectsState,
                        jobsState = jobsState,
                        teamAppsState = teamAppsState,
                        verificationReqsState = verificationReqsState,
                        reportsState = reportsState,
                        auditLogsState = auditLogsState,
                        onOpenProfile = { peer ->
                            viewModel.selectProfilePeer(peer)
                            navController.navigate(VnRoutes.PROFILE)
                        },
                        onMessagePeer = { peer ->
                            viewModel.startConversation(peer) { navigateTo(VnRoutes.MESSAGES) }
                        },
                        onUpdateMemberRole = viewModel::updateMemberRole,
                        onUpdateTeamApp = viewModel::updateTeamApplicationStatus,
                        onReviewVerification = viewModel::reviewVerificationRequest,
                        onResolveReport = viewModel::updateReportStatus
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) VnRed.copy(alpha = 0.16f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    selected -> VnRed
                    accent -> VnRed.copy(alpha = 0.85f)
                    else -> VnGray
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) VnWhite else VnGray
            )
        }
    }
}
