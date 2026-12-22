import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDoc,
  increment,
  limit,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  type Firestore,
  type Unsubscribe,
} from 'firebase/firestore';
import type { User } from 'firebase/auth';
import type {
  AppNotification,
  AuditLogEntry,
  ChatMessage,
  Conversation,
  FeedPost,
  JobApplication,
  JobListing,
  ModerationReport,
  PortfolioProject,
  PostComment,
  PostType,
  PublicProfile,
  TeamApplication,
  VerificationRequest,
} from '../types/models';

function mapDocs<T extends { id: string }>(
  docs: Array<{ id: string; data: () => Record<string, unknown> }>,
): T[] {
  return docs.map((d) => ({ ...d.data(), id: d.id }) as T);
}

export function subscribeProfiles(
  db: Firestore,
  onData: (items: PublicProfile[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(
    collection(db, 'publicProfiles'),
    where('availability', 'in', ['available', 'open_to_offers', 'booked']),
    limit(100),
  );
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<PublicProfile>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribePosts(
  db: Firestore,
  onData: (items: FeedPost[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(
    collection(db, 'posts'),
    where('postType', 'in', [
      'update',
      'project',
      'case_study',
      'achievement',
      'job',
      'announcement',
    ]),
    limit(80),
  );
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<FeedPost>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeComments(
  db: Firestore,
  postId: string,
  onData: (items: PostComment[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'posts', postId, 'comments'), limit(100));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<PostComment>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeProjects(
  db: Firestore,
  onData: (items: PortfolioProject[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'portfolioProjects'), where('visibility', '==', 'public'), limit(80));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<PortfolioProject>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeJobs(
  db: Firestore,
  onData: (items: JobListing[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'jobs'), where('status', '==', 'open'), limit(80));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<JobListing>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeMyJobApplications(
  db: Firestore,
  uid: string,
  onData: (items: JobApplication[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'jobApplications'), where('applicantId', '==', uid), limit(50));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<JobApplication>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeTeamApplications(
  db: Firestore,
  uid: string,
  isAdmin: boolean,
  onData: (items: TeamApplication[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = isAdmin
    ? query(collection(db, 'teamApplications'), limit(100))
    : query(collection(db, 'teamApplications'), where('applicantId', '==', uid), limit(20));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<TeamApplication>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeVerificationRequests(
  db: Firestore,
  uid: string,
  isAdmin: boolean,
  onData: (items: VerificationRequest[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = isAdmin
    ? query(collection(db, 'verificationRequests'), limit(100))
    : query(collection(db, 'verificationRequests'), where('applicantId', '==', uid), limit(20));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<VerificationRequest>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeConversations(
  db: Firestore,
  uid: string,
  onData: (items: Conversation[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'conversations'), where('memberUids', 'array-contains', uid), limit(50));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<Conversation>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeMessages(
  db: Firestore,
  conversationId: string,
  uid: string,
  onData: (items: ChatMessage[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(
    collection(db, 'conversations', conversationId, 'messages'),
    where('memberUids', 'array-contains', uid),
    limit(150),
  );
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<ChatMessage>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeNotifications(
  db: Firestore,
  uid: string,
  onData: (items: AppNotification[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'notifications'), where('recipientId', '==', uid), limit(80));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<AppNotification>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeReports(
  db: Firestore,
  onData: (items: ModerationReport[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'reports'), limit(100));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<ModerationReport>(snap.docs)),
    (err) => onError(err.message),
  );
}

export function subscribeAuditLogs(
  db: Firestore,
  onData: (items: AuditLogEntry[]) => void,
  onError: (msg: string) => void,
): Unsubscribe {
  const q = query(collection(db, 'auditLogs'), limit(100));
  return onSnapshot(
    q,
    (snap) => onData(mapDocs<AuditLogEntry>(snap.docs)),
    (err) => onError(err.message),
  );
}

export async function ensureUserBootstrapped(
  db: Firestore,
  user: User,
  language: 'en' | 'ar',
): Promise<void> {
  const uid = user.uid;
  const userRef = doc(db, 'users', uid);
  const userSnap = await getDoc(userRef);
  if (!userSnap.exists()) {
    await setDoc(userRef, {
      userId: uid,
      email: user.email ?? '',
      accountType: 'professional',
      country: 'United Kingdom',
      preferredLanguage: language,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  }

  const isVerifiedOwnerEmail = Boolean(
    user.emailVerified && user.email?.toLowerCase() === 'njma6797@gmail.com',
  );

  const profileRef = doc(db, 'publicProfiles', uid);
  const profileSnap = await getDoc(profileRef);
  if (!profileSnap.exists()) {
    const safeName = (user.displayName ?? 'Creative Member').trim().slice(0, 100) || 'Creative Member';
    const slugBase = safeName
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '_')
      .replace(/^_+|_+$/g, '')
      .slice(0, 28);
    const username = `${slugBase || 'vn_member'}_${uid.slice(0, 4)}`;
    await setDoc(profileRef, {
      userId: uid,
      fullName: safeName,
      username,
      headline: '',
      bio: '',
      category: 'Creative Advertising',
      specialization: 'Creative Director',
      skills: [],
      country: 'United Kingdom',
      availability: 'available',
      verificationLevel: 'none',
      avatarDataUrl: '',
      bannerDataUrl: '',
      cvSummary: '',
      portfolioCount: 0,
      followersCount: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    if (isVerifiedOwnerEmail) {
      await updateDoc(profileRef, {
        verificationLevel: 'vn_owner',
        updatedAt: serverTimestamp(),
      });
    }
  } else if (
    isVerifiedOwnerEmail &&
    (profileSnap.data() as Record<string, unknown>).verificationLevel !== 'vn_owner'
  ) {
    await updateDoc(profileRef, {
      verificationLevel: 'vn_owner',
      updatedAt: serverTimestamp(),
    });
  }
}

export async function updateProfileDoc(db: Firestore, uid: string, profile: PublicProfile): Promise<void> {
  await updateDoc(doc(db, 'publicProfiles', uid), {
    fullName: profile.fullName.trim().slice(0, 100),
    username: profile.username.trim().toLowerCase().slice(0, 40),
    headline: profile.headline.trim().slice(0, 160),
    bio: profile.bio.trim().slice(0, 600),
    category: profile.category.trim().slice(0, 80),
    specialization: profile.specialization.trim().slice(0, 100),
    skills: profile.skills.slice(0, 20),
    country: profile.country.trim().slice(0, 80),
    availability: profile.availability,
    avatarDataUrl: (profile.avatarDataUrl ?? '').slice(0, 120000),
    bannerDataUrl: (profile.bannerDataUrl ?? '').slice(0, 250000),
    cvSummary: (profile.cvSummary ?? '').trim().slice(0, 1500),
    updatedAt: serverTimestamp(),
  });
}

export async function updateProfileMediaDoc(
  db: Firestore,
  uid: string,
  patch: { avatarDataUrl?: string; bannerDataUrl?: string },
): Promise<void> {
  const payload: Record<string, unknown> = { updatedAt: serverTimestamp() };
  if (patch.avatarDataUrl !== undefined) {
    payload.avatarDataUrl = patch.avatarDataUrl.slice(0, 120000);
  }
  if (patch.bannerDataUrl !== undefined) {
    payload.bannerDataUrl = patch.bannerDataUrl.slice(0, 250000);
  }
  await updateDoc(doc(db, 'publicProfiles', uid), payload);
}

export async function updateMemberRoleDoc(
  db: Firestore,
  actorId: string,
  targetUid: string,
  targetName: string,
  newLevel: PublicProfile['verificationLevel'],
): Promise<void> {
  await updateDoc(doc(db, 'publicProfiles', targetUid), {
    verificationLevel: newLevel,
    updatedAt: serverTimestamp(),
  });
  await writeAuditLog(
    db,
    actorId,
    `role_set_${newLevel}`,
    'publicProfile',
    targetUid,
    `Set ${targetName} badge to ${newLevel}`,
  );
}

export async function createPostDoc(
  db: Firestore,
  author: PublicProfile,
  postType: PostType,
  title: string,
  body: string,
  imageKey: string,
): Promise<void> {
  const payload: Record<string, unknown> = {
    authorId: author.userId,
    authorName: author.fullName || 'Member',
    authorUsername: author.username.slice(0, 40),
    authorHeadline: author.headline.slice(0, 160),
    authorVerification: author.verificationLevel,
    category: author.category.slice(0, 80),
    postType,
    title: title.trim().slice(0, 160),
    body: body.trim().slice(0, 2000),
    likesCount: 0,
    commentsCount: 0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (imageKey.trim()) payload.imageKey = imageKey.trim();
  await addDoc(collection(db, 'posts'), payload);
}

export async function toggleLikePostDoc(db: Firestore, postId: string, inc: boolean): Promise<void> {
  await updateDoc(doc(db, 'posts', postId), {
    likesCount: increment(inc ? 1 : -1),
    updatedAt: serverTimestamp(),
  });
}

export async function addCommentDoc(
  db: Firestore,
  postId: string,
  author: PublicProfile,
  text: string,
): Promise<void> {
  await addDoc(collection(db, 'posts', postId, 'comments'), {
    authorId: author.userId,
    authorName: author.fullName || 'Member',
    text: text.trim().slice(0, 800),
    createdAt: serverTimestamp(),
  });
  await updateDoc(doc(db, 'posts', postId), {
    commentsCount: increment(1),
    updatedAt: serverTimestamp(),
  });
}

export async function createProjectDoc(
  db: Firestore,
  owner: PublicProfile,
  input: {
    title: string;
    category: string;
    description: string;
    clientType: string;
    tools: string[];
    skills: string[];
    imageKey: string;
    visibility: 'public' | 'private';
  },
): Promise<void> {
  const ref = doc(collection(db, 'portfolioProjects'));
  const slug = `${
    input.title
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '')
      .slice(0, 60) || 'project'
  }-${ref.id.slice(0, 6)}`;
  await setDoc(ref, {
    ownerId: owner.userId,
    ownerName: owner.fullName.slice(0, 100),
    slug,
    title: input.title.trim().slice(0, 140),
    category: input.category.slice(0, 80),
    description: input.description.trim().slice(0, 2000),
    clientType: input.clientType.trim().slice(0, 100),
    tools: input.tools.slice(0, 15),
    skills: input.skills.slice(0, 15),
    imageKey: (input.imageKey || 'branding').slice(0, 100),
    visibility: input.visibility,
    featured: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function deleteProjectDoc(db: Firestore, projectId: string): Promise<void> {
  await deleteDoc(doc(db, 'portfolioProjects', projectId));
}

export async function createJobDoc(
  db: Firestore,
  poster: PublicProfile,
  input: {
    companyName: string;
    title: string;
    specialization: string;
    description: string;
    requiredSkills: string[];
    country: string;
    workMode: 'remote' | 'hybrid' | 'onsite';
    compensationRange: string;
  },
): Promise<void> {
  const payload: Record<string, unknown> = {
    posterId: poster.userId,
    companyName: input.companyName.trim().slice(0, 120),
    title: input.title.trim().slice(0, 140),
    specialization: input.specialization.slice(0, 100),
    description: input.description.trim().slice(0, 2000),
    requiredSkills: input.requiredSkills.slice(0, 15),
    country: input.country.slice(0, 80),
    workMode: input.workMode,
    status: 'open',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (input.compensationRange.trim()) {
    payload.compensationRange = input.compensationRange.trim().slice(0, 80);
  }
  await addDoc(collection(db, 'jobs'), payload);
}

export async function applyToJobDoc(
  db: Firestore,
  job: JobListing,
  applicant: PublicProfile,
  coverMessage: string,
  portfolioUrl: string,
): Promise<void> {
  const payload: Record<string, unknown> = {
    jobId: job.id,
    jobTitle: job.title.slice(0, 140),
    applicantId: applicant.userId,
    applicantName: applicant.fullName.slice(0, 100),
    posterId: job.posterId,
    coverMessage: coverMessage.trim().slice(0, 1500),
    status: 'submitted',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  if (portfolioUrl.trim()) payload.portfolioUrl = portfolioUrl.trim().slice(0, 300);
  await addDoc(collection(db, 'jobApplications'), payload);
}

export async function withdrawJobApplicationDoc(db: Firestore, applicationId: string): Promise<void> {
  await updateDoc(doc(db, 'jobApplications', applicationId), {
    status: 'withdrawn',
    updatedAt: serverTimestamp(),
  });
}

export async function submitTeamApplicationDoc(
  db: Firestore,
  applicant: PublicProfile,
  input: {
    specialization: string;
    experienceYears: number;
    skills: string[];
    portfolioUrl: string;
    message: string;
  },
): Promise<void> {
  await addDoc(collection(db, 'teamApplications'), {
    applicantId: applicant.userId,
    applicantName: applicant.fullName.slice(0, 100),
    specialization: input.specialization.slice(0, 100),
    experienceYears: Math.max(0, Math.min(60, Math.round(input.experienceYears))),
    skills: input.skills.slice(0, 20),
    portfolioUrl: input.portfolioUrl.trim().slice(0, 300),
    message: input.message.trim().slice(0, 2000),
    status: 'submitted',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function updateTeamApplicationStatusDoc(
  db: Firestore,
  actorId: string,
  applicationId: string,
  applicantId: string,
  status: TeamApplication['status'],
  note: string,
): Promise<void> {
  await updateDoc(doc(db, 'teamApplications', applicationId), {
    status,
    reviewNote: note.trim().slice(0, 500),
    updatedAt: serverTimestamp(),
  });
  if (status === 'approved') {
    await updateDoc(doc(db, 'publicProfiles', applicantId), {
      verificationLevel: 'vn_team',
      updatedAt: serverTimestamp(),
    });
  }
  await writeAuditLog(db, actorId, `team_application_${status}`, 'teamApplication', applicationId, `Updated status to ${status}`);
}

export async function submitVerificationRequestDoc(
  db: Firestore,
  applicant: PublicProfile,
  input: {
    requestedLevel: 'identity' | 'professional' | 'vn_team';
    evidenceSummary: string;
    portfolioUrl: string;
  },
): Promise<void> {
  await addDoc(collection(db, 'verificationRequests'), {
    applicantId: applicant.userId,
    applicantName: applicant.fullName.slice(0, 100),
    requestedLevel: input.requestedLevel,
    evidenceSummary: input.evidenceSummary.trim().slice(0, 1500),
    portfolioUrl: input.portfolioUrl.trim().slice(0, 300),
    status: 'pending',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function reviewVerificationRequestDoc(
  db: Firestore,
  actorId: string,
  requestId: string,
  applicantId: string,
  status: VerificationRequest['status'],
  grantedLevel: string | null,
  note: string,
): Promise<void> {
  await updateDoc(doc(db, 'verificationRequests', requestId), {
    status,
    reviewerNote: note.trim().slice(0, 500),
    updatedAt: serverTimestamp(),
  });
  if (grantedLevel) {
    await updateDoc(doc(db, 'publicProfiles', applicantId), {
      verificationLevel: grantedLevel,
      updatedAt: serverTimestamp(),
    });
  }
  await writeAuditLog(db, actorId, `verification_${status}`, 'verificationRequest', requestId, `Verification ${status}`);
}

export async function startOrGetConversationDoc(
  db: Firestore,
  uid: string,
  peer: PublicProfile,
): Promise<Conversation> {
  const sorted = [uid, peer.userId].sort();
  const convId = `${sorted[0]}_${sorted[1]}`.slice(0, 120);
  const convRef = doc(db, 'conversations', convId);
  const snap = await getDoc(convRef);
  if (snap.exists()) {
    return { ...(snap.data() as Record<string, unknown>), id: snap.id } as Conversation;
  }
  await setDoc(convRef, {
    memberUids: sorted,
    peerTitle: peer.fullName.slice(0, 120),
    lastMessage: 'Connected on VN Digital',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  return {
    id: convId,
    memberUids: sorted,
    peerTitle: peer.fullName,
    lastMessage: 'Connected on VN Digital',
  };
}

export async function sendMessageDoc(
  db: Firestore,
  conversation: Conversation,
  sender: PublicProfile,
  text: string,
): Promise<void> {
  const trimmed = text.trim().slice(0, 1500);
  await addDoc(collection(db, 'conversations', conversation.id, 'messages'), {
    memberUids: conversation.memberUids,
    senderId: sender.userId,
    senderName: sender.fullName.slice(0, 100),
    text: trimmed,
    createdAt: serverTimestamp(),
  });
  await updateDoc(doc(db, 'conversations', conversation.id), {
    lastMessage: trimmed.slice(0, 500),
    updatedAt: serverTimestamp(),
  });
}

export async function markNotificationReadDoc(db: Firestore, id: string): Promise<void> {
  await updateDoc(doc(db, 'notifications', id), { read: true });
}

export async function submitReportDoc(
  db: Firestore,
  reporterId: string,
  targetType: string,
  targetId: string,
  reason: string,
): Promise<void> {
  await addDoc(collection(db, 'reports'), {
    reporterId,
    targetType,
    targetId: targetId.slice(0, 128),
    reason: reason.trim().slice(0, 800),
    status: 'open',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function updateReportStatusDoc(
  db: Firestore,
  actorId: string,
  reportId: string,
  status: ModerationReport['status'],
): Promise<void> {
  await updateDoc(doc(db, 'reports', reportId), {
    status,
    updatedAt: serverTimestamp(),
  });
  await writeAuditLog(db, actorId, `report_${status}`, 'report', reportId, `Report marked ${status}`);
}

async function writeAuditLog(
  db: Firestore,
  actorId: string,
  action: string,
  targetType: string,
  targetId: string,
  summary: string,
): Promise<void> {
  await addDoc(collection(db, 'auditLogs'), {
    actorId,
    action: action.slice(0, 100),
    targetType: targetType.slice(0, 60),
    targetId: targetId.slice(0, 128),
    summary: summary.slice(0, 500),
    createdAt: serverTimestamp(),
  });
}
