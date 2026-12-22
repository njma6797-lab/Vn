import React, { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Bell,
  Briefcase,
  Compass,
  FolderKanban,
  LayoutDashboard,
  LogOut,
  Menu,
  MessageSquare,
  Newspaper,
  Search,
  Settings,
  ShieldCheck,
  UserCircle2,
  UserPlus,
  X,
} from 'lucide-react';
import { useApp } from '../app/AppContext';
import { BrandMark } from '../components/BrandMark';
import { Avatar, VerificationBadge } from '../components/UiPrimitives';

export const AppLayout: React.FC = () => {
  const { strings, language, setLanguage, currentProfile, notifications, dataError, toast, signOut } =
    useApp();
  const [drawerOpen, setDrawerOpen] = useState(false);
  const navigate = useNavigate();

  const unreadCount = notifications.filter((n) => !n.read).length;

  const navItems = [
    { to: '/feed', label: strings.navFeed, icon: <Newspaper size={18} /> },
    { to: '/directory', label: strings.navDirectory, icon: <Compass size={18} /> },
    { to: '/portfolio', label: strings.navPortfolio, icon: <FolderKanban size={18} /> },
    { to: '/jobs', label: strings.navJobs, icon: <Briefcase size={18} /> },
    { to: '/messages', label: strings.navMessages, icon: <MessageSquare size={18} /> },
    { to: '/recruitment', label: strings.navRecruitment, icon: <UserPlus size={18} /> },
    { to: '/verification', label: strings.navVerification, icon: <ShieldCheck size={18} /> },
    { to: '/settings', label: strings.navSettings, icon: <Settings size={18} /> },
  ];

  const primaryDesktop = navItems.slice(0, 5);

  return (
    <div>
      <header className="app-topbar">
        <div className="topbar-group">
          <button
            type="button"
            className="icon-btn menu-btn"
            onClick={() => setDrawerOpen(true)}
            aria-label="Open menu"
          >
            <Menu size={20} />
          </button>
          <button type="button" className="brand-btn" onClick={() => navigate('/feed')}>
            <BrandMark size={30} />
            <span className="brand-word" dir="ltr">
              VN <strong>DIGITAL</strong>
            </span>
          </button>
        </div>

        <nav className="desktop-nav" aria-label="Primary navigation">
          {primaryDesktop.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => (isActive ? 'active' : undefined)}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="topbar-group">
          <span className="sync-pill" title="Cloud Firestore live">
            <span className="sync-dot" />
            <span className="hide-xs">Firestore Live</span>
          </span>
          <button
            type="button"
            className="chip"
            style={{ minHeight: 36, padding: '0 11px' }}
            onClick={() => setLanguage(language === 'en' ? 'ar' : 'en')}
          >
            {language === 'en' ? 'العربية' : 'English'}
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => navigate('/directory')}
            aria-label="Search talent"
          >
            <Search size={19} />
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => navigate('/notifications')}
            aria-label="Notifications"
          >
            <Bell size={19} />
            {unreadCount > 0 && <span className="badge-count">{Math.min(9, unreadCount)}</span>}
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => navigate('/profile')}
            aria-label="Profile"
          >
            <Avatar
              name={currentProfile?.fullName ?? 'VN'}
              src={currentProfile?.avatarDataUrl}
              level={currentProfile?.verificationLevel}
              accent
              size={32}
            />
          </button>
        </div>
      </header>

      {drawerOpen && (
        <>
          <div className="drawer-backdrop" onClick={() => setDrawerOpen(false)} />
          <aside className="drawer" aria-label="Navigation drawer">
            <div className="row-between" style={{ marginBottom: 8 }}>
              <div className="row">
                <BrandMark size={30} />
                <span className="brand-word" dir="ltr">
                  VN <strong>DIGITAL</strong>
                </span>
              </div>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setDrawerOpen(false)}
                aria-label="Close menu"
              >
                <X size={20} />
              </button>
            </div>

            {currentProfile && (
              <div
                className="card"
                style={{ padding: 12, cursor: 'pointer', marginBottom: 8 }}
                onClick={() => {
                  setDrawerOpen(false);
                  navigate('/profile');
                }}
              >
                <div className="row">
                  <Avatar
                    name={currentProfile.fullName}
                    src={currentProfile.avatarDataUrl}
                    level={currentProfile.verificationLevel}
                    accent
                    size={40}
                  />
                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontWeight: 700, fontSize: 14 }}>{currentProfile.fullName}</div>
                    <div className="muted small">@{currentProfile.username}</div>
                    <div style={{ marginTop: 4 }}>
                      <VerificationBadge level={currentProfile.verificationLevel} />
                    </div>
                  </div>
                </div>
              </div>
            )}

            {navItems.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setDrawerOpen(false)}
                className={({ isActive }) => `drawer-link${isActive ? ' active' : ''}`}
              >
                {item.icon}
                <span>{item.label}</span>
              </NavLink>
            ))}

            <NavLink
              to="/notifications"
              onClick={() => setDrawerOpen(false)}
              className={({ isActive }) => `drawer-link${isActive ? ' active' : ''}`}
            >
              <Bell size={18} />
              <span>{strings.navNotifications}</span>
            </NavLink>
            <NavLink
              to="/profile"
              onClick={() => setDrawerOpen(false)}
              className={({ isActive }) => `drawer-link${isActive ? ' active' : ''}`}
            >
              <UserCircle2 size={18} />
              <span>{strings.navProfile}</span>
            </NavLink>

            <NavLink
              to="/owner"
              onClick={() => setDrawerOpen(false)}
              className={({ isActive }) => `drawer-link${isActive ? ' active' : ''}`}
              style={{ color: '#fbbf24' }}
            >
              <LayoutDashboard size={18} />
              <span>{strings.navOwnerCenter}</span>
            </NavLink>

            <div className="divider" />
            <button
              type="button"
              className="drawer-link"
              onClick={() => {
                setDrawerOpen(false);
                void signOut();
              }}
            >
              <LogOut size={18} />
              <span>{strings.signOut}</span>
            </button>
          </aside>
        </>
      )}

      <main className="app-main">
        {dataError && (
          <div className="status-banner error" style={{ marginBottom: 16 }}>
            <span>Firestore Error: {dataError}</span>
          </div>
        )}
        <Outlet />
      </main>

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  );
};
