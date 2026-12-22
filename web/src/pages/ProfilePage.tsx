import React, { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Camera,
  Copy,
  Download,
  Edit3,
  FileText,
  ImagePlus,
  MessageSquare,
  Share2,
  ShieldCheck,
  Trash2,
  UserPlus,
} from 'lucide-react';
import { useApp } from '../app/AppContext';
import { Avatar, Modal, SectionHeader, VerificationBadge } from '../components/UiPrimitives';
import { ALL_CATEGORY_NAMES, ALL_SPECIALIZATIONS, COUNTRIES } from '../config/directory';
import {
  startOrGetConversationDoc,
  updateProfileDoc,
  updateProfileMediaDoc,
} from '../services/firestoreService';
import { compressAvatarFile, compressBannerFile } from '../utils/imageUtils';
import {
  SHARE_URL,
  downloadCardPng,
  generateProfileShareCard,
  shareCardNative,
} from '../utils/shareCard';
import type { Availability } from '../types/models';

export const ProfilePage: React.FC = () => {
  const {
    handle,
    language,
    strings,
    user,
    currentProfile,
    selectedPeer,
    setSelectedPeer,
    setActiveConversation,
    showToast,
  } = useApp();
  const navigate = useNavigate();

  const avatarInputRef = useRef<HTMLInputElement>(null);
  const bannerInputRef = useRef<HTMLInputElement>(null);

  const profile = selectedPeer ?? currentProfile;
  const isOwn = Boolean(profile && user && profile.userId === user.uid);

  const [editing, setEditing] = useState(false);
  const [fullName, setFullName] = useState('');
  const [username, setUsername] = useState('');
  const [headline, setHeadline] = useState('');
  const [bio, setBio] = useState('');
  const [cvSummary, setCvSummary] = useState('');
  const [category, setCategory] = useState('Creative Advertising');
  const [specialization, setSpecialization] = useState('Creative Director');
  const [skillsText, setSkillsText] = useState('');
  const [country, setCountry] = useState('United Kingdom');
  const [availability, setAvailability] = useState<Availability>('available');
  const [uploadingMedia, setUploadingMedia] = useState(false);

  const [shareOpen, setShareOpen] = useState(false);
  const [shareCardUrl, setShareCardUrl] = useState('');
  const [generatingCard, setGeneratingCard] = useState(false);

  if (!profile) return null;

  const openEdit = () => {
    setFullName(profile.fullName);
    setUsername(profile.username);
    setHeadline(profile.headline);
    setBio(profile.bio);
    setCvSummary(profile.cvSummary ?? '');
    setCategory(profile.category);
    setSpecialization(profile.specialization);
    setSkillsText(profile.skills.join(', '));
    setCountry(profile.country);
    setAvailability(profile.availability);
    setEditing(true);
  };

  const handleAvatarSelected = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file || !handle || !user) return;
    setUploadingMedia(true);
    try {
      const dataUrl = await compressAvatarFile(file);
      await updateProfileMediaDoc(handle.db, user.uid, { avatarDataUrl: dataUrl });
      showToast('Profile photo updated');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to upload photo');
    } finally {
      setUploadingMedia(false);
    }
  };

  const handleBannerSelected = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file || !handle || !user) return;
    setUploadingMedia(true);
    try {
      const dataUrl = await compressBannerFile(file);
      await updateProfileMediaDoc(handle.db, user.uid, { bannerDataUrl: dataUrl });
      showToast('Banner updated');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to upload banner');
    } finally {
      setUploadingMedia(false);
    }
  };

  const handleRemoveBanner = async () => {
    if (!handle || !user) return;
    try {
      await updateProfileMediaDoc(handle.db, user.uid, { bannerDataUrl: '' });
      showToast('Banner removed');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to remove banner');
    }
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !user || fullName.trim().length < 2 || username.trim().length < 2) return;
    try {
      await updateProfileDoc(handle.db, user.uid, {
        ...profile,
        fullName,
        username,
        headline,
        bio,
        cvSummary,
        category,
        specialization,
        skills: skillsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        country,
        availability,
      });
      setEditing(false);
      showToast('Profile saved to Firestore');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to update profile');
    }
  };

  const handleOpenShareCard = async () => {
    setShareOpen(true);
    setShareCardUrl('');
    setGeneratingCard(true);
    try {
      const url = await generateProfileShareCard(profile, language);
      setShareCardUrl(url);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to generate share card');
    } finally {
      setGeneratingCard(false);
    }
  };

  const handleMessagePeer = async () => {
    if (!handle || !user) return;
    try {
      const conv = await startOrGetConversationDoc(handle.db, user.uid, profile);
      setActiveConversation(conv);
      navigate('/messages');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to start conversation');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={isOwn ? strings.navProfile : profile.fullName}
        subtitle={`@${profile.username} · ${profile.country}`}
        action={
          <div className="row wrap">
            <button type="button" className="btn-outline" onClick={() => void handleOpenShareCard()}>
              <Share2 size={16} />
              {strings.shareCard}
            </button>
            {!isOwn ? (
              <button
                type="button"
                className="btn-outline"
                onClick={() => setSelectedPeer(null)}
              >
                My Profile
              </button>
            ) : (
              <button type="button" className="btn-primary" onClick={openEdit}>
                <Edit3 size={16} />
                {strings.editProfile}
              </button>
            )}
          </div>
        }
      />

      <input
        ref={avatarInputRef}
        type="file"
        accept="image/*"
        style={{ display: 'none' }}
        onChange={(e) => void handleAvatarSelected(e)}
      />
      <input
        ref={bannerInputRef}
        type="file"
        accept="image/*"
        style={{ display: 'none' }}
        onChange={(e) => void handleBannerSelected(e)}
      />

      <div className="card profile-hero">
        <div
          className="profile-banner"
          style={
            profile.bannerDataUrl
              ? { backgroundImage: `url("${profile.bannerDataUrl}")` }
              : undefined
          }
        >
          {isOwn && (
            <div className="profile-banner-actions">
              <button
                type="button"
                className="media-chip-btn"
                disabled={uploadingMedia}
                onClick={() => bannerInputRef.current?.click()}
              >
                <ImagePlus size={14} /> {strings.changeBanner}
              </button>
              {profile.bannerDataUrl && (
                <button
                  type="button"
                  className="media-chip-btn"
                  disabled={uploadingMedia}
                  onClick={() => void handleRemoveBanner()}
                  aria-label={strings.removeImage}
                >
                  <Trash2 size={14} />
                </button>
              )}
            </div>
          )}
        </div>

        <div className="profile-hero-body">
          <div className="row-between" style={{ alignItems: 'flex-end' }}>
            <div className="row" style={{ alignItems: 'flex-end', gap: 14, flexWrap: 'wrap' }}>
              <div className="avatar-upload-wrap">
                <Avatar
                  name={profile.fullName}
                  src={profile.avatarDataUrl}
                  level={profile.verificationLevel}
                  accent
                  size={84}
                />
                {isOwn && (
                  <button
                    type="button"
                    className="avatar-upload-btn"
                    disabled={uploadingMedia}
                    onClick={() => avatarInputRef.current?.click()}
                    aria-label={strings.changePhoto}
                    title={strings.changePhoto}
                  >
                    <Camera size={14} />
                  </button>
                )}
              </div>
              <div style={{ paddingBottom: 4 }}>
                <div className="row" style={{ gap: 8, flexWrap: 'wrap' }}>
                  <h2 style={{ margin: 0, fontFamily: 'var(--vn-font-display)', fontSize: 24 }}>
                    {profile.fullName}
                  </h2>
                  <VerificationBadge level={profile.verificationLevel} />
                </div>
                <div className="small muted" style={{ marginTop: 2 }}>
                  {profile.specialization} · {profile.category}
                </div>
                <div className="row wrap" style={{ gap: 8, marginTop: 6 }}>
                  <span className="tag">{profile.availability.replace(/_/g, ' ')}</span>
                  <span className="tag">{profile.country}</span>
                </div>
              </div>
            </div>
            {!isOwn && (
              <button type="button" className="btn-primary" onClick={() => void handleMessagePeer()}>
                <MessageSquare size={16} /> Message
              </button>
            )}
          </div>

          {profile.headline && <p style={{ margin: 0, fontWeight: 600, fontSize: 16 }}>{profile.headline}</p>}
          {profile.bio && (
            <p className="muted" style={{ margin: 0, lineHeight: 1.6 }}>
              {profile.bio}
            </p>
          )}

          {profile.cvSummary && (
            <div
              className="card"
              style={{
                background: 'var(--vn-bg)',
                borderColor: 'rgba(255, 59, 31, 0.25)',
                padding: 14,
              }}
            >
              <div className="row" style={{ gap: 8, marginBottom: 6 }}>
                <FileText size={16} style={{ color: 'var(--vn-red)' }} />
                <strong className="small">{strings.cvSummaryLabel}</strong>
              </div>
              <p className="small muted" style={{ margin: 0, lineHeight: 1.65, whiteSpace: 'pre-wrap' }}>
                {profile.cvSummary}
              </p>
            </div>
          )}

          {!profile.headline && !profile.bio && !profile.cvSummary && isOwn && (
            <p className="muted small" style={{ margin: 0 }}>
              Add your photo, banner, headline, bio, and CV summary so brands and studios can discover you.
            </p>
          )}

          {profile.skills.length > 0 && (
            <div className="row wrap">
              {profile.skills.map((s) => (
                <span key={s} className="tag">
                  {s}
                </span>
              ))}
            </div>
          )}

          {isOwn && (
            <div className="row wrap" style={{ paddingTop: 4 }}>
              <button type="button" className="btn-outline" onClick={() => navigate('/recruitment')}>
                <UserPlus size={16} /> {strings.navRecruitment}
              </button>
              <button type="button" className="btn-outline" onClick={() => navigate('/verification')}>
                <ShieldCheck size={16} /> {strings.navVerification}
              </button>
            </div>
          )}
        </div>
      </div>

      {editing && (
        <Modal title={strings.editProfile} onClose={() => setEditing(false)}>
          <form className="stack" onSubmit={(e) => void handleSave(e)}>
            <div className="grid-2">
              <div className="field">
                <label>Full Name</label>
                <input className="input" value={fullName} onChange={(e) => setFullName(e.target.value)} required minLength={2} maxLength={100} />
              </div>
              <div className="field">
                <label>Username</label>
                <input className="input" value={username} onChange={(e) => setUsername(e.target.value)} required minLength={2} maxLength={40} />
              </div>
            </div>
            <div className="field">
              <label>Headline</label>
              <input className="input" value={headline} onChange={(e) => setHeadline(e.target.value)} maxLength={160} />
            </div>
            <div className="field">
              <label>Bio</label>
              <textarea className="textarea" value={bio} onChange={(e) => setBio(e.target.value)} maxLength={600} />
            </div>
            <div className="field">
              <label>{strings.cvSummaryLabel}</label>
              <textarea
                className="textarea"
                value={cvSummary}
                onChange={(e) => setCvSummary(e.target.value)}
                placeholder={strings.cvSummaryPlaceholder}
                maxLength={1500}
              />
            </div>
            <div className="grid-2">
              <div className="field">
                <label>Category</label>
                <select className="select" value={category} onChange={(e) => setCategory(e.target.value)}>
                  {ALL_CATEGORY_NAMES.map((c) => (
                    <option key={c} value={c}>
                      {c}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Specialization</label>
                <select
                  className="select"
                  value={specialization}
                  onChange={(e) => setSpecialization(e.target.value)}
                >
                  {ALL_SPECIALIZATIONS.map((s) => (
                    <option key={s} value={s}>
                      {s}
                    </option>
                  ))}
                </select>
              </div>
            </div>
            <div className="grid-2">
              <div className="field">
                <label>Country</label>
                <select className="select" value={country} onChange={(e) => setCountry(e.target.value)}>
                  {COUNTRIES.map((c) => (
                    <option key={c} value={c}>
                      {c}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Availability</label>
                <select
                  className="select"
                  value={availability}
                  onChange={(e) => setAvailability(e.target.value as Availability)}
                >
                  <option value="available">available</option>
                  <option value="open_to_offers">open_to_offers</option>
                  <option value="booked">booked</option>
                </select>
              </div>
            </div>
            <div className="field">
              <label>Skills (comma-separated)</label>
              <input className="input" value={skillsText} onChange={(e) => setSkillsText(e.target.value)} />
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setEditing(false)}>
                {strings.cancel}
              </button>
              <button type="submit" className="btn-primary">
                {strings.save}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {shareOpen && (
        <Modal title={strings.shareCardTitle} onClose={() => setShareOpen(false)}>
          <div className="stack">
            {generatingCard || !shareCardUrl ? (
              <div className="empty-state" style={{ padding: 28 }}>
                <span className="muted small">Generating 1200×630 share card...</span>
              </div>
            ) : (
              <>
                <img src={shareCardUrl} alt={profile.fullName} className="share-card-preview" />
                <div className="row wrap">
                  <button
                    type="button"
                    className="btn-primary"
                    onClick={() => {
                      void shareCardNative(
                        shareCardUrl,
                        `vn-profile-${profile.username}.png`,
                        `${profile.fullName} — VN DIGITAL`,
                        `${profile.fullName} · ${profile.specialization}`,
                      ).then((res) => {
                        if (res === 'fallback') {
                          downloadCardPng(shareCardUrl, `vn-profile-${profile.username}.png`);
                          showToast('PNG downloaded — share it with your link!');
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
                      downloadCardPng(shareCardUrl, `vn-profile-${profile.username}.png`);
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

