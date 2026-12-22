import React, { useState } from 'react';
import { ShieldCheck } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, SectionHeader, VerificationBadge } from '../components/UiPrimitives';
import { submitVerificationRequestDoc } from '../services/firestoreService';

export const VerificationPage: React.FC = () => {
  const { handle, strings, currentProfile, verificationRequests, showToast } = useApp();
  const [requestedLevel, setRequestedLevel] = useState<'identity' | 'professional' | 'vn_team'>('professional');
  const [evidenceSummary, setEvidenceSummary] = useState('');
  const [portfolioUrl, setPortfolioUrl] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile) return;
    setSubmitting(true);
    try {
      await submitVerificationRequestDoc(handle.db, currentProfile, {
        requestedLevel,
        evidenceSummary,
        portfolioUrl,
      });
      setEvidenceSummary('');
      setPortfolioUrl('');
      showToast('Verification request submitted');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to submit verification request');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navVerification}
        subtitle="Request server-reviewed trust verification"
      />

      {currentProfile && (
        <div className="card row-between">
          <div>
            <strong>Current Trust Tier</strong>
            <div className="small muted">{currentProfile.fullName}</div>
          </div>
          {currentProfile.verificationLevel === 'none' ? (
            <span className="tag">Unverified</span>
          ) : (
            <VerificationBadge level={currentProfile.verificationLevel} />
          )}
        </div>
      )}

      <div className="grid-2">
        <form className="card stack" onSubmit={(e) => void handleSubmit(e)}>
          <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
            New Verification Request
          </h2>
          <div className="field">
            <label>Requested Level</label>
            <select
              className="select"
              value={requestedLevel}
              onChange={(e) =>
                setRequestedLevel(e.target.value as 'identity' | 'professional' | 'vn_team')
              }
            >
              <option value="identity">Identity Verified</option>
              <option value="professional">Professional Verified</option>
              <option value="vn_team">VN Official Team</option>
            </select>
          </div>
          <div className="field">
            <label>Portfolio / Proof URL</label>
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
            <label>Evidence Summary</label>
            <textarea
              className="textarea"
              value={evidenceSummary}
              onChange={(e) => setEvidenceSummary(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn-primary" disabled={submitting}>
            <ShieldCheck size={16} />
            {submitting ? 'Submitting...' : 'Submit Request'}
          </button>
        </form>

        <div className="card stack">
          <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
            Request History ({verificationRequests.length})
          </h2>
          {verificationRequests.length === 0 ? (
            <EmptyState
              icon={<ShieldCheck size={22} />}
              title="No verification requests"
              body="Requests submitted to Firestore will show their real review status here."
            />
          ) : (
            verificationRequests.map((r) => (
              <div key={r.id} className="card" style={{ padding: 12, background: 'var(--vn-bg)' }}>
                <div className="row-between">
                  <strong>{r.requestedLevel}</strong>
                  <span className="tag tag-red">{r.status}</span>
                </div>
                <div className="small muted" style={{ marginTop: 4 }}>
                  {r.evidenceSummary}
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};
