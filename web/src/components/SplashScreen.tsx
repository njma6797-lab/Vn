import React, { useEffect } from 'react';
import { motion } from 'framer-motion';

interface SplashScreenProps {
  reducedMotion: boolean;
  onFinished: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ reducedMotion, onFinished }) => {
  useEffect(() => {
    const ms = reducedMotion ? 450 : 2100;
    const timer = window.setTimeout(onFinished, ms);
    return () => window.clearTimeout(timer);
  }, [reducedMotion, onFinished]);

  return (
    <motion.div
      className={`splash${reducedMotion ? ' splash-reduced' : ''}`}
      initial={{ opacity: 1 }}
      exit={{ opacity: 0, scale: reducedMotion ? 1 : 1.06 }}
      transition={{ duration: reducedMotion ? 0.15 : 0.45, ease: 'easeInOut' }}
      aria-label="VN Digital loading"
    >
      <div className="splash-rays" aria-hidden="true" />
      <div className="splash-inner" style={{ position: 'relative', zIndex: 2 }}>
        <motion.div
          className="splash-logo-wrap"
          initial={reducedMotion ? false : { scale: 0.42, opacity: 0 }}
          animate={
            reducedMotion
              ? { scale: 1, opacity: 1 }
              : { scale: [0.42, 1.12, 1.0], opacity: [0, 1, 1] }
          }
          transition={{ duration: 1.05, ease: [0.16, 1, 0.3, 1] }}
        >
          <img src="./assets/brand/vn-logo.png" alt="VN Digital" />
        </motion.div>
        <motion.div
          className="splash-wordmark"
          dir="ltr"
          initial={reducedMotion ? false : { opacity: 0, y: 18, letterSpacing: '0.32em' }}
          animate={{ opacity: 1, y: 0, letterSpacing: '0.16em' }}
          transition={{ duration: 0.65, delay: reducedMotion ? 0 : 0.45, ease: 'easeOut' }}
        >
          VN <span>DIGITAL</span>
        </motion.div>
        <motion.div
          className="splash-divider"
          initial={reducedMotion ? false : { scaleX: 0, opacity: 0 }}
          animate={{ scaleX: 1, opacity: 1 }}
          transition={{ duration: 0.5, delay: reducedMotion ? 0 : 0.75 }}
        />
        <motion.div
          className="splash-slogan"
          dir="ltr"
          initial={reducedMotion ? false : { opacity: 0, y: 8 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.45, delay: reducedMotion ? 0 : 0.92 }}
        >
          CREATE. CONNECT. INSPIRE.
        </motion.div>
      </div>
      <button type="button" className="splash-skip" onClick={onFinished}>
        SKIP
      </button>
    </motion.div>
  );
};

