package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.AuditLogEntry
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.FeedPost
import com.example.data.JobApplication
import com.example.data.JobListing
import com.example.data.ModerationReport
import com.example.data.PortfolioProject
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.SessionUser
import com.example.data.TeamApplication
import com.example.data.UiState
import com.example.data.VerificationRequest
import com.example.data.VnDirectoryData
import com.example.data.firebase.VnRepository
import com.example.data.prefs.AppPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VnViewModel(
    val user: SessionUser,
    private val repository: VnRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    val isVerifiedOwner: Boolean =
        user.isEmailVerified &&
            user.email.equals(VnDirectoryData.OWNER_EMAIL, ignoreCase = true)

    val isRemoteBacked: Boolean = repository.isRemoteBacked

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _activeConversation = MutableStateFlow<Conversation?>(null)
    val activeConversation: StateFlow<Conversation?> = _activeConversation.asStateFlow()

    private val _selectedProfilePeer = MutableStateFlow<PublicProfile?>(null)
    val selectedProfilePeer: StateFlow<PublicProfile?> = _selectedProfilePeer.asStateFlow()

    private val _activeCommentPostId = MutableStateFlow<String?>(null)

    val language: StateFlow<String> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "en")

    val reducedMotion: StateFlow<Boolean> = preferences.reducedMotionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val savedPostIds: StateFlow<Set<String>> = preferences.savedPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val profilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeProfiles().toUiStateFlow("Failed to load professionals")

    val postsState: StateFlow<UiState<List<FeedPost>>> =
        repository.observePosts().toUiStateFlow("Failed to load feed posts")

    val projectsState: StateFlow<UiState<List<PortfolioProject>>> =
        repository.observeProjects(user.uid).toUiStateFlow("Failed to load portfolio projects")

    val jobsState: StateFlow<UiState<List<JobListing>>> =
        repository.observeJobs(user.uid).toUiStateFlow("Failed to load opportunities")

    val myJobApplicationsState: StateFlow<UiState<List<JobApplication>>> =
        repository.observeMyJobApplications(user.uid).toUiStateFlow("Failed to load job applications")

    val teamApplicationsState: StateFlow<UiState<List<TeamApplication>>> =
        repository.observeTeamApplications(user.uid, isVerifiedOwner)
            .toUiStateFlow("Failed to load team applications")

    val verificationRequestsState: StateFlow<UiState<List<VerificationRequest>>> =
        repository.observeVerificationRequests(user.uid, isVerifiedOwner)
            .toUiStateFlow("Failed to load verification requests")

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeConversations(user.uid).toUiStateFlow("Failed to load conversations")

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> = _activeConversation
        .flatMapLatest { conv ->
            if (conv == null) flowOf(emptyList())
            else repository.observeMessages(conv.id)
        }
        .toUiStateFlow("Failed to load messages")

    val activeCommentsState: StateFlow<UiState<List<PostComment>>> = _activeCommentPostId
        .flatMapLatest { postId ->
            if (postId == null) flowOf(emptyList())
            else repository.observeComments(postId)
        }
        .toUiStateFlow("Failed to load comments")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(user.uid).toUiStateFlow("Failed to load notifications")

    val reportsState: StateFlow<UiState<List<ModerationReport>>> =
        repository.observeReports(isVerifiedOwner).toUiStateFlow("Failed to load reports")

    val auditLogsState: StateFlow<UiState<List<AuditLogEntry>>> =
        repository.observeAuditLogs(isVerifiedOwner).toUiStateFlow("Failed to load audit log")

    val currentProfile: StateFlow<PublicProfile> = combine(profilesState, language) { state, _ ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.userId == user.uid } ?: PublicProfile(
            id = user.uid,
            userId = user.uid,
            fullName = user.displayName.ifBlank { "Creative Member" },
            username = "member_${user.uid.take(5)}",
            headline = "",
            bio = "",
            category = "Creative Advertising",
            specialization = "Creative Director",
            skills = emptyList(),
            country = "United Kingdom",
            availability = "available",
            verificationLevel = "none"
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PublicProfile(userId = user.uid, fullName = user.displayName.ifBlank { "Creative Member" })
    )

    val unreadNotificationsCount: StateFlow<Int> = notificationsState
        .map { state ->
            (state as? UiState.Success)?.data?.count { !it.read } ?: 0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    init {
        viewModelScope.launch {
            repository.ensureUserBootstrapped(user, language.value)
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { preferences.setLanguage(lang) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { preferences.setReducedMotion(enabled) }
    }

    fun toggleSavedPost(postId: String) {
        viewModelScope.launch { preferences.toggleSavedPost(postId) }
    }

    fun selectProfilePeer(profile: PublicProfile?) {
        _selectedProfilePeer.value = profile
    }

    fun setActiveConversation(conversation: Conversation?) {
        _activeConversation.value = conversation
    }

    fun setActiveCommentPost(postId: String?) {
        _activeCommentPostId.value = postId
    }

    fun updateProfile(profile: PublicProfile) {
        runAction("Profile updated") { repository.updateProfile(profile) }
    }

    fun updateProfileMedia(
        avatarDataUrl: String? = null,
        bannerDataUrl: String? = null,
        successMessage: String = "Media updated"
    ) {
        runAction(successMessage) {
            repository.updateProfileMedia(avatarDataUrl, bannerDataUrl)
        }
    }

    fun updateMemberRole(targetUid: String, targetName: String, newLevel: String) {
        runAction("Updated $targetName role") {
            repository.updateMemberRole(targetUid, targetName, newLevel)
        }
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    fun createPost(postType: String, title: String, body: String, imageKey: String) {
        runAction("Post published") {
            repository.createPost(currentProfile.value, postType, title, body, imageKey)
        }
    }

    fun toggleLikePost(postId: String) {
        val currentlyLiked = postId in _likedPostIds.value
        _likedPostIds.value = if (currentlyLiked) _likedPostIds.value - postId else _likedPostIds.value + postId
        viewModelScope.launch {
            repository.toggleLikePost(postId, increment = !currentlyLiked)
        }
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        runAction("Comment added") {
            repository.addComment(postId, currentProfile.value, text)
        }
    }

    fun createProject(
        title: String,
        category: String,
        description: String,
        clientType: String,
        tools: List<String>,
        skills: List<String>,
        imageKey: String,
        visibility: String
    ) {
        runAction("Portfolio project published") {
            repository.createProject(
                owner = currentProfile.value,
                title = title,
                category = category,
                description = description,
                clientType = clientType,
                tools = tools,
                skills = skills,
                imageKey = imageKey,
                visibility = visibility
            )
        }
    }

    fun deleteProject(projectId: String) {
        runAction("Project deleted") { repository.deleteProject(projectId) }
    }

    fun createJob(
        companyName: String,
        title: String,
        specialization: String,
        description: String,
        skills: List<String>,
        country: String,
        workMode: String,
        compensation: String
    ) {
        runAction("Opportunity published") {
            repository.createJob(
                poster = currentProfile.value,
                companyName = companyName,
                title = title,
                specialization = specialization,
                description = description,
                skills = skills,
                country = country,
                workMode = workMode,
                compensation = compensation
            )
        }
    }

    fun applyToJob(job: JobListing, coverMessage: String, portfolioUrl: String) {
        runAction("Application submitted") {
            repository.applyToJob(job, currentProfile.value, coverMessage, portfolioUrl)
        }
    }

    fun withdrawJobApplication(applicationId: String) {
        runAction("Application withdrawn") { repository.withdrawJobApplication(applicationId) }
    }

    fun submitTeamApplication(
        specialization: String,
        experienceYears: Int,
        skills: List<String>,
        portfolioUrl: String,
        message: String
    ) {
        runAction("Your application is being reviewed by the VN team.") {
            repository.submitTeamApplication(
                applicant = currentProfile.value,
                specialization = specialization,
                experienceYears = experienceYears,
                skills = skills,
                portfolioUrl = portfolioUrl,
                message = message
            )
        }
    }

    fun updateTeamApplicationStatus(applicationId: String, applicantId: String, status: String, note: String) {
        runAction("Application updated to $status") {
            repository.updateTeamApplicationStatus(applicationId, applicantId, status, note)
        }
    }

    fun submitVerificationRequest(requestedLevel: String, evidenceSummary: String, portfolioUrl: String) {
        runAction("Verification request submitted") {
            repository.submitVerificationRequest(currentProfile.value, requestedLevel, evidenceSummary, portfolioUrl)
        }
    }

    fun reviewVerificationRequest(
        requestId: String,
        applicantId: String,
        status: String,
        grantedLevel: String?,
        note: String
    ) {
        runAction("Verification updated to $status") {
            repository.reviewVerificationRequest(requestId, applicantId, status, grantedLevel, note)
        }
    }

    fun startConversation(peer: PublicProfile, onReady: (Conversation) -> Unit) {
        viewModelScope.launch {
            val result = repository.startOrGetConversation(currentProfile.value, peer)
            result.onSuccess { conv ->
                _activeConversation.value = conv
                onReady(conv)
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Unable to start conversation"
            }
        }
    }

    fun sendMessage(text: String) {
        val conv = _activeConversation.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val result = repository.sendMessage(conv, currentProfile.value, text)
            result.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Failed to send message"
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun submitReport(targetType: String, targetId: String, reason: String) {
        runAction("Report sent for moderation review") {
            repository.submitReport(user.uid, targetType, targetId, reason)
        }
    }

    fun updateReportStatus(reportId: String, status: String) {
        runAction("Report marked $status") {
            repository.updateReportStatus(reportId, status)
        }
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val result = block()
            _statusMessage.value = if (result.isSuccess) {
                successMessage
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Action could not be completed"
            }
        }
    }
}
