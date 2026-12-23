import React, { useEffect } from 'react';
import { motion } from 'framer-motion';

interface SplashScreenProps {
  reducedMotion: boolean;
  onFinished: () => void;
}

/**
 * Plays a rich synthesized stereo cinematic "ta-dum" sting via Web Audio API.
 * Gracefully degrades silently if the browser blocks autoplay audio before user gesture.
 */
function playCinematicIntroSound(): () => void {
  let ctx: AudioContext | null = null;
  try {
    const AudioCtx =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return () => {};

    ctx = new AudioCtx();
    if (ctx.state === 'suspended') {
      void ctx.resume().catch(() => {});
    }
    const now = ctx.currentTime;

    const master = ctx.createGain();
    master.gain.setValueAtTime(0.001, now);
    master.gain.linearRampToValueAtTime(0.28, now + 0.08);
    master.gain.exponentialRampToValueAtTime(0.001, now + 2.15);
    master.connect(ctx.destination);

    // First deep bass pulse ("Ta")
    const sub1 = ctx.createOscillator();
    const g1 = ctx.createGain();
    sub1.type = 'triangle';
    sub1.frequency.setValueAtTime(65.41, now + 0.05);
    sub1.frequency.exponentialRampToValueAtTime(48.99, now + 0.45);
    g1.gain.setValueAtTime(0.001, now + 0.05);
    g1.gain.linearRampToValueAtTime(0.75, now + 0.12);
    g1.gain.exponentialRampToValueAtTime(0.001, now + 0.55);
    sub1.connect(g1).connect(master);
    sub1.start(now + 0.05);
    sub1.stop(now + 0.58);

    // Second collision impact + cinematic chord ("DUM!")
    const chord = [
      { freq: 98.0, type: 'sawtooth' as OscillatorType, gain: 0.24 },
      { freq: 146.83, type: 'triangle' as OscillatorType, gain: 0.34 },
      { freq: 196.0, type: 'sawtooth' as OscillatorType, gain: 0.16 },
      { freq: 293.66, type: 'sine' as OscillatorType, gain: 0.22 },
      { freq: 440.0, type: 'sine' as OscillatorType, gain: 0.12 },
    ];
    const impactFilter = ctx.createBiquadFilter();
    impactFilter.type = 'lowpass';
    impactFilter.frequency.setValueAtTime(320, now + 0.52);
    impactFilter.frequency.exponentialRampToValueAtTime(2200, now + 0.72);
    impactFilter.frequency.exponentialRampToValueAtTime(280, now + 2.05);
    impactFilter.connect(master);

    chord.forEach((n) => {
      if (!ctx) return;
      const osc = ctx.createOscillator();
      const ng = ctx.createGain();
      osc.type = n.type;
      osc.frequency.setValueAtTime(n.freq * 0.96, now + 0.5);
      osc.frequency.exponentialRampToValueAtTime(n.freq, now + 0.62);
      ng.gain.setValueAtTime(0.001, now + 0.5);
      ng.gain.linearRampToValueAtTime(n.gain, now + 0.58);
      ng.gain.exponentialRampToValueAtTime(0.001, now + 2.08);
      osc.connect(ng).connect(impactFilter);
      osc.start(now + 0.5);
      osc.stop(now + 2.12);
    });
  } catch {
    // Silent fallback when audio context is unavailable
  }

  return () => {
    try {
      if (ctx && ctx.state !== 'closed') {
        void ctx.close().catch(() => {});
      }
    } catch {
      // Ignore close error
    }
  };
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ reducedMotion, onFinished }) => {
  useEffect(() => {
    const cleanupAudio = reducedMotion ? () => {} : playCinematicIntroSound();
    const ms = reducedMotion ? 600 : 2550;
    const timer = window.setTimeout(onFinished, ms);
    return () => {
      window.clearTimeout(timer);
      cleanupAudio();
    };
  }, [reducedMotion, onFinished]);

  return (
    <motion.div
      className={`splash${reducedMotion ? ' splash-reduced' : ''}`}
      initial={{ opacity: 1 }}
      exit={{ opacity: 0, scale: reducedMotion ? 1 : 1.08 }}
      transition={{ duration: reducedMotion ? 0.15 : 0.45, ease: 'easeInOut' }}
      aria-label="VN DIGITAL cinematic intro"
    >
      <div className="splash-rays" aria-hidden="true" />
      <div className="splash-ribbon-stage" aria-hidden="true">
        {!reducedMotion && <div className="splash-shockwave" />}
      </div>

      <div className="splash-inner" style={{ position: 'relative', zIndex: 2 }}>
        {/* V from left side + N from right side colliding Netflix-style */}
        <div className="splash-vn-stage" dir="ltr" aria-label="VN">
          <motion.span
            className="splash-letter splash-letter-v"
            initial={reducedMotion ? false : { x: '-52vw', opacity: 0, scale: 1.35, rotate: -14 }}
            animate={
              reducedMotion
                ? { x: 0, opacity: 1, scale: 1, rotate: 0 }
                : { x: 0, opacity: 1, scale: [1.35, 1.08, 1], rotate: 0 }
            }
            transition={{ duration: 0.72, ease: [0.16, 1, 0.3, 1] }}
          >
            V
          </motion.span>
          <motion.span
            className="splash-collision-flash"
            initial={reducedMotion ? false : { scale: 0, opacity: 0 }}
            animate={
              reducedMotion
                ? { opacity: 0 }
                : { scale: [0, 2.2, 3.4], opacity: [0, 0.95, 0] }
            }
            transition={{ duration: 0.65, delay: 0.56, ease: 'easeOut' }}
          />
          <motion.span
            className="splash-letter splash-letter-n"
            initial={reducedMotion ? false : { x: '52vw', opacity: 0, scale: 1.35, rotate: 14 }}
            animate={
              reducedMotion
                ? { x: 0, opacity: 1, scale: 1, rotate: 0 }
                : { x: 0, opacity: 1, scale: [1.35, 1.08, 1], rotate: 0 }
            }
            transition={{ duration: 0.72, ease: [0.16, 1, 0.3, 1] }}
          >
            N
          </motion.span>
        </div>

        <motion.div
          className="splash-wordmark"
          dir="ltr"
          initial={reducedMotion ? false : { opacity: 0, y: 16, letterSpacing: '0.32em' }}
          animate={{ opacity: 1, y: 0, letterSpacing: '0.18em' }}
          transition={{ duration: 0.55, delay: reducedMotion ? 0 : 0.72, ease: 'easeOut' }}
        >
          VN <span>DIGITAL</span>
        </motion.div>

        <motion.div
          className="splash-divider"
          initial={reducedMotion ? false : { scaleX: 0, opacity: 0 }}
          animate={{ scaleX: 1, opacity: 1 }}
          transition={{ duration: 0.5, delay: reducedMotion ? 0 : 0.92 }}
        />

        <motion.div
          className="splash-slogan"
          dir="ltr"
          initial={reducedMotion ? false : { opacity: 0, y: 8 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.45, delay: reducedMotion ? 0 : 1.05 }}
        >
          CREATE. CONNECT. INSPIRE.
        </motion.div>
      </div>

      {/* Site name & official domain always visible immediately at the bottom — NO Skip button */}
      <motion.div
        className="splash-site-footer"
        dir="ltr"
        initial={{ opacity: 1 }}
        animate={{ opacity: 1 }}
      >
        <strong>VN DIGITAL</strong>
        <span>vndigital.duckdns.org</span>
      </motion.div>
    </motion.div>
  );
};
