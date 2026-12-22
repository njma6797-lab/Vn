import React from 'react';
import { CloudOff, ExternalLink } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { BrandMark } from '../components/BrandMark';
import { OFFICIAL_DOMAIN, OWNER_EMAIL } from '../config/directory';

export const FirebaseRequiredPage: React.FC = () => {
  const { strings, language, setLanguage, firebaseError, missingKeys } = useApp();

  return (
    <div className="auth-shell">
      <div className="auth-hero-bg" />
      <div className="auth-content">
        <header className="auth-header">
          <div className="row">
            <BrandMark size={36} />
            <span className="brand-word" dir="ltr">
              VN <strong>DIGITAL</strong>
            </span>
          </div>
          <button
            type="button"
            className="chip"
            onClick={() => setLanguage(language === 'en' ? 'ar' : 'en')}
          >
            {language === 'en' ? 'العربية' : 'English'}
          </button>
        </header>

        <div className="card-glass card-accent" style={{ maxWidth: 640, margin: 'auto', width: '100%' }}>
          <div className="empty-icon" style={{ marginBottom: 16 }}>
            <CloudOff size={28} />
          </div>
          <h1 style={{ margin: '0 0 10px', fontFamily: 'var(--vn-font-display)', fontSize: 28 }}>
            {strings.firebaseNotConnectedTitle}
          </h1>
          <p className="muted" style={{ lineHeight: 1.6, margin: '0 0 16px' }}>
            {strings.firebaseNotConnectedBody}
          </p>

          {firebaseError && (
            <div className="status-banner error" style={{ marginBottom: 14 }}>
              <span>{firebaseError}</span>
            </div>
          )}

          {missingKeys.length > 0 && (
            <div className="card" style={{ background: 'var(--vn-bg)', marginBottom: 16 }}>
              <div className="small muted" style={{ marginBottom: 8 }}>
                Missing environment keys:
              </div>
              <div className="row wrap">
                {missingKeys.map((k) => (
                  <span key={k} className="tag tag-red">
                    {k}
                  </span>
                ))}
              </div>
            </div>
          )}

          <div className="row-between small muted">
            <span>{OWNER_EMAIL}</span>
            <a href={OFFICIAL_DOMAIN} target="_blank" rel="noreferrer" className="row" style={{ gap: 5 }}>
              {OFFICIAL_DOMAIN} <ExternalLink size={13} />
            </a>
          </div>
        </div>
      </div>
    </div>
  );
};
