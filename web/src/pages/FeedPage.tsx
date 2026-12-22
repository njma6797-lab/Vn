import React, { useEffect, useState } from 'react';
import {
  Bookmark,
  Flag,
  Heart,
  MessageCircle,
  Newspaper,
  Plus,
  Send,
} from 'lucide-react';
import { useApp } from '../app/AppContext';
import { Avatar, EmptyState, Modal, SectionHeader, VerificationBadge } from '../components/UiPrimitives';
import { PROJECT_IMAGE_KEYS, resolveImageKey } from '../config/directory';
import {
  addCommentDoc,
  createPostDoc,
  submitReportDoc,
  subscribeComments,
  toggleLikePostDoc,
} from '../services/firestoreService';
import type { PostComment, PostType } from '../types/models';

const POST_TYPES: PostType[] = ['update', 'project', 'case_study', 'achievement', 'job', 'announcement'];

export const FeedPage: React.FC = () => {
  const { handle, strings, posts, currentProfile, savedPostIds, toggleSavedPost, showToast } = useApp();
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

  useEffect(() => {
    if (!handle || !commentPostId) {
      setComments([]);
      return;
    }
    const unsub = subscribeComments(handle.db, commentPostId, setComments, (msg) => showToast(msg));
    return () => unsub();
  }, [handle, commentPostId, showToast]);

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
        subtitle={`${posts.length} live posts from Cloud Firestore`}
        action={
          <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={18} />
            {strings.createPost}
          </button>
        }
      />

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
            return (
              <article key={post.id} className="card stack">
                <div className="row-between">
                  <div className="row">
                    <Avatar name={post.authorName} accent={post.authorVerification !== 'none'} />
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
    </div>
  );
};
