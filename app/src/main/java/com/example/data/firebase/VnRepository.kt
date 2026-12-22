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
import kotlinx.coroutines.flow.Flow

interface VnRepository {
    val isRemoteBacked: Boolean

    fun observeProfiles(): Flow<List<PublicProfile>>
    fun observePosts(): Flow<List<FeedPost>>
    fun observeComments(postId: String): Flow<List<PostComment>>
    fun observeProjects(userId: String): Flow<List<PortfolioProject>>
    fun observeJobs(userId: String): Flow<List<JobListing>>
    fun observeMyJobApplications(userId: String): Flow<List<JobApplication>>
    fun observeTeamApplications(userId: String, isAdmin: Boolean): Flow<List<TeamApplication>>
    fun observeVerificationRequests(userId: String, isAdmin: Boolean): Flow<List<VerificationRequest>>
    fun observeConversations(userId: String): Flow<List<Conversation>>
    fun observeMessages(conversationId: String): Flow<List<ChatMessage>>
    fun observeNotifications(userId: String): Flow<List<AppNotification>>
    fun observeReports(isAdmin: Boolean): Flow<List<ModerationReport>>
    fun observeAuditLogs(isAdmin: Boolean): Flow<List<AuditLogEntry>>

    suspend fun ensureUserBootstrapped(user: SessionUser, language: String): Result<Unit>
    suspend fun updateProfile(profile: PublicProfile): Result<Unit>
    suspend fun updateProfileMedia(avatarDataUrl: String? = null, bannerDataUrl: String? = null): Result<Unit>
    suspend fun updateMemberRole(targetUid: String, targetName: String, newLevel: String): Result<Unit>
    suspend fun createPost(author: PublicProfile, postType: String, title: String, body: String, imageKey: String): Result<Unit>
    suspend fun toggleLikePost(postId: String, increment: Boolean): Result<Unit>
    suspend fun addComment(postId: String, author: PublicProfile, text: String): Result<Unit>
    suspend fun createProject(
        owner: PublicProfile,
        title: String,
        category: String,
        description: String,
        clientType: String,
        tools: List<String>,
        skills: List<String>,
        imageKey: String,
        visibility: String
    ): Result<Unit>
    suspend fun deleteProject(projectId: String): Result<Unit>
    suspend fun createJob(
        poster: PublicProfile,
        companyName: String,
        title: String,
        specialization: String,
        description: String,
        skills: List<String>,
        country: String,
        workMode: String,
        compensation: String
    ): Result<Unit>
    suspend fun applyToJob(job: JobListing, applicant: PublicProfile, coverMessage: String, portfolioUrl: String): Result<Unit>
    suspend fun withdrawJobApplication(applicationId: String): Result<Unit>
    suspend fun submitTeamApplication(
        applicant: PublicProfile,
        specialization: String,
        experienceYears: Int,
        skills: List<String>,
        portfolioUrl: String,
        message: String
    ): Result<Unit>
    suspend fun updateTeamApplicationStatus(applicationId: String, applicantId: String, status: String, note: String): Result<Unit>
    suspend fun submitVerificationRequest(
        applicant: PublicProfile,
        requestedLevel: String,
        evidenceSummary: String,
        portfolioUrl: String
    ): Result<Unit>
    suspend fun reviewVerificationRequest(
        requestId: String,
        applicantId: String,
        status: String,
        grantedLevel: String?,
        note: String
    ): Result<Unit>
    suspend fun startOrGetConversation(current: PublicProfile, peer: PublicProfile): Result<Conversation>
    suspend fun sendMessage(conversation: Conversation, sender: PublicProfile, text: String): Result<Unit>
    suspend fun markNotificationRead(notificationId: String): Result<Unit>
    suspend fun submitReport(reporterId: String, targetType: String, targetId: String, reason: String): Result<Unit>
    suspend fun updateReportStatus(reportId: String, status: String): Result<Unit>
}
