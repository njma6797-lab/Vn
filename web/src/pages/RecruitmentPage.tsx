import React, { useState } from 'react';
import { UserPlus } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, SectionHeader, VerificationBadge } from '../components/UiPrimitives';
import { ALL_SPECIALIZATIONS } from '../config/directory';
import { submitTeamApplicationDoc } from '../services/firestoreService';

export const RecruitmentPage: React.FC = () => {
  const { handle, strings, currentProfile, profiles, teamApplications, showToast } = useApp();
  const [specialization, setSpecialization] = useState(ALL_SPECIALIZATIONS[0] ?? 'Creative Director');
  const [experienceYears, setExperienceYears] = useState(2);
  const [skillsText, setSkillsText] = useState('');
  const [portfolioUrl, setPortfolioUrl] = useState('');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const officialTeam = profiles.filter(
    (p) => p.verificationLevel === 'vn_team' || p.verificationLevel === 'vn_owner',
  );

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile) return;
    setSubmitting(true);
    try {
      await submitTeamApplicationDoc(handle.db, currentProfile, {
        specialization,
        experienceYears,
        skills: skillsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        portfolioUrl,
        message,
      });
      setSkillsText('');
      setPortfolioUrl('');
      setMessage('');
      showToast(strings.joinTeamReviewNotice);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to submit application');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navRecruitment}
        subtitle="Official 5-step application flow backed by Cloud Firestore"
      />

      <div className="grid-2">
        <form className="card stack" onSubmit={(e) => void handleSubmit(e)}>
          <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
            Apply to Join VN Team
          </h2>
          <div className="field">
            <label>Primary Specialization</label>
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
          <div className="field">
            <label>Years of Experience</label>
            <input
              type="number"
              min={0}
              max={60}
              className="input"
              value={experienceYears}
              onChange={(e) => setExperienceYears(Number(e.target.value))}
              required
            />
          </div>
          <div className="field">
            <label>Skills (comma-separated)</label>
            <input className="input" value={skillsText} onChange={(e) => setSkillsText(e.target.value)} required />
          </div>
          <div className="field">
            <label>Portfolio URL</label>
            <input
              type="url"
              className="input"
              value={portfolioUrl}
              onChange={(e) => setPortfolioUrl(e.target.value)}
              placeholder="https://"
              required
            />
          </div>
          <div className="field">
            <label>Why VN Digital?</label>
            <textarea className="textarea" value={message} onChange={(e) => setMessage(e.target.value)} required />
          </div>
          <button type="submit" className="btn-primary" disabled={submitting}>
            <UserPlus size={16} />
            {submitting ? 'Submitting...' : 'Submit Application'}
          </button>
        </form>

        <div className="stack">
          <div className="card stack">
            <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
              Official Team Directory ({officialTeam.length})
            </h2>
            {officialTeam.length === 0 ? (
              <p className="muted small" style={{ margin: 0 }}>
                No verified VN team profiles are listed in Firestore yet.
              </p>
            ) : (
              officialTeam.map((m) => (
                <div key={m.id} className="row-between">
                  <div>
                    <strong>{m.fullName}</strong>
                    <div className="small muted">{m.specialization}</div>
                  </div>
                  <VerificationBadge level={m.verificationLevel} />
                </div>
              ))
            )}
          </div>

          <div className="card stack">
            <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
              Application Status ({teamApplications.length})
            </h2>
            {teamApplications.length === 0 ? (
              <EmptyState
                icon={<UserPlus size={22} />}
                title="No applications submitted"
                body="Submitted team applications will appear here with live review status."
              />
            ) : (
              teamApplications.map((a) => (
                <div key={a.id} className="card" style={{ padding: 12, background: 'var(--vn-bg)' }}>
                  <div className="row-between">
                    <strong>{a.specialization}</strong>
                    <span className="tag tag-red">{a.status}</span>
                  </div>
                  <div className="small muted" style={{ marginTop: 4 }}>
                    {a.experienceYears} yrs · {a.message}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
