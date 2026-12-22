package com.example.data.firebase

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
import com.example.data.VerificationRequest
import com.example.data.VnDirectoryData
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

/**
 * Reactive in-memory repository used automatically when `google-services.json`
 * is absent (such as standalone GitHub builds) so the entire app works cleanly
 * without crashing or failing compilation.
 */
class VnLocalRepository : VnRepository {

    override val isRemoteBacked: Boolean = false

    private val profiles = MutableStateFlow(VnDirectoryData.starterProfiles)
    private val posts = MutableStateFlow(VnDirectoryData.starterPosts)
    private val commentsMap = MutableStateFlow<Map<String, List<PostComment>>>(emptyMap())
    private val projects = MutableStateFlow(VnDirectoryData.starterProjects)
    private val jobs = MutableStateFlow(VnDirectoryData.starterJobs)
    private val jobApplications = MutableStateFlow<List<JobApplication>>(emptyList())
    private val teamApplications = MutableStateFlow<List<TeamApplication>>(emptyList())
    private val verificationRequests = MutableStateFlow<List<VerificationRequest>>(emptyList())
    private val conversations = MutableStateFlow<List<Conversation>>(emptyList())
    private val messagesMap = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    private val notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    private val reports = MutableStateFlow<List<ModerationReport>>(emptyList())
    private val auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())

    override fun observeProfiles(): Flow<List<PublicProfile>> = profiles
    override fun observePosts(): Flow<List<FeedPost>> = posts
    override fun observeComments(postId: String): Flow<List<PostComment>> =
        commentsMap.map { it[postId].orEmpty() }
    override fun observeProjects(userId: String): Flow<List<PortfolioProject>> =
        projects.map { list -> list.filter { it.visibility == "public" || it.ownerId == userId } }
    override fun observeJobs(userId: String): Flow<List<JobListing>> =
        jobs.map { list -> list.filter { it.status == "open" || it.posterId == userId } }
    override fun observeMyJobApplications(userId: String): Flow<List<JobApplication>> =
        jobApplications.map { list -> list.filter { it.applicantId == userId } }
    override fun observeTeamApplications(userId: String, isAdmin: Boolean): Flow<List<TeamApplication>> =
        teamApplications.map { list -> if (isAdmin) list else list.filter { it.applicantId == userId } }
    override fun observeVerificationRequests(userId: String, isAdmin: Boolean): Flow<List<VerificationRequest>> =
        verificationRequests.map { list -> if (isAdmin) list else list.filter { it.applicantId == userId } }
    override fun observeConversations(userId: String): Flow<List<Conversation>> =
        conversations.map { list -> list.filter { userId in it.memberUids } }
    override fun observeMessages(conversationId: String): Flow<List<ChatMessage>> =
        messagesMap.map { it[conversationId].orEmpty() }
    override fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        notifications.map { list -> list.filter { it.recipientId == userId } }
    override fun observeReports(isAdmin: Boolean): Flow<List<ModerationReport>> =
        reports.map { if (isAdmin) it else emptyList() }
    override fun observeAuditLogs(isAdmin: Boolean): Flow<List<AuditLogEntry>> =
        auditLogs.map { if (isAdmin) it else emptyList() }

    override suspend fun ensureUserBootstrapped(user: SessionUser, language: String): Result<Unit> {
        val now = Timestamp.now()
        profiles.update { current ->
            if (current.any { it.userId == user.uid }) current
            else listOf(
                PublicProfile(
                    id = user.uid,
                    userId = user.uid,
                    fullName = user.displayName,
                    username = "local_creative",
                    headline = "Creative Professional • Local Mode",
                    bio = "Exploring VN Digital locally. Connect google-services.json for live cloud sync.",
                    category = "Creative Advertising",
                    specialization = "Creative Director",
                    skills = listOf("Branding", "Creative Strategy", "Design"),
                    country = "United Kingdom",
                    availability = "available",
                    verificationLevel = "none",
                    portfolioCount = 0L,
                    followersCount = 0L,
                    createdAt = now,
                    updatedAt = now
                )
            ) + current
        }
        if (notifications.value.isEmpty()) {
            notifications.value = listOf(
                AppNotification(
                    id = "notif_welcome",
                    recipientId = user.uid,
                    title = "Welcome to VN Digital",
                    body = "Running in local mode because google-services.json is not bundled.",
                    type = "system",
                    read = false,
                    createdAt = now
                )
            )
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfile(profile: PublicProfile): Result<Unit> {
        profiles.update { list ->
            list.map { if (it.userId == profile.userId) profile.copy(updatedAt = Timestamp.now()) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun createPost(
        author: PublicProfile,
        postType: String,
        title: String,
        body: String,
        imageKey: String
    ): Result<Unit> {
        val now = Timestamp.now()
        val post = FeedPost(
            id = "post_${UUID.randomUUID().toString().take(8)}",
            authorId = author.userId,
            authorName = author.fullName,
            authorUsername = author.username,
            authorHeadline = author.headline,
            authorVerification = author.verificationLevel,
            category = author.category,
            postType = postType,
            title = title.trim(),
            body = body.trim(),
            imageKey = imageKey,
            likesCount = 0L,
            commentsCount = 0L,
            createdAt = now,
            updatedAt = now
        )
        posts.update { listOf(post) + it }
        return Result.success(Unit)
    }

    override suspend fun toggleLikePost(postId: String, increment: Boolean): Result<Unit> {
        posts.update { list ->
            list.map {
                if (it.id == postId) {
                    val next = (it.likesCount + if (increment) 1L else -1L).coerceAtLeast(0L)
                    it.copy(likesCount = next)
                } else it
            }
        }
        return Result.success(Unit)
    }

    override suspend fun addComment(postId: String, author: PublicProfile, text: String): Result<Unit> {
        val comment = PostComment(
            id = "cmt_${UUID.randomUUID().toString().take(8)}",
            authorId = author.userId,
            authorName = author.fullName,
            text = text.trim(),
            createdAt = Timestamp.now()
        )
        commentsMap.update { current ->
            current + (postId to (current[postId].orEmpty() + comment))
        }
        posts.update { list ->
            list.map { if (it.id == postId) it.copy(commentsCount = it.commentsCount + 1L) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun createProject(
        owner: PublicProfile,
        title: String,
        category: String,
        description: String,
        clientType: String,
        tools: List<String>,
        skills: List<String>,
        imageKey: String,
        visibility: String
    ): Result<Unit> {
        val id = "proj_${UUID.randomUUID().toString().take(8)}"
        val slug = title.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-").trim('-') + "-" + id.takeLast(4)
        val project = PortfolioProject(
            id = id,
            ownerId = owner.userId,
            ownerName = owner.fullName,
            slug = slug,
            title = title.trim(),
            category = category,
            description = description.trim(),
            clientType = clientType.trim(),
            tools = tools,
            skills = skills,
            imageKey = imageKey.ifBlank { "branding" },
            visibility = visibility,
            featured = false,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        projects.update { listOf(project) + it }
        return Result.success(Unit)
    }

    override suspend fun deleteProject(projectId: String): Result<Unit> {
        projects.update { list -> list.filterNot { it.id == projectId } }
        return Result.success(Unit)
    }

    override suspend fun createJob(
        poster: PublicProfile,
        companyName: String,
        title: String,
        specialization: String,
        description: String,
        skills: List<String>,
        country: String,
        workMode: String,
        compensation: String
    ): Result<Unit> {
        val listing = JobListing(
            id = "job_${UUID.randomUUID().toString().take(8)}",
            posterId = poster.userId,
            companyName = companyName.trim(),
            title = title.trim(),
            specialization = specialization,
            description = description.trim(),
            requiredSkills = skills,
            country = country,
            workMode = workMode,
            compensationRange = compensation.trim(),
            status = "open",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        jobs.update { listOf(listing) + it }
        return Result.success(Unit)
    }

    override suspend fun applyToJob(
        job: JobListing,
        applicant: PublicProfile,
        coverMessage: String,
        portfolioUrl: String
    ): Result<Unit> {
        val app = JobApplication(
            id = "japp_${UUID.randomUUID().toString().take(8)}",
            jobId = job.id,
            jobTitle = job.title,
            applicantId = applicant.userId,
            applicantName = applicant.fullName,
            posterId = job.posterId,
            coverMessage = coverMessage.trim(),
            portfolioUrl = portfolioUrl.trim(),
            status = "submitted",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        jobApplications.update { listOf(app) + it }
        return Result.success(Unit)
    }

    override suspend fun withdrawJobApplication(applicationId: String): Result<Unit> {
        jobApplications.update { list ->
            list.map { if (it.id == applicationId) it.copy(status = "withdrawn") else it }
        }
        return Result.success(Unit)
    }

    override suspend fun submitTeamApplication(
        applicant: PublicProfile,
        specialization: String,
        experienceYears: Int,
        skills: List<String>,
        portfolioUrl: String,
        message: String
    ): Result<Unit> {
        val app = TeamApplication(
            id = "tapp_${UUID.randomUUID().toString().take(8)}",
            applicantId = applicant.userId,
            applicantName = applicant.fullName,
            specialization = specialization,
            experienceYears = experienceYears.toLong(),
            skills = skills,
            portfolioUrl = portfolioUrl.trim(),
            message = message.trim(),
            status = "submitted",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        teamApplications.update { listOf(app) + it }
        return Result.success(Unit)
    }

    override suspend fun updateTeamApplicationStatus(
        applicationId: String,
        applicantId: String,
        status: String,
        note: String
    ): Result<Unit> {
        teamApplications.update { list ->
            list.map { if (it.id == applicationId) it.copy(status = status, reviewNote = note) else it }
        }
        if (status == "approved") {
            profiles.update { list ->
                list.map { if (it.userId == applicantId) it.copy(verificationLevel = "vn_team") else it }
            }
        }
        return Result.success(Unit)
    }

    override suspend fun submitVerificationRequest(
        applicant: PublicProfile,
        requestedLevel: String,
        evidenceSummary: String,
        portfolioUrl: String
    ): Result<Unit> {
        val req = VerificationRequest(
            id = "vreq_${UUID.randomUUID().toString().take(8)}",
            applicantId = applicant.userId,
            applicantName = applicant.fullName,
            requestedLevel = requestedLevel,
            evidenceSummary = evidenceSummary.trim(),
            portfolioUrl = portfolioUrl.trim(),
            status = "pending",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        verificationRequests.update { listOf(req) + it }
        return Result.success(Unit)
    }

    override suspend fun reviewVerificationRequest(
        requestId: String,
        applicantId: String,
        status: String,
        grantedLevel: String?,
        note: String
    ): Result<Unit> {
        verificationRequests.update { list ->
            list.map { if (it.id == requestId) it.copy(status = status, reviewerNote = note) else it }
        }
        if (grantedLevel != null) {
            profiles.update { list ->
                list.map { if (it.userId == applicantId) it.copy(verificationLevel = grantedLevel) else it }
            }
        }
        return Result.success(Unit)
    }

    override suspend fun startOrGetConversation(current: PublicProfile, peer: PublicProfile): Result<Conversation> {
        val sorted = listOf(current.userId, peer.userId).sorted()
        val id = "${sorted[0]}_${sorted[1]}"
        val existing = conversations.value.firstOrNull { it.id == id }
        if (existing != null) return Result.success(existing)
        val created = Conversation(
            id = id,
            memberUids = sorted,
            peerTitle = peer.fullName,
            lastMessage = "Connected on VN Digital",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        conversations.update { listOf(created) + it }
        return Result.success(created)
    }

    override suspend fun sendMessage(conversation: Conversation, sender: PublicProfile, text: String): Result<Unit> {
        val trimmed = text.trim()
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            memberUids = conversation.memberUids,
            senderId = sender.userId,
            senderName = sender.fullName,
            text = trimmed,
            createdAt = Timestamp.now()
        )
        messagesMap.update { current ->
            current + (conversation.id to (current[conversation.id].orEmpty() + msg))
        }
        conversations.update { list ->
            list.map { if (it.id == conversation.id) it.copy(lastMessage = trimmed, updatedAt = Timestamp.now()) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(read = true) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        reason: String
    ): Result<Unit> {
        val report = ModerationReport(
            id = "rep_${UUID.randomUUID().toString().take(8)}",
            reporterId = reporterId,
            targetType = targetType,
            targetId = targetId,
            reason = reason.trim(),
            status = "open",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        reports.update { listOf(report) + it }
        return Result.success(Unit)
    }

    override suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> {
        reports.update { list ->
            list.map { if (it.id == reportId) it.copy(status = status) else it }
        }
        return Result.success(Unit)
    }
}
