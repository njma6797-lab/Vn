import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Bookmark,
  Copy,
  Download,
  Flag,
  Heart,
  MessageCircle,
  Newspaper,
  Plus,
  Send,
  Share2,
  Users,
} from 'lucide-react';
import { useApp } from '../app/AppContext';
import {
  Avatar,
  EmptyState,
  Modal,
  SectionHeader,
  VerificationBadge,
  sortProfilesByRole,
} from '../components/UiPrimitives';
import { PROJECT_IMAGE_KEYS, resolveImageKey } from '../config/directory';
import {
  addCommentDoc,
  createPostDoc,
  submitReportDoc,
  subscribeComments,
  toggleLikePostDoc,
} from '../services/firestoreService';
import {
  SHARE_URL,
  downloadCardPng,
  generatePostShareCard,
  shareCardNative,
} from '../utils/shareCard';
import type { FeedPost, PostComment, PostType } from '../types/models';

const POST_TYPES: PostType[] = ['update', 'project', 'case_study', 'achievement', 'job', 'announcement'];

export const FeedPage: React.FC = () => {
  const {
    handle,
    language,
    strings,
    profiles,
    posts,
    currentProfile,
    savedPostIds,
    toggleSavedPost,
    setSelectedPeer,
    showToast,
  } = useApp();
  const navigate = useNavigate();

  const [showCreate, setShowCreate] = useState(false);
  const [likedIds, setLikedIds] = useState<string[]>([]);
  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [postType, setPostType] = useState<PostType>('update');
  const [imageKey, setImageKey] = useState('cover');
  const [submitting, setSubmitting] = useState(false);

  const [commentPostId, setCommentPostId] = useState<string | null>(null);
  const [comments, setComments] = useState<PostComment[]>([]);
  const [commentText, setCommentText] = useState('');

  const [sharePost, setSharePost] = useState<FeedPost | null>(null);
  const [shareCardUrl, setShareCardUrl] = useState<string>('');
  const [generatingCard, setGeneratingCard] = useState(false);

  const spotlightProfiles = useMemo(() => sortProfilesByRole(profiles).slice(0, 12), [profiles]);
  const profileMap = useMemo(
    () => new Map(profiles.map((p) => [p.userId, p])),
    [profiles],
  );

  useEffect(() => {
    if (!handle || !commentPostId) {
      setComments([]);
      return;
    }
    const unsub = subscribeComments(handle.db, commentPostId, setComments, (msg) => showToast(msg));
    return () => unsub();
  }, [handle, commentPostId, showToast]);

  const openShareCard = async (post: FeedPost) => {
    setSharePost(post);
    setShareCardUrl('');
    setGeneratingCard(true);
    try {
      const author = profileMap.get(post.authorId);
      const cover = post.imageKey ? resolveImageKey(post.imageKey) : author?.bannerDataUrl;
      const url = await generatePostShareCard(post, author?.avatarDataUrl, cover, language);
      setShareCardUrl(url);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to generate share card');
    } finally {
      setGeneratingCard(false);
    }
  };

  const handlePublish = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile || title.trim().length < 2 || !body.trim()) return;
    setSubmitting(true);
    try {
      await createPostDoc(handle.db, currentProfile, postType, title, body, imageKey);
      setTitle('');
      setBody('');
      setShowCreate(false);
      showToast('Post published to Firestore');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to publish post');
    } finally {
      setSubmitting(false);
    }
  };

  const handleLike = async (postId: string) => {
    if (!handle) return;
    const isLiked = likedIds.includes(postId);
    setLikedIds((prev) => (isLiked ? prev.filter((id) => id !== postId) : [...prev, postId]));
    try {
      await toggleLikePostDoc(handle.db, postId, !isLiked);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to update like');
    }
  };

  const handleComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile || !commentPostId || !commentText.trim()) return;
    try {
      await addCommentDoc(handle.db, commentPostId, currentProfile, commentText);
      setCommentText('');
      showToast('Comment added');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to add comment');
    }
  };

  const handleReport = async (postId: string) => {
    if (!handle || !currentProfile) return;
    try {
      await submitReportDoc(handle.db, currentProfile.userId, 'post', postId, 'Reported from feed');
      showToast('Report sent for moderation review');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to report post');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navFeed}
        subtitle={`${posts.length} live posts · ${profiles.length} creators`}
        action={
          <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={18} />
            {strings.createPost}
          </button>
        }
      />

      {/* Featured Profiles & CVs Spotlight (Owner -> Moderators -> Workers -> Users) */}
      <section className="stack" style={{ gap: 10 }}>
        <div className="row-between">
          <div>
            <h2 style={{ margin: 0, fontSize: 17, fontFamily: 'var(--vn-font-display)' }}>
              {strings.spotlightTitle}
            </h2>
            <p className="muted small" style={{ margin: '2px 0 0' }}>
              {strings.spotlightSubtitle}
            </p>
          </div>
          <button type="button" className="chip" onClick={() => navigate('/directory')}>
            {strings.all} ({profiles.length})
          </button>
        </div>

        {spotlightProfiles.length === 0 ? (
          <EmptyState
            icon={<Users size={24} />}
            title={strings.emptyTitle}
            body={strings.emptyBody}
          />
        ) : (
          <div className="spotlight-strip">
            {spotlightProfiles.map((p) => {
              const cardClass =
                p.verificationLevel === 'vn_owner'
                  ? 'spotlight-card owner'
                  : p.verificationLevel === 'vn_admin'
                    ? 'spotlight-card admin'
                    : 'spotlight-card';
              const excerpt = p.cvSummary || p.headline || p.bio;
              return (
                <article
                  key={p.id}
                  className={cardClass}
                  onClick={() => {
                    setSelectedPeer(p);
                    navigate('/profile');
                  }}
                >
                  <div
                    className="spotlight-banner"
                    style={
                      p.bannerDataUrl
                        ? { backgroundImage: `url("${p.bannerDataUrl}")` }
                        : undefined
                    }
                  />
                  <div className="spotlight-body">
                    <div className="row-between" style={{ alignItems: 'flex-end' }}>
                      <Avatar
                        name={p.fullName}
                        src={p.avatarDataUrl}
                        level={p.verificationLevel}
                        size={52}
                      />
                      <VerificationBadge level={p.verificationLevel} />
                    </div>
                    <div>
                      <strong style={{ fontSize: 15, display: 'block' }}>{p.fullName}</strong>
                      <span className="small muted">
                        {p.specialization} · {p.country}
                      </span>
                    </div>
                    {excerpt && (
                      <p
                        className="small muted"
                        style={{
                          margin: 0,
                          lineHeight: 1.45,
                          display: '-webkit-box',
                          WebkitLineClamp: 2,
                          WebkitBoxOrient: 'vertical',
                          overflow: 'hidden',
                        }}
                      >
                        {excerpt}
                      </p>
                    )}
                    {p.skills.length > 0 && (
                      <div className="row wrap" style={{ gap: 6, marginTop: 'auto' }}>
                        {p.skills.slice(0, 3).map((s) => (
                          <span key={s} className="tag" style={{ fontSize: 10, padding: '2px 8px' }}>
                            {s}
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </section>

      {posts.length === 0 ? (
        <EmptyState
          icon={<Newspaper size={26} />}
          title={strings.emptyTitle}
          body={strings.emptyBody}
          action={
            <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
              <Plus size={18} />
              {strings.createPost}
            </button>
          }
        />
      ) : (
        <div className="stack">
          {posts.map((post) => {
            const liked = likedIds.includes(post.id);
            const saved = savedPostIds.includes(post.id);
            const author = profileMap.get(post.authorId);
            return (
              <article key={post.id} className="card stack">
                <div className="row-between">
                  <div
                    className="row"
                    style={{ cursor: author ? 'pointer' : 'default' }}
                    onClick={() => {
                      if (author) {
                        setSelectedPeer(author);
                        navigate('/profile');
                      }
                    }}
                  >
                    <Avatar
                      name={post.authorName}
                      src={author?.avatarDataUrl}
                      level={post.authorVerification}
                      accent={post.authorVerification !== 'none'}
                    />
                    <div>
                      <div className="row" style={{ gap: 8, flexWrap: 'wrap' }}>
                        <strong>{post.authorName}</strong>
                        <VerificationBadge level={post.authorVerification} />
                      </div>
                      <div className="small muted">
                        @{post.authorUsername} · {post.category}
                      </div>
                    </div>
                  </div>
                  <span className="tag tag-red">{post.postType.replace('_', ' ')}</span>
                </div>

                <div>
                  <h2 style={{ margin: '0 0 6px', fontSize: 19, fontFamily: 'var(--vn-font-display)' }}>
                    {post.title}
                  </h2>
                  <p className="muted" style={{ margin: 0, lineHeight: 1.6 }}>
                    {post.body}
                  </p>
                </div>

                {post.imageKey && (
                  <img
                    src={resolveImageKey(post.imageKey)}
                    alt={post.title}
                    className="media-cover"
                    loading="lazy"
                  />
                )}

                <div className="row-between" style={{ paddingTop: 4 }}>
                  <div className="row wrap">
                    <button
                      type="button"
                      className={`chip${liked ? ' active' : ''}`}
                      onClick={() => void handleLike(post.id)}
                    >
                      <Heart size={15} /> {post.likesCount}
                    </button>
                    <button
                      type="button"
                      className="chip"
                      onClick={() => setCommentPostId(post.id)}
                    >
                      <MessageCircle size={15} /> {post.commentsCount}
                    </button>
                    <button
                      type="button"
                      className={`chip${saved ? ' active' : ''}`}
                      onClick={() => toggleSavedPost(post.id)}
                    >
                      <Bookmark size={15} /> {saved ? 'Saved' : 'Save'}
                    </button>
                    <button
                      type="button"
                      className="chip"
                      onClick={() => void openShareCard(post)}
                    >
                      <Share2 size={15} /> {strings.shareCard}
                    </button>
                  </div>
                  <button
                    type="button"
                    className="icon-btn"
                    onClick={() => void handleReport(post.id)}
                    aria-label={strings.report}
                  >
                    <Flag size={16} />
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {showCreate && (
        <Modal title={strings.createPost} onClose={() => setShowCreate(false)}>
          <form className="stack" onSubmit={(e) => void handlePublish(e)}>
            <div className="field">
              <label>Post Type</label>
              <select
                className="select"
                value={postType}
                onChange={(e) => setPostType(e.target.value as PostType)}
              >
                {POST_TYPES.map((t) => (
                  <option key={t} value={t}>
                    {t.replace('_', ' ')}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Title</label>
              <input
                className="input"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
                minLength={2}
                maxLength={160}
              />
            </div>
            <div className="field">
              <label>Body</label>
              <textarea
                className="textarea"
                value={body}
                onChange={(e) => setBody(e.target.value)}
                required
                maxLength={2000}
              />
            </div>
            <div className="field">
              <label>Visual Key</label>
              <select
                className="select"
                value={imageKey}
                onChange={(e) => setImageKey(e.target.value)}
              >
                <option value="">No cover image</option>
                {PROJECT_IMAGE_KEYS.map((img) => (
                  <option key={img.key} value={img.key}>
                    {img.label}
                  </option>
                ))}
              </select>
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setShowCreate(false)}>
                {strings.cancel}
              </button>
              <button type="submit" className="btn-primary" disabled={submitting}>
                {submitting ? 'Publishing...' : strings.publish}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {commentPostId && (
        <Modal title={strings.comment} onClose={() => setCommentPostId(null)}>
          <div className="stack">
            {comments.length === 0 ? (
              <p className="muted small">No comments yet.</p>
            ) : (
              comments.map((c) => (
                <div key={c.id} className="card" style={{ padding: 12, background: 'var(--vn-bg)' }}>
                  <strong className="small">{c.authorName}</strong>
                  <p style={{ margin: '4px 0 0', fontSize: 13 }}>{c.text}</p>
                </div>
              ))
            )}
            <form className="row" onSubmit={(e) => void handleComment(e)}>
              <input
                className="input"
                placeholder="Write a comment..."
                value={commentText}
                onChange={(e) => setCommentText(e.target.value)}
                required
              />
              <button type="submit" className="btn-primary" aria-label="Send comment">
                <Send size={16} />
              </button>
            </form>
          </div>
        </Modal>
      )}

      {sharePost && (
        <Modal title={strings.shareCardTitle} onClose={() => setSharePost(null)}>
          <div className="stack">
            {generatingCard || !shareCardUrl ? (
              <div className="empty-state" style={{ padding: 28 }}>
                <span className="muted small">Generating 1200×630 share card...</span>
              </div>
            ) : (
              <>
                <img src={shareCardUrl} alt={sharePost.title} className="share-card-preview" />
                <div className="row wrap">
                  <button
                    type="button"
                    className="btn-primary"
                    onClick={() => {
                      void shareCardNative(
                        shareCardUrl,
                        `vn-post-${sharePost.id}.png`,
                        sharePost.title,
                        `${sharePost.title} — ${sharePost.authorName} on VN DIGITAL`,
                      ).then((res) => {
                        if (res === 'fallback') {
                          downloadCardPng(shareCardUrl, `vn-post-${sharePost.id}.png`);
                          showToast('PNG downloaded — attach it with the copied link!');
                        }
                      });
                    }}
                  >
                    <Share2 size={16} /> {strings.shareCardNative}
                  </button>
                  <button
                    type="button"
                    className="btn-outline"
                    onClick={() => {
                      downloadCardPng(shareCardUrl, `vn-post-${sharePost.id}.png`);
                      showToast('Share card saved');
                    }}
                  >
                    <Download size={16} /> {strings.shareCardDownload}
                  </button>
                  <button
                    type="button"
                    className="btn-outline"
                    onClick={() => {
                      void navigator.clipboard?.writeText(SHARE_URL);
                      showToast('Link copied');
                    }}
                  >
                    <Copy size={16} /> {strings.shareCardCopyLink}
                  </button>
                </div>
              </>
            )}
          </div>
        </Modal>
      )}
    </div>
  );
};

