package com.example.data.firebase

import android.content.Context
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
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class VnFirestoreRepository(
    private val context: Context,
    private val db: FirebaseFirestore
) : VnRepository {

    override val isRemoteBacked: Boolean = true

    private fun requireUserId(): String {
        val uid = Firebase.auth.currentUser?.uid
        require(!uid.isNullOrBlank()) { "Authenticated Google user required." }
        return uid
    }

    private fun <T : Any> observeCollection(
        path: String,
        query: Query,
        clazz: Class<T>,
        uidGuard: String? = null
    ): Flow<List<T>> = flow {
        val activeUid = uidGuard ?: requireUserId()
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && Firebase.auth.currentUser?.uid == activeUid) {
                        handleFirestoreError(ex, OperationType.LIST, path, context)
                    }
                    throw error
                }
        )
    }

    override fun observeProfiles(): Flow<List<PublicProfile>> = observeCollection(
        path = "publicProfiles",
        query = db.collection("publicProfiles")
            .whereIn("availability", listOf("available", "open_to_offers", "booked"))
            .limit(100),
        clazz = PublicProfile::class.java
    )

    override fun observePosts(): Flow<List<FeedPost>> = observeCollection(
        path = "posts",
        query = db.collection("posts")
            .whereIn("postType", listOf("update", "project", "case_study", "achievement", "job", "announcement"))
            .limit(80),
        clazz = FeedPost::class.java
    )

    override fun observeComments(postId: String): Flow<List<PostComment>> = observeCollection(
        path = "posts/$postId/comments",
        query = db.collection("posts").document(postId).collection("comments").limit(100),
        clazz = PostComment::class.java
    )

    override fun observeProjects(userId: String): Flow<List<PortfolioProject>> = observeCollection(
        path = "portfolioProjects",
        query = db.collection("portfolioProjects")
            .whereEqualTo("visibility", "public")
            .limit(80),
        clazz = PortfolioProject::class.java,
        uidGuard = userId
    )

    override fun observeJobs(userId: String): Flow<List<JobListing>> = observeCollection(
        path = "jobs",
        query = db.collection("jobs")
            .whereEqualTo("status", "open")
            .limit(80),
        clazz = JobListing::class.java,
        uidGuard = userId
    )

    override fun observeMyJobApplications(userId: String): Flow<List<JobApplication>> = observeCollection(
        path = "jobApplications",
        query = db.collection("jobApplications")
            .whereEqualTo("applicantId", userId)
            .limit(50),
        clazz = JobApplication::class.java,
        uidGuard = userId
    )

    override fun observeTeamApplications(userId: String, isAdmin: Boolean): Flow<List<TeamApplication>> {
        val query = if (isAdmin) {
            db.collection("teamApplications").limit(100)
        } else {
            db.collection("teamApplications").whereEqualTo("applicantId", userId).limit(20)
        }
        return observeCollection("teamApplications", query, TeamApplication::class.java, userId)
    }

    override fun observeVerificationRequests(userId: String, isAdmin: Boolean): Flow<List<VerificationRequest>> {
        val query = if (isAdmin) {
            db.collection("verificationRequests").limit(100)
        } else {
            db.collection("verificationRequests").whereEqualTo("applicantId", userId).limit(20)
        }
        return observeCollection("verificationRequests", query, VerificationRequest::class.java, userId)
    }

    override fun observeConversations(userId: String): Flow<List<Conversation>> = observeCollection(
        path = "conversations",
        query = db.collection("conversations")
            .whereArrayContains("memberUids", userId)
            .limit(50),
        clazz = Conversation::class.java,
        uidGuard = userId
    )

    override fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            observeCollection(
                path = "conversations/$conversationId/messages",
                query = db.collection("conversations").document(conversationId)
                    .collection("messages")
                    .whereArrayContains("memberUids", uid)
                    .limit(150),
                clazz = ChatMessage::class.java,
                uidGuard = uid
            )
        )
    }

    override fun observeNotifications(userId: String): Flow<List<AppNotification>> = observeCollection(
        path = "notifications",
        query = db.collection("notifications")
            .whereEqualTo("recipientId", userId)
            .limit(80),
        clazz = AppNotification::class.java,
        uidGuard = userId
    )

    override fun observeReports(isAdmin: Boolean): Flow<List<ModerationReport>> = flow {
        if (!isAdmin) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            observeCollection(
                path = "reports",
                query = db.collection("reports").limit(100),
                clazz = ModerationReport::class.java
            )
        )
    }

    override fun observeAuditLogs(isAdmin: Boolean): Flow<List<AuditLogEntry>> = flow {
        if (!isAdmin) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            observeCollection(
                path = "auditLogs",
                query = db.collection("auditLogs").limit(100),
                clazz = AuditLogEntry::class.java
            )
        )
    }

    private suspend fun safeWrite(op: OperationType, path: String, block: suspend () -> Unit): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path, context)
            Result.failure(e)
        }
    }

    override suspend fun ensureUserBootstrapped(user: SessionUser, language: String): Result<Unit> {
        val uid = user.uid
        return safeWrite(OperationType.WRITE, "users/$uid") {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to user.email.ifBlank { "member@vndigital.duckdns.org" },
                    "accountType" to "professional",
                    "country" to "United Kingdom",
                    "preferredLanguage" to if (language == "ar") "ar" else "en",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            }

            val isOwnerUser = user.isEmailVerified &&
                user.email.equals(VnDirectoryData.OWNER_EMAIL, ignoreCase = true)
            val profileRef = db.collection("publicProfiles").document(uid)
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val safeName = user.displayName.trim().ifBlank { "Creative Member" }.take(100)
                val username = safeName.lowercase(Locale.ROOT)
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .ifBlank { "vn_member" }
                    .take(28) + "_" + uid.take(4)
                val profilePayload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "username" to username,
                    "headline" to "",
                    "bio" to "",
                    "category" to "Creative Advertising",
                    "specialization" to "Creative Director",
                    "skills" to emptyList<String>(),
                    "country" to "United Kingdom",
                    "availability" to "available",
                    "verificationLevel" to if (isOwnerUser) "vn_owner" else "none",
                    "avatarDataUrl" to "",
                    "bannerDataUrl" to "",
                    "cvSummary" to "",
                    "portfolioCount" to 0L,
                    "followersCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profileRef.set(profilePayload).await()
            } else if (isOwnerUser && profileSnap.getString("verificationLevel") != "vn_owner") {
                profileRef.update(
                    mapOf(
                        "verificationLevel" to "vn_owner",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    override suspend fun updateProfile(profile: PublicProfile): Result<Unit> {
        val uid = requireUserId()
        val path = "publicProfiles/$uid"
        return safeWrite(OperationType.UPDATE, path) {
            val payload = mapOf(
                "fullName" to profile.fullName.trim().take(100),
                "username" to profile.username.trim().lowercase(Locale.ROOT).take(40),
                "headline" to profile.headline.trim().take(160),
                "bio" to profile.bio.trim().take(600),
                "cvSummary" to profile.cvSummary.trim().take(1500),
                "avatarDataUrl" to profile.avatarDataUrl.take(120_000),
                "bannerDataUrl" to profile.bannerDataUrl.take(250_000),
                "category" to profile.category.trim().take(80),
                "specialization" to profile.specialization.trim().take(100),
                "skills" to profile.skills.take(20),
                "country" to profile.country.trim().take(80),
                "availability" to profile.availability,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).update(payload).await()
        }
    }

    override suspend fun updateProfileMedia(avatarDataUrl: String?, bannerDataUrl: String?): Result<Unit> {
        val uid = requireUserId()
        val path = "publicProfiles/$uid"
        return safeWrite(OperationType.UPDATE, path) {
            val payload = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (avatarDataUrl != null) payload["avatarDataUrl"] = avatarDataUrl.take(120_000)
            if (bannerDataUrl != null) payload["bannerDataUrl"] = bannerDataUrl.take(250_000)
            db.document(path).update(payload).await()
        }
    }

    override suspend fun updateMemberRole(targetUid: String, targetName: String, newLevel: String): Result<Unit> {
        val actorUid = requireUserId()
        val allowedLevels = setOf("none", "identity", "professional", "vn_team", "vn_admin", "vn_owner")
        val level = if (newLevel in allowedLevels) newLevel else "none"
        val path = "publicProfiles/$targetUid"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(
                mapOf(
                    "verificationLevel" to level,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(actorUid, "role_updated", "publicProfile", targetUid, "Set $targetName role to $level")
        }
    }

    override suspend fun createPost(
        author: PublicProfile,
        postType: String,
        title: String,
        body: String,
        imageKey: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("posts").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to author.fullName.ifBlank { "Member" }.take(100),
                "authorUsername" to author.username.take(40),
                "authorHeadline" to author.headline.take(160),
                "authorVerification" to author.verificationLevel,
                "category" to author.category.take(80),
                "postType" to postType,
                "title" to title.trim().take(160),
                "body" to body.trim().take(2000),
                "imageKey" to imageKey.takeIf { it.isNotBlank() },
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
        }
    }

    override suspend fun toggleLikePost(postId: String, increment: Boolean): Result<Unit> {
        requireUserId()
        val path = "posts/$postId"
        return safeWrite(OperationType.UPDATE, path) {
            val delta = if (increment) 1L else -1L
            db.document(path).update(
                mapOf(
                    "likesCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun addComment(postId: String, author: PublicProfile, text: String): Result<Unit> {
        val uid = requireUserId()
        val commentRef = db.collection("posts").document(postId).collection("comments").document()
        return safeWrite(OperationType.CREATE, commentRef.path) {
            commentRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to author.fullName.ifBlank { "Member" }.take(100),
                    "text" to text.trim().take(800),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("posts").document(postId).update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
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
        val uid = requireUserId()
        val docRef = db.collection("portfolioProjects").document()
        val slug = title.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-").trim('-').take(60)
            .ifBlank { "project" } + "-" + docRef.id.take(6)
        return safeWrite(OperationType.CREATE, docRef.path) {
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to owner.fullName.take(100),
                    "slug" to slug,
                    "title" to title.trim().take(140),
                    "category" to category.take(80),
                    "description" to description.trim().take(2000),
                    "clientType" to clientType.trim().take(100),
                    "tools" to tools.take(15),
                    "skills" to skills.take(15),
                    "imageKey" to imageKey.ifBlank { "branding" }.take(100),
                    "visibility" to if (visibility == "private") "private" else "public",
                    "featured" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun deleteProject(projectId: String): Result<Unit> {
        requireUserId()
        val path = "portfolioProjects/$projectId"
        return safeWrite(OperationType.DELETE, path) {
            db.document(path).delete().await()
        }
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
        val uid = requireUserId()
        val docRef = db.collection("jobs").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            val payload = mapOf(
                "posterId" to uid,
                "companyName" to companyName.trim().take(120),
                "title" to title.trim().take(140),
                "specialization" to specialization.take(100),
                "description" to description.trim().take(2000),
                "requiredSkills" to skills.take(15),
                "country" to country.take(80),
                "workMode" to workMode,
                "compensationRange" to compensation.trim().takeIf { it.isNotBlank() }?.take(80),
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
        }
    }

    override suspend fun applyToJob(
        job: JobListing,
        applicant: PublicProfile,
        coverMessage: String,
        portfolioUrl: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("jobApplications").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            val payload = mapOf(
                "jobId" to job.id,
                "jobTitle" to job.title.take(140),
                "applicantId" to uid,
                "applicantName" to applicant.fullName.take(100),
                "posterId" to job.posterId,
                "coverMessage" to coverMessage.trim().take(1500),
                "portfolioUrl" to portfolioUrl.trim().takeIf { it.isNotBlank() }?.take(300),
                "status" to "submitted",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
        }
    }

    override suspend fun withdrawJobApplication(applicationId: String): Result<Unit> {
        requireUserId()
        val path = "jobApplications/$applicationId"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(
                mapOf(
                    "status" to "withdrawn",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun submitTeamApplication(
        applicant: PublicProfile,
        specialization: String,
        experienceYears: Int,
        skills: List<String>,
        portfolioUrl: String,
        message: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("teamApplications").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            docRef.set(
                mapOf(
                    "applicantId" to uid,
                    "applicantName" to applicant.fullName.take(100),
                    "specialization" to specialization.take(100),
                    "experienceYears" to experienceYears.coerceIn(0, 60).toLong(),
                    "skills" to skills.take(20),
                    "portfolioUrl" to portfolioUrl.trim().take(300),
                    "message" to message.trim().take(2000),
                    "status" to "submitted",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun updateTeamApplicationStatus(
        applicationId: String,
        applicantId: String,
        status: String,
        note: String
    ): Result<Unit> {
        val actorUid = requireUserId()
        val path = "teamApplications/$applicationId"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "reviewNote" to note.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (status == "approved") {
                db.collection("publicProfiles").document(applicantId).update(
                    mapOf(
                        "verificationLevel" to "vn_team",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog(actorUid, "team_application_$status", "teamApplication", applicationId, "Updated status to $status")
        }
    }

    override suspend fun submitVerificationRequest(
        applicant: PublicProfile,
        requestedLevel: String,
        evidenceSummary: String,
        portfolioUrl: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("verificationRequests").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            docRef.set(
                mapOf(
                    "applicantId" to uid,
                    "applicantName" to applicant.fullName.take(100),
                    "requestedLevel" to requestedLevel,
                    "evidenceSummary" to evidenceSummary.trim().take(1500),
                    "portfolioUrl" to portfolioUrl.trim().take(300),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun reviewVerificationRequest(
        requestId: String,
        applicantId: String,
        status: String,
        grantedLevel: String?,
        note: String
    ): Result<Unit> {
        val actorUid = requireUserId()
        val path = "verificationRequests/$requestId"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "reviewerNote" to note.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (grantedLevel != null) {
                db.collection("publicProfiles").document(applicantId).update(
                    mapOf(
                        "verificationLevel" to grantedLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog(actorUid, "verification_$status", "verificationRequest", requestId, "Verification $status")
        }
    }

    override suspend fun startOrGetConversation(current: PublicProfile, peer: PublicProfile): Result<Conversation> {
        return try {
            val uid = requireUserId()
            val sorted = listOf(uid, peer.userId).sorted()
            val convId = "${sorted[0]}_${sorted[1]}".take(120)
            val docRef = db.collection("conversations").document(convId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(existing ?: Conversation(id = convId, memberUids = sorted, peerTitle = peer.fullName))
            } else {
                val payload = mapOf(
                    "memberUids" to sorted,
                    "peerTitle" to peer.fullName.take(120),
                    "lastMessage" to "Connected on VN Digital",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(
                    Conversation(
                        id = convId,
                        memberUids = sorted,
                        peerTitle = peer.fullName,
                        lastMessage = "Connected on VN Digital"
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "conversations", context)
            Result.failure(e)
        }
    }

    override suspend fun sendMessage(conversation: Conversation, sender: PublicProfile, text: String): Result<Unit> {
        val uid = requireUserId()
        val msgRef = db.collection("conversations").document(conversation.id)
            .collection("messages").document()
        return safeWrite(OperationType.CREATE, msgRef.path) {
            val trimmed = text.trim().take(1500)
            msgRef.set(
                mapOf(
                    "memberUids" to conversation.memberUids,
                    "senderId" to uid,
                    "senderName" to sender.fullName.take(100),
                    "text" to trimmed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("conversations").document(conversation.id).update(
                mapOf(
                    "lastMessage" to trimmed.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        requireUserId()
        val path = "notifications/$notificationId"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(mapOf("read" to true)).await()
        }
    }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        reason: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("reports").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId.take(128),
                    "reason" to reason.trim().take(800),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> {
        val actorUid = requireUserId()
        val path = "reports/$reportId"
        return safeWrite(OperationType.UPDATE, path) {
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(actorUid, "report_$status", "report", reportId, "Report marked $status")
        }
    }

    private suspend fun writeAuditLog(
        actorId: String,
        action: String,
        targetType: String,
        targetId: String,
        summary: String
    ) {
        val logRef = db.collection("auditLogs").document()
        logRef.set(
            mapOf(
                "actorId" to actorId,
                "action" to action.take(100),
                "targetType" to targetType.take(60),
                "targetId" to targetId.take(128),
                "summary" to summary.take(500),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}
