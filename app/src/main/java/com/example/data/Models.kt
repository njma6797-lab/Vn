package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val accountType: String = "professional",
    val country: String = "United Kingdom",
    val preferredLanguage: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val headline: String = "",
    val bio: String = "",
    val category: String = "Creative Advertising",
    val specialization: String = "Creative Director",
    val skills: List<String> = emptyList(),
    val country: String = "United Kingdom",
    val availability: String = "available",
    val verificationLevel: String = "none",
    val avatarDataUrl: String = "",
    val bannerDataUrl: String = "",
    val cvSummary: String = "",
    val portfolioCount: Long = 0L,
    val followersCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorHeadline: String = "",
    val authorVerification: String = "none",
    val category: String = "Creative Advertising",
    val postType: String = "update",
    val title: String = "",
    val body: String = "",
    val imageKey: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PortfolioProject(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val slug: String = "",
    val title: String = "",
    val category: String = "Design",
    val description: String = "",
    val clientType: String = "",
    val tools: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val imageKey: String = "branding",
    val visibility: String = "public",
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JobListing(
    @DocumentId val id: String = "",
    val posterId: String = "",
    val companyName: String = "",
    val title: String = "",
    val specialization: String = "",
    val description: String = "",
    val requiredSkills: List<String> = emptyList(),
    val country: String = "Remote",
    val workMode: String = "remote",
    val compensationRange: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JobApplication(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val posterId: String = "",
    val coverMessage: String = "",
    val portfolioUrl: String = "",
    val status: String = "submitted",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeamApplication(
    @DocumentId val id: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val specialization: String = "",
    val experienceYears: Long = 0L,
    val skills: List<String> = emptyList(),
    val portfolioUrl: String = "",
    val message: String = "",
    val status: String = "submitted",
    val reviewNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VerificationRequest(
    @DocumentId val id: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val requestedLevel: String = "professional",
    val evidenceSummary: String = "",
    val portfolioUrl: String = "",
    val status: String = "pending",
    val reviewerNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val peerTitle: String = "",
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "system",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "post",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class SessionUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val isEmailVerified: Boolean
)
