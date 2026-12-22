import React, { useEffect } from 'react';
import { motion } from 'framer-motion';

interface SplashScreenProps {
  reducedMotion: boolean;
  onFinished: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ reducedMotion, onFinished }) => {
  useEffect(() => {
    const ms = reducedMotion ? 450 : 1400;
    const timer = window.setTimeout(onFinished, ms);
    return () => window.clearTimeout(timer);
  }, [reducedMotion, onFinished]);

  return (
    <motion.div
      className="splash"
      initial={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      transition={{ duration: reducedMotion ? 0.15 : 0.35 }}
      aria-label="VN Digital loading"
    >
      <div className="splash-inner">
        <motion.div
          className="splash-logo-wrap"
          initial={reducedMotion ? false : { scale: 0.82, opacity: 0 }}
          animate={{ scale: 1, opacity: 1 }}
          transition={{ duration: 0.55, ease: 'easeOut' }}
        >
          <img src="./assets/brand/vn-logo.png" alt="VN Digital" />
        </motion.div>
        <div className="splash-wordmark" dir="ltr">
          VN <span>DIGITAL</span>
        </div>
        <div className="splash-divider" />
        <div className="splash-slogan" dir="ltr">
          CREATE. CONNECT. INSPIRE.
        </div>
      </div>
      <button type="button" className="splash-skip" onClick={onFinished}>
        SKIP
      </button>
    </motion.div>
  );
};
