import React from 'react';
import { ShieldAlert } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, SectionHeader } from '../components/UiPrimitives';
import {
  reviewVerificationRequestDoc,
  updateReportStatusDoc,
  updateTeamApplicationStatusDoc,
} from '../services/firestoreService';

export const OwnerCenterPage: React.FC = () => {
  const {
    handle,
    user,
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
    showToast,
  } = useApp();

  if (!isVerifiedOwner || !user || !handle) {
    return (
      <div className="stack">
        <SectionHeader title={strings.navOwnerCenter} />
        <EmptyState
          icon={<ShieldAlert size={26} />}
          title="Owner Authorization Required"
          body={strings.ownerAccessNotice}
        />
      </div>
    );
  }

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navOwnerCenter}
        subtitle="Real-time Firestore metrics and moderation controls"
      />

      <div className="grid-3">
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
          <div className="kpi-lbl">Portfolio Projects</div>
        </div>
        <div className="card">
          <div className="kpi-val">{jobs.length}</div>
          <div className="kpi-lbl">Open Jobs</div>
        </div>
        <div className="card">
          <div className="kpi-val">{teamApplications.length}</div>
          <div className="kpi-lbl">Team Applications</div>
        </div>
        <div className="card">
          <div className="kpi-val">{reports.filter((r) => r.status === 'open').length}</div>
          <div className="kpi-lbl">Open Reports</div>
        </div>
      </div>

      <div className="card stack">
        <h2 style={{ margin: 0, fontSize: 18 }}>Recruitment Queue ({teamApplications.length})</h2>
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
        <h2 style={{ margin: 0, fontSize: 18 }}>Verification Queue ({verificationRequests.length})</h2>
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
        <h2 style={{ margin: 0, fontSize: 18 }}>Moderation Reports ({reports.length})</h2>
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
        <h2 style={{ margin: 0, fontSize: 18 }}>Audit Logs ({auditLogs.length})</h2>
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
    </div>
  );
};
