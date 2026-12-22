import React from 'react';
import { Award, BadgeCheck, Crown, Shield, ShieldCheck, User } from 'lucide-react';
import { useApp } from '../app/AppContext';
import type { PublicProfile, VerificationLevel } from '../types/models';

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

export const Avatar: React.FC<{
  name: string;
  src?: string;
  accent?: boolean;
  level?: VerificationLevel;
  size?: number;
}> = ({ name, src, accent, level, size = 40 }) => {
  const initials =
    name
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((p) => p[0]?.toUpperCase() ?? '')
      .join('') || 'VN';
  const roleClass =
    level === 'vn_owner'
      ? ' avatar-owner'
      : level === 'vn_admin'
        ? ' avatar-admin'
        : accent
          ? ' avatar-accent'
          : '';
  return (
    <div
      className={`avatar${roleClass}`}
      style={{ width: size, height: size, fontSize: Math.max(11, Math.round(size * 0.34)) }}
      aria-label={name}
    >
      {src ? <img src={src} alt={name} /> : initials}
    </div>
  );
};

export const VerificationBadge: React.FC<{ level: VerificationLevel }> = ({ level }) => {
  const { strings } = useApp();

  if (level === 'vn_owner') {
    return (
      <span className="role-badge role-badge-owner">
        <Crown size={12} /> {strings.roleOwner}
      </span>
    );
  }
  if (level === 'vn_admin') {
    return (
      <span className="role-badge role-badge-admin">
        <Shield size={12} /> {strings.roleAdmin}
      </span>
    );
  }
  if (level === 'vn_team') {
    return (
      <span className="role-badge role-badge-worker">
        <ShieldCheck size={12} /> {strings.roleWorker}
      </span>
    );
  }
  if (level === 'professional') {
    return (
      <span className="role-badge role-badge-user verified">
        <Award size={12} /> {strings.roleUser}
      </span>
    );
  }
  if (level === 'identity') {
    return (
      <span className="role-badge role-badge-user verified">
        <BadgeCheck size={12} /> {strings.roleUser}
      </span>
    );
  }
  return (
    <span className="role-badge role-badge-user">
      <User size={11} /> {strings.roleUser}
    </span>
  );
};

// eslint-disable-next-line react-refresh/only-export-components
export function rolePriority(level: VerificationLevel): number {
  switch (level) {
    case 'vn_owner':
      return 0;
    case 'vn_admin':
      return 1;
    case 'vn_team':
      return 2;
    case 'professional':
      return 3;
    case 'identity':
      return 4;
    default:
      return 5;
  }
}

// eslint-disable-next-line react-refresh/only-export-components
export function sortProfilesByRole(profiles: PublicProfile[]): PublicProfile[] {
  return [...profiles].sort((a, b) => {
    const diff = rolePriority(a.verificationLevel) - rolePriority(b.verificationLevel);
    if (diff !== 0) return diff;
    return a.fullName.localeCompare(b.fullName);
  });
}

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

