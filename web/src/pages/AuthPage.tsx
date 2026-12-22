import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { Cloud, ExternalLink, LogIn, ShieldCheck } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { BrandMark } from '../components/BrandMark';
import {
  ALL_SPECIALIZATIONS,
  CREATIVE_CATEGORIES,
  OFFICIAL_DOMAIN,
  OWNER_EMAIL,
} from '../config/directory';
import { signInWithGoogle } from '../services/firebase';

export const AuthPage: React.FC = () => {
  const { handle, strings, language, setLanguage, reducedMotion } = useApp();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const onSignIn = async () => {
    if (!handle) return;
    setError(null);
    setLoading(true);
    try {
      await signInWithGoogle(handle);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Google Sign-In failed.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-shell">
      <img
        src="./assets/og/vn-social-cover.png"
        alt=""
        aria-hidden="true"
        style={{
          position: 'fixed',
          inset: 0,
          width: '100%',
          height: '62vh',
          objectFit: 'cover',
          opacity: 0.42,
          zIndex: 0,
          pointerEvents: 'none',
        }}
      />
      <div className="auth-hero-bg" />

      <div className="auth-content">
        <header className="auth-header">
          <div className="row">
            <BrandMark size={36} />
            <div>
              <div className="brand-word" dir="ltr">
                VN <strong>DIGITAL</strong>
              </div>
              <div className="row small muted" style={{ gap: 6 }}>
                <span className="sync-dot" />
                <span>{language === 'ar' ? 'السحابة متصلة' : 'Firebase Live'}</span>
              </div>
            </div>
          </div>

          <button
            type="button"
            className="chip"
            onClick={() => setLanguage(language === 'en' ? 'ar' : 'en')}
          >
            {language === 'en' ? 'العربية' : 'English'}
          </button>
        </header>

        <div className="auth-grid">
          <motion.section
            initial={reducedMotion ? false : { opacity: 0, y: 18 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
          >
            <div className="pill-badge" dir="ltr">
              <ShieldCheck size={14} color="#FF3B1F" />
              {strings.slogan}
            </div>
            <h1 className="auth-title">{strings.tagline}</h1>
            <p className="auth-sub">{strings.authSubtitle}</p>

            <div className="row wrap" style={{ marginTop: 22 }}>
              {Object.entries(CREATIVE_CATEGORIES).map(([name, roles]) => (
                <span key={name} className="tag">
                  {name} · {roles.length}
                </span>
              ))}
              <span className="tag tag-red">{ALL_SPECIALIZATIONS.length} Specializations</span>
            </div>
          </motion.section>

          <motion.section
            className="card-glass"
            initial={reducedMotion ? false : { opacity: 0, y: 24 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.55, delay: 0.08 }}
          >
            <h2 style={{ margin: '0 0 12px', fontFamily: 'var(--vn-font-display)', fontSize: 22 }}>
              {language === 'ar' ? 'الدخول إلى الشبكة' : 'Sign in to VN Digital'}
            </h2>

            <div className="status-banner ok" style={{ marginBottom: 16 }}>
              <Cloud size={18} color="#22C55E" />
              <span>{strings.firebaseConnected}</span>
            </div>

            {error && (
              <div className="status-banner error" style={{ marginBottom: 14 }}>
                <span>{error}</span>
              </div>
            )}

            <button
              type="button"
              className="btn-primary"
              style={{ width: '100%', minHeight: 52 }}
              disabled={loading}
              onClick={() => void onSignIn()}
            >
              <LogIn size={18} />
              {loading ? 'Signing in...' : strings.signInWithGoogle}
            </button>

            <p className="small muted" style={{ lineHeight: 1.55, marginTop: 14, marginBottom: 0 }}>
              {language === 'ar'
                ? 'يتم الدخول حصرياً عبر Google Sign-In المفعّل على Firebase. لا يوجد وضع تجريبي أو محلي. يتطلب النطاق vndigital.duckdns.org الإضافة في Authorized domains.'
                : 'Authenticated directly via Firebase Google Sign-In. No guest or local mode is enabled. Ensure vndigital.duckdns.org is added under Firebase Console → Authentication → Authorized domains.'}
            </p>
          </motion.section>
        </div>

        <footer className="row-between small muted">
          <span>Owner verification: {OWNER_EMAIL}</span>
          <a href={OFFICIAL_DOMAIN} target="_blank" rel="noreferrer" className="row" style={{ gap: 6 }}>
            {OFFICIAL_DOMAIN} <ExternalLink size={13} color="#FF3B1F" />
          </a>
        </footer>
      </div>
    </div>
  );
};
