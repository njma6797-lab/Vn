import type { Timestamp } from 'firebase/firestore';

export type VerificationLevel =
  | 'none'
  | 'identity'
  | 'professional'
  | 'vn_team'
  | 'vn_admin'
  | 'vn_owner';
export type Availability = 'available' | 'open_to_offers' | 'booked';
export type LanguageCode = 'en' | 'ar';
export type PostType =
  | 'update'
  | 'project'
  | 'case_study'
  | 'achievement'
  | 'job'
  | 'announcement';

export interface PublicProfile {
  id: string;
  userId: string;
  fullName: string;
  username: string;
  headline: string;
  bio: string;
  category: string;
  specialization: string;
  skills: string[];
  country: string;
  availability: Availability;
  verificationLevel: VerificationLevel;
  avatarDataUrl?: string;
  bannerDataUrl?: string;
  cvSummary?: string;
  portfolioCount: number;
  followersCount: number;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface FeedPost {
  id: string;
  authorId: string;
  authorName: string;
  authorUsername: string;
  authorHeadline: string;
  authorVerification: VerificationLevel;
  category: string;
  postType: PostType;
  title: string;
  body: string;
  imageKey?: string;
  likesCount: number;
  commentsCount: number;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface PostComment {
  id: string;
  authorId: string;
  authorName: string;
  text: string;
  createdAt?: Timestamp | null;
}

export interface PortfolioProject {
  id: string;
  ownerId: string;
  ownerName: string;
  slug: string;
  title: string;
  category: string;
  description: string;
  clientType: string;
  tools: string[];
  skills: string[];
  imageKey: string;
  visibility: 'public' | 'private';
  featured: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface JobListing {
  id: string;
  posterId: string;
  companyName: string;
  title: string;
  specialization: string;
  description: string;
  requiredSkills: string[];
  country: string;
  workMode: 'remote' | 'hybrid' | 'onsite';
  compensationRange?: string;
  status: 'open' | 'closed';
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface JobApplication {
  id: string;
  jobId: string;
  jobTitle: string;
  applicantId: string;
  applicantName: string;
  posterId: string;
  coverMessage: string;
  portfolioUrl?: string;
  status: 'submitted' | 'shortlisted' | 'rejected' | 'withdrawn';
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface TeamApplication {
  id: string;
  applicantId: string;
  applicantName: string;
  specialization: string;
  experienceYears: number;
  skills: string[];
  portfolioUrl: string;
  message: string;
  status: 'submitted' | 'under_review' | 'interview_requested' | 'approved' | 'rejected' | 'withdrawn';
  reviewNote?: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface VerificationRequest {
  id: string;
  applicantId: string;
  applicantName: string;
  requestedLevel: 'identity' | 'professional' | 'vn_team';
  evidenceSummary: string;
  portfolioUrl: string;
  status: 'pending' | 'approved' | 'rejected' | 'revoked';
  reviewerNote?: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface Conversation {
  id: string;
  memberUids: string[];
  peerTitle: string;
  lastMessage: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface ChatMessage {
  id: string;
  memberUids: string[];
  senderId: string;
  senderName: string;
  text: string;
  createdAt?: Timestamp | null;
}

export interface AppNotification {
  id: string;
  recipientId: string;
  title: string;
  body: string;
  type: string;
  read: boolean;
  createdAt?: Timestamp | null;
}

export interface ModerationReport {
  id: string;
  reporterId: string;
  targetType: string;
  targetId: string;
  reason: string;
  status: 'open' | 'resolved' | 'dismissed';
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface AuditLogEntry {
  id: string;
  actorId: string;
  action: string;
  targetType: string;
  targetId: string;
  summary: string;
  createdAt?: Timestamp | null;
}
