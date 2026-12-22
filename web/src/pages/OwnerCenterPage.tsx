import React, { useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { Crown, Lock, MessageSquare, ShieldCheck } from 'lucide-react';
import { useApp } from '../app/AppContext';
import {
  Avatar,
  EmptyState,
  SectionHeader,
  VerificationBadge,
  sortProfilesByRole,
} from '../components/UiPrimitives';
import {
  reviewVerificationRequestDoc,
  startOrGetConversationDoc,
  updateMemberRoleDoc,
  updateReportStatusDoc,
  updateTeamApplicationStatusDoc,
} from '../services/firestoreService';
import type { PublicProfile, VerificationLevel } from '../types/models';

const ASSIGNABLE_ROLES: Array<{ value: VerificationLevel; labelEn: string; labelAr: string }> = [
  { value: 'none', labelEn: 'User', labelAr: 'مستخدم' },
  { value: 'identity', labelEn: 'User (Identity Verified)', labelAr: 'مستخدم (موثق هوية)' },
  { value: 'professional', labelEn: 'User (Pro Verified)', labelAr: 'مستخدم (محترف موثق)' },
  { value: 'vn_team', labelEn: 'Worker (VN Team)', labelAr: 'عامل (فريق VN)' },
  { value: 'vn_admin', labelEn: 'Moderator (Silver Badge)', labelAr: 'مشرف (شارة فضية)' },
  { value: 'vn_owner', labelEn: 'Owner (Gold/Crimson)', labelAr: 'المالك (متوهجة)' },
];

export const OwnerCenterPage: React.FC = () => {
  const {
    handle,
    user,
    language,
    strings,
    isVerifiedOwner,
    profiles,
    posts,
    projects,
    jobs,
    teamApplications,
    verificationRequests,
    reports,
    auditLogs,
    setSelectedPeer,
    setActiveConversation,
    showToast,
  } = useApp();
  const navigate = useNavigate();

  const sortedProfiles = useMemo(() => sortProfilesByRole(profiles), [profiles]);
  const ownerProfile = useMemo(
    () => sortedProfiles.find((p) => p.verificationLevel === 'vn_owner') ?? null,
    [sortedProfiles],
  );
  const teamRoster = useMemo(
    () =>
      sortedProfiles.filter(
        (p) => p.verificationLevel === 'vn_admin' || p.verificationLevel === 'vn_team',
      ),
    [sortedProfiles],
  );

  const handleMessage = async (peer: PublicProfile) => {
    if (!handle || !user) return;
    try {
      const conv = await startOrGetConversationDoc(handle.db, user.uid, peer);
      setActiveConversation(conv);
      navigate('/messages');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to start conversation');
    }
  };

  const handleRoleChange = async (member: PublicProfile, newLevel: VerificationLevel) => {
    if (!handle || !user || !isVerifiedOwner) return;
    try {
      await updateMemberRoleDoc(handle.db, user.uid, member.userId, member.fullName, newLevel);
      showToast(`Updated ${member.fullName} → ${newLevel}`);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to update role');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.ownerShowcaseTitle}
        subtitle={strings.ownerShowcaseSubtitle}
      />

      {/* Public Owner Showcase Hero (visible to ALL signed-in members) */}
      {ownerProfile ? (
        <section className="card owner-hero-card">
          <div
            className="owner-hero-banner"
            style={
              ownerProfile.bannerDataUrl
                ? { backgroundImage: `url("${ownerProfile.bannerDataUrl}")` }
                : undefined
            }
          />
          <div className="owner-hero-body">
            <div className="row-between" style={{ alignItems: 'flex-end', flexWrap: 'wrap' }}>
              <div className="row" style={{ alignItems: 'flex-end', gap: 14, flexWrap: 'wrap' }}>
                <Avatar
                  name={ownerProfile.fullName}
                  src={ownerProfile.avatarDataUrl}
                  level="vn_owner"
                  size={88}
                />
                <div style={{ paddingBottom: 4 }}>
                  <div className="row" style={{ gap: 8, flexWrap: 'wrap' }}>
                    <h2 style={{ margin: 0, fontFamily: 'var(--vn-font-display)', fontSize: 26 }}>
                      {ownerProfile.fullName}
                    </h2>
                    <VerificationBadge level="vn_owner" />
                  </div>
                  <div className="small muted" style={{ marginTop: 2 }}>
                    @{ownerProfile.username} · {ownerProfile.specialization} · {ownerProfile.country}
                  </div>
                </div>
              </div>
              <div className="row wrap">
                <button
                  type="button"
                  className="btn-outline"
                  onClick={() => {
                    setSelectedPeer(ownerProfile);
                    navigate('/profile');
                  }}
                >
                  {strings.viewProfile}
                </button>
                {user && ownerProfile.userId !== user.uid && (
                  <button
                    type="button"
                    className="btn-primary"
                    onClick={() => void handleMessage(ownerProfile)}
                  >
                    <MessageSquare size={16} /> Message
                  </button>
                )}
              </div>
            </div>
            {(ownerProfile.cvSummary || ownerProfile.headline || ownerProfile.bio) && (
              <p className="muted" style={{ margin: 0, lineHeight: 1.65 }}>
                {ownerProfile.cvSummary || ownerProfile.headline || ownerProfile.bio}
              </p>
            )}
          </div>
        </section>
      ) : (
        <EmptyState
          icon={<Crown size={26} />}
          title={strings.roleOwner}
          body={strings.noOwnerYet}
        />
      )}

      {/* Public Live Network Counters */}
      <div className="grid-2" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))' }}>
        <div className="card">
          <div className="kpi-val">{profiles.length}</div>
          <div className="kpi-lbl">Members</div>
        </div>
        <div className="card">
          <div className="kpi-val">{posts.length}</div>
          <div className="kpi-lbl">Feed Posts</div>
        </div>
        <div className="card">
          <div className="kpi-val">{projects.length}</div>
          <div className="kpi-lbl">Projects</div>
        </div>
        <div className="card">
          <div className="kpi-val">{jobs.length}</div>
          <div className="kpi-lbl">Open Jobs</div>
        </div>
      </div>

      {/* Public Moderators & Team Roster */}
      <section className="card stack">
        <div className="row" style={{ gap: 8 }}>
          <ShieldCheck size={18} style={{ color: '#e2e8f0' }} />
          <h2 style={{ margin: 0, fontSize: 18 }}>
            {strings.teamRosterTitle} ({teamRoster.length})
          </h2>
        </div>
        {teamRoster.length === 0 ? (
          <p className="muted small" style={{ margin: 0 }}>
            No moderators or team members assigned yet.
          </p>
        ) : (
          <div className="grid-2">
            {teamRoster.map((m) => (
              <div
                key={m.id}
                className="card row-between"
                style={{ background: 'var(--vn-bg)', cursor: 'pointer' }}
                onClick={() => {
                  setSelectedPeer(m);
                  navigate('/profile');
                }}
              >
                <div className="row">
                  <Avatar
                    name={m.fullName}
                    src={m.avatarDataUrl}
                    level={m.verificationLevel}
                    size={46}
                  />
                  <div>
                    <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
                      <strong>{m.fullName}</strong>
                      <VerificationBadge level={m.verificationLevel} />
                    </div>
                    <div className="small muted">{m.specialization} · {m.country}</div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Owner-Only Private Controls */}
      {!isVerifiedOwner || !user || !handle ? (
        <div className="card row" style={{ gap: 12, borderColor: 'rgba(255,255,255,0.14)' }}>
          <Lock size={18} style={{ color: 'var(--vn-gray)', flexShrink: 0 }} />
          <span className="small muted">{strings.ownerAccessNotice}</span>
        </div>
      ) : (
        <>
          <div className="section-title-wrap" style={{ marginTop: 8 }}>
            <div className="section-bar" />
            <h2 style={{ margin: 0, fontSize: 20, fontFamily: 'var(--vn-font-display)' }}>
              {strings.adminControlsTitle}
            </h2>
          </div>

          <div className="card stack">
            <h3 style={{ margin: 0, fontSize: 17 }}>
              {strings.roleManagementTitle} ({sortedProfiles.length})
            </h3>
            {sortedProfiles.map((member) => (
              <div
                key={member.id}
                className="card row-between"
                style={{ background: 'var(--vn-bg)', flexWrap: 'wrap' }}
              >
                <div className="row">
                  <Avatar
                    name={member.fullName}
                    src={member.avatarDataUrl}
                    level={member.verificationLevel}
                    size={40}
                  />
                  <div>
                    <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
                      <strong>{member.fullName}</strong>
                      <VerificationBadge level={member.verificationLevel} />
                    </div>
                    <div className="small muted">@{member.username} · {member.specialization}</div>
                  </div>
                </div>
                <select
                  className="select"
                  style={{ maxWidth: 230 }}
                  value={member.verificationLevel}
                  onChange={(e) =>
                    void handleRoleChange(member, e.target.value as VerificationLevel)
                  }
                >
                  {ASSIGNABLE_ROLES.map((r) => (
                    <option key={r.value} value={r.value}>
                      {language === 'ar' ? r.labelAr : r.labelEn}
                    </option>
                  ))}
                </select>
              </div>
            ))}
          </div>

          <div className="card stack">
            <h3 style={{ margin: 0, fontSize: 17 }}>
              Recruitment Queue ({teamApplications.length})
            </h3>
            {teamApplications.length === 0 ? (
              <p className="muted small">No applications.</p>
            ) : (
              teamApplications.map((app) => (
                <div key={app.id} className="card row-between" style={{ background: 'var(--vn-bg)' }}>
                  <div>
                    <strong>{app.applicantName}</strong> — {app.specialization}
                    <div className="small muted">Status: {app.status}</div>
                  </div>
                  <div className="row wrap">
                    <button
                      type="button"
                      className="btn-primary"
                      onClick={() =>
                        void updateTeamApplicationStatusDoc(
                          handle.db,
                          user.uid,
                          app.id,
                          app.applicantId,
                          'approved',
                          'Approved by owner',
                        ).then(() => showToast('Application approved'))
                      }
                    >
                      Approve
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() =>
                        void updateTeamApplicationStatusDoc(
                          handle.db,
                          user.uid,
                          app.id,
                          app.applicantId,
                          'rejected',
                          'Reviewed by owner',
                        ).then(() => showToast('Application rejected'))
                      }
                    >
                      Reject
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>

          <div className="card stack">
            <h3 style={{ margin: 0, fontSize: 17 }}>
              Verification Queue ({verificationRequests.length})
            </h3>
            {verificationRequests.length === 0 ? (
              <p className="muted small">No verification requests.</p>
            ) : (
              verificationRequests.map((req) => (
                <div key={req.id} className="card row-between" style={{ background: 'var(--vn-bg)' }}>
                  <div>
                    <strong>{req.applicantName}</strong> — {req.requestedLevel}
                    <div className="small muted">Status: {req.status}</div>
                  </div>
                  <div className="row wrap">
                    <button
                      type="button"
                      className="btn-primary"
                      onClick={() =>
                        void reviewVerificationRequestDoc(
                          handle.db,
                          user.uid,
                          req.id,
                          req.applicantId,
                          'approved',
                          req.requestedLevel,
                          'Verified by owner',
                        ).then(() => showToast('Verification approved'))
                      }
                    >
                      Approve
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() =>
                        void reviewVerificationRequestDoc(
                          handle.db,
                          user.uid,
                          req.id,
                          req.applicantId,
                          'rejected',
                          null,
                          'Declined by owner',
                        ).then(() => showToast('Verification rejected'))
                      }
                    >
                      Reject
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>

          <div className="card stack">
            <h3 style={{ margin: 0, fontSize: 17 }}>Moderation Reports ({reports.length})</h3>
            {reports.length === 0 ? (
              <p className="muted small">No moderation reports.</p>
            ) : (
              reports.map((rep) => (
                <div key={rep.id} className="card row-between" style={{ background: 'var(--vn-bg)' }}>
                  <div>
                    <strong>{rep.targetType}</strong>: {rep.reason}
                    <div className="small muted">Status: {rep.status}</div>
                  </div>
                  <div className="row wrap">
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() =>
                        void updateReportStatusDoc(handle.db, user.uid, rep.id, 'resolved').then(() =>
                          showToast('Report resolved'),
                        )
                      }
                    >
                      Resolve
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() =>
                        void updateReportStatusDoc(handle.db, user.uid, rep.id, 'dismissed').then(() =>
                          showToast('Report dismissed'),
                        )
                      }
                    >
                      Dismiss
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>

          <div className="card stack">
            <h3 style={{ margin: 0, fontSize: 17 }}>Audit Logs ({auditLogs.length})</h3>
            {auditLogs.length === 0 ? (
              <p className="muted small">No audit entries yet.</p>
            ) : (
              auditLogs.map((log) => (
                <div key={log.id} className="small muted">
                  <strong>{log.action}</strong> — {log.summary} ({log.targetType})
                </div>
              ))
            )}
          </div>
        </>
      )}
    </div>
  );
};

