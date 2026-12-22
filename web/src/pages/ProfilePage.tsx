import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Edit3, MessageSquare, ShieldCheck, UserPlus } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { Avatar, Modal, SectionHeader, VerificationBadge } from '../components/UiPrimitives';
import { ALL_CATEGORY_NAMES, ALL_SPECIALIZATIONS, COUNTRIES } from '../config/directory';
import { startOrGetConversationDoc, updateProfileDoc } from '../services/firestoreService';
import type { Availability } from '../types/models';

export const ProfilePage: React.FC = () => {
  const {
    handle,
    strings,
    user,
    currentProfile,
    selectedPeer,
    setSelectedPeer,
    setActiveConversation,
    showToast,
  } = useApp();
  const navigate = useNavigate();

  const profile = selectedPeer ?? currentProfile;
  const isOwn = Boolean(profile && user && profile.userId === user.uid);

  const [editing, setEditing] = useState(false);
  const [fullName, setFullName] = useState('');
  const [username, setUsername] = useState('');
  const [headline, setHeadline] = useState('');
  const [bio, setBio] = useState('');
  const [category, setCategory] = useState('Creative Advertising');
  const [specialization, setSpecialization] = useState('Creative Director');
  const [skillsText, setSkillsText] = useState('');
  const [country, setCountry] = useState('United Kingdom');
  const [availability, setAvailability] = useState<Availability>('available');

  if (!profile) return null;

  const openEdit = () => {
    setFullName(profile.fullName);
    setUsername(profile.username);
    setHeadline(profile.headline);
    setBio(profile.bio);
    setCategory(profile.category);
    setSpecialization(profile.specialization);
    setSkillsText(profile.skills.join(', '));
    setCountry(profile.country);
    setAvailability(profile.availability);
    setEditing(true);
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
          !isOwn ? (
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
          )
        }
      />

      <div className="card stack">
        <div className="row-between">
          <div className="row">
            <Avatar name={profile.fullName} accent size={64} />
            <div>
              <div className="row" style={{ gap: 8, flexWrap: 'wrap' }}>
                <h2 style={{ margin: 0, fontFamily: 'var(--vn-font-display)', fontSize: 22 }}>
                  {profile.fullName}
                </h2>
                <VerificationBadge level={profile.verificationLevel} />
              </div>
              <div className="small muted">
                {profile.specialization} · {profile.category}
              </div>
              <div className="small" style={{ marginTop: 4 }}>
                <span className="tag">{profile.availability.replace(/_/g, ' ')}</span>
              </div>
            </div>
          </div>
          {!isOwn && (
            <button type="button" className="btn-primary" onClick={() => void handleMessagePeer()}>
              <MessageSquare size={16} /> Message
            </button>
          )}
        </div>

        {profile.headline && <p style={{ margin: 0, fontWeight: 600 }}>{profile.headline}</p>}
        {profile.bio && (
          <p className="muted" style={{ margin: 0, lineHeight: 1.6 }}>
            {profile.bio}
          </p>
        )}
        {!profile.headline && !profile.bio && isOwn && (
          <p className="muted small" style={{ margin: 0 }}>
            Add your headline, bio, and skills so brands and studios can discover you.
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
          <div className="row wrap" style={{ paddingTop: 8 }}>
            <button type="button" className="btn-outline" onClick={() => navigate('/recruitment')}>
              <UserPlus size={16} /> {strings.navRecruitment}
            </button>
            <button type="button" className="btn-outline" onClick={() => navigate('/verification')}>
              <ShieldCheck size={16} /> {strings.navVerification}
            </button>
          </div>
        )}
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
              <input className="input" value={headline} onChange={(e) => setHeadline(e.target.value)} />
            </div>
            <div className="field">
              <label>Bio</label>
              <textarea className="textarea" value={bio} onChange={(e) => setBio(e.target.value)} />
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
    </div>
  );
};
