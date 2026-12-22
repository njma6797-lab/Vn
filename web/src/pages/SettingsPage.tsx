import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { BellRing, Cloud, Info, LayoutDashboard, LogOut, ExternalLink } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { SectionHeader } from '../components/UiPrimitives';
import { OFFICIAL_DOMAIN, OWNER_EMAIL, RELEASES_URL } from '../config/directory';
import {
  getNotificationPermission,
  requestBrowserNotificationPermission,
  showBrowserNotification,
} from '../services/notifications';

export const SettingsPage: React.FC = () => {
  const {
    strings,
    language,
    setLanguage,
    reducedMotion,
    setReducedMotion,
    isVerifiedOwner,
    showToast,
    signOut,
  } = useApp();
  const navigate = useNavigate();
  const [notifPerm, setNotifPerm] = useState(getNotificationPermission());

  const handleNotifications = async () => {
    const next = await requestBrowserNotificationPermission();
    setNotifPerm(next);
    if (next === 'granted') {
      await showBrowserNotification(
        'VN DIGITAL',
        language === 'ar'
          ? 'إشعارات الموقع مفعلة ومرتبطة.'
          : 'Web notifications are now enabled.',
      );
      showToast('Notifications enabled');
    } else {
      showToast(`Notification permission: ${next}`);
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navSettings}
        subtitle={`${strings.brandName} · ${OFFICIAL_DOMAIN}`}
      />

      <div className="card stack">
        <strong>Language / Direction</strong>
        <div className="row wrap">
          <button
            type="button"
            className={`chip${language === 'en' ? ' active' : ''}`}
            onClick={() => setLanguage('en')}
          >
            English (LTR)
          </button>
          <button
            type="button"
            className={`chip${language === 'ar' ? ' active' : ''}`}
            onClick={() => setLanguage('ar')}
          >
            العربية (RTL)
          </button>
        </div>
      </div>

      <div className="card row-between">
        <div>
          <div className="row">
            <BellRing size={18} color="#FF3B1F" />
            <strong>Browser Notifications</strong>
          </div>
          <div className="small muted" style={{ marginTop: 4 }}>
            Status: {notifPerm} (FCM push server not yet configured)
          </div>
        </div>
        <button type="button" className="btn-outline" onClick={() => void handleNotifications()}>
          {notifPerm === 'granted' ? 'Send Test' : 'Enable Alerts'}
        </button>
      </div>

      <div className="card row-between">
        <div>
          <strong>Reduced Motion</strong>
          <div className="small muted" style={{ marginTop: 4 }}>
            Minimize splash and entrance animations
          </div>
        </div>
        <button
          type="button"
          className={`chip${reducedMotion ? ' active' : ''}`}
          onClick={() => setReducedMotion(!reducedMotion)}
        >
          {reducedMotion ? 'Enabled' : 'Disabled'}
        </button>
      </div>

      <div className="card stack">
        <div className="row">
          <Cloud size={18} color="#22C55E" />
          <strong>{strings.firebaseConnected}</strong>
        </div>
        <div className="small muted">
          Project: <code>gen-lang-client-0743326320</code> · Owner: {OWNER_EMAIL}
        </div>
      </div>

      <div className="card stack">
        <div className="row">
          <Info size={18} color="#FF3B1F" />
          <strong>{strings.aboutTitle}</strong>
        </div>
        <p className="small muted" style={{ margin: 0, lineHeight: 1.6 }}>
          {strings.aboutBody}
        </p>
        <div className="divider" />
        <div className="small muted stack" style={{ gap: 6 }}>
          <div>
            <strong>Provisioned:</strong> Firebase Authentication (Google Sign-In), Cloud Firestore
          </div>
          <div>
            <strong>Not Provisioned (manual setup required):</strong> Firebase Storage, Cloud Functions, Email/Password Auth, App Check, FCM Push Server
          </div>
        </div>
        <div className="row wrap">
          <a href={RELEASES_URL} target="_blank" rel="noreferrer" className="btn-outline">
            Download Android APK <ExternalLink size={14} />
          </a>
        </div>
      </div>

      {isVerifiedOwner && (
        <button type="button" className="btn-outline" onClick={() => navigate('/owner')}>
          <LayoutDashboard size={16} /> {strings.navOwnerCenter}
        </button>
      )}

      <button type="button" className="btn-primary" onClick={() => void signOut()}>
        <LogOut size={16} /> {strings.signOut}
      </button>
    </div>
  );
};
