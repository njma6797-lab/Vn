import React from 'react';
import { BadgeCheck, ShieldCheck, Crown, Award } from 'lucide-react';
import type { VerificationLevel } from '../types/models';

export const SectionHeader: React.FC<{
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}> = ({ title, subtitle, action }) => (
  <div className="section-head">
    <div className="section-title-wrap">
      <div className="section-bar" />
      <div>
        <h1 className="section-title">{title}</h1>
        {subtitle && <p className="section-sub">{subtitle}</p>}
      </div>
    </div>
    {action}
  </div>
);

export const EmptyState: React.FC<{
  icon: React.ReactNode;
  title: string;
  body: string;
  action?: React.ReactNode;
}> = ({ icon, title, body, action }) => (
  <div className="empty-state">
    <div className="empty-icon">{icon}</div>
    <strong>{title}</strong>
    <span className="muted small" style={{ maxWidth: 420 }}>
      {body}
    </span>
    {action}
  </div>
);

export const Avatar: React.FC<{ name: string; accent?: boolean; size?: number }> = ({
  name,
  accent,
  size = 40,
}) => {
  const initials =
    name
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((p) => p[0]?.toUpperCase() ?? '')
      .join('') || 'VN';
  return (
    <div
      className={`avatar${accent ? ' avatar-accent' : ''}`}
      style={{ width: size, height: size }}
      aria-hidden="true"
    >
      {initials}
    </div>
  );
};

export const VerificationBadge: React.FC<{ level: VerificationLevel }> = ({ level }) => {
  if (level === 'none') return null;
  if (level === 'vn_owner') {
    return (
      <span className="tag tag-red row" style={{ gap: 4, display: 'inline-flex' }}>
        <Crown size={12} /> VN Owner
      </span>
    );
  }
  if (level === 'vn_team') {
    return (
      <span className="tag tag-red row" style={{ gap: 4, display: 'inline-flex' }}>
        <ShieldCheck size={12} /> VN Team
      </span>
    );
  }
  if (level === 'professional') {
    return (
      <span className="tag tag-green row" style={{ gap: 4, display: 'inline-flex' }}>
        <Award size={12} /> Pro Verified
      </span>
    );
  }
  return (
    <span className="tag row" style={{ gap: 4, display: 'inline-flex' }}>
      <BadgeCheck size={12} /> Identity Verified
    </span>
  );
};

export const Modal: React.FC<{
  title: string;
  onClose: () => void;
  children: React.ReactNode;
}> = ({ title, onClose, children }) => (
  <div className="modal-backdrop" onClick={onClose} role="dialog" aria-modal="true">
    <div className="modal" onClick={(e) => e.stopPropagation()}>
      <div className="row-between" style={{ marginBottom: 14 }}>
        <h2 style={{ margin: 0, fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>{title}</h2>
        <button type="button" className="icon-btn" onClick={onClose} aria-label="Close">
          &times;
        </button>
      </div>
      {children}
    </div>
  </div>
);
