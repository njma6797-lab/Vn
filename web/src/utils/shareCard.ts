import type { FeedPost, LanguageCode, PublicProfile, VerificationLevel } from '../types/models';

const CARD_W = 1200;
const CARD_H = 630;
const SHARE_DOMAIN = 'vndigital.duckdns.org';
const SHARE_URL = 'https://vndigital.duckdns.org/';

function loadImage(src: string): Promise<HTMLImageElement | null> {
  return new Promise((resolve) => {
    if (!src) {
      resolve(null);
      return;
    }
    const img = new Image();
    img.crossOrigin = 'anonymous';
    img.onload = () => resolve(img);
    img.onerror = () => resolve(null);
    img.src = src;
  });
}

function roundRectPath(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number,
): void {
  const rad = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.arcTo(x + w, y, x + w, y + h, rad);
  ctx.arcTo(x + w, y + h, x, y + h, rad);
  ctx.arcTo(x, y + h, x, y, rad);
  ctx.arcTo(x, y, x + w, y, rad);
  ctx.closePath();
}

function wrapLines(ctx: CanvasRenderingContext2D, text: string, maxW: number, maxLines: number): string[] {
  const words = text.trim().split(/\s+/).filter(Boolean);
  const lines: string[] = [];
  let line = '';
  for (const w of words) {
    const candidate = line ? `${line} ${w}` : w;
    if (ctx.measureText(candidate).width <= maxW) {
      line = candidate;
    } else {
      if (line) lines.push(line);
      line = w;
      if (lines.length === maxLines - 1) break;
    }
  }
  if (line && lines.length < maxLines) lines.push(line);
  return lines;
}

function badgeMeta(level: VerificationLevel, lang: LanguageCode): {
  label: string;
  bg1: string;
  bg2: string;
  fg: string;
  border: string;
} {
  if (level === 'vn_owner') {
    return {
      label: lang === 'ar' ? '★ المالك · OWNER' : '★ OWNER · المالك',
      bg1: '#b91c1c',
      bg2: '#f59e0b',
      fg: '#ffffff',
      border: '#fde68a',
    };
  }
  if (level === 'vn_admin') {
    return {
      label: lang === 'ar' ? '◆ مشرف · MODERATOR' : '◆ MODERATOR · مشرف',
      bg1: '#94a3b8',
      bg2: '#f1f5f9',
      fg: '#0f172a',
      border: '#e2e8f0',
    };
  }
  if (level === 'vn_team') {
    return {
      label: lang === 'ar' ? '● عامل · WORKER' : '● WORKER · عامل',
      bg1: '#991b1b',
      bg2: '#ff3b1f',
      fg: '#ffffff',
      border: '#ff8a75',
    };
  }
  return {
    label: lang === 'ar' ? 'مستخدم · USER' : 'USER · مستخدم',
    bg1: '#27272a',
    bg2: '#3f3f46',
    fg: '#e4e4e7',
    border: 'rgba(255,255,255,0.22)',
  };
}

function drawBackground(
  ctx: CanvasRenderingContext2D,
  bannerImg: HTMLImageElement | null,
): void {
  ctx.fillStyle = '#0b0b0d';
  ctx.fillRect(0, 0, CARD_W, CARD_H);

  if (bannerImg) {
    const srcRatio = bannerImg.naturalWidth / Math.max(1, bannerImg.naturalHeight);
    const dstRatio = CARD_W / CARD_H;
    let sx = 0;
    let sy = 0;
    let sw = bannerImg.naturalWidth;
    let sh = bannerImg.naturalHeight;
    if (srcRatio > dstRatio) {
      sw = bannerImg.naturalHeight * dstRatio;
      sx = (bannerImg.naturalWidth - sw) / 2;
    } else {
      sh = bannerImg.naturalWidth / dstRatio;
      sy = (bannerImg.naturalHeight - sh) / 2;
    }
    ctx.save();
    ctx.globalAlpha = 0.55;
    ctx.drawImage(bannerImg, sx, sy, sw, sh, 0, 0, CARD_W, CARD_H);
    ctx.restore();
  }

  // Cinematic dark vignette + crimson glow
  const vig = ctx.createLinearGradient(0, 0, CARD_W, CARD_H);
  vig.addColorStop(0, 'rgba(11,11,13,0.92)');
  vig.addColorStop(0.55, 'rgba(11,11,13,0.72)');
  vig.addColorStop(1, 'rgba(11,11,13,0.94)');
  ctx.fillStyle = vig;
  ctx.fillRect(0, 0, CARD_W, CARD_H);

  const glow = ctx.createRadialGradient(CARD_W * 0.85, CARD_H * 0.18, 20, CARD_W * 0.85, CARD_H * 0.18, 460);
  glow.addColorStop(0, 'rgba(255,59,31,0.42)');
  glow.addColorStop(1, 'rgba(255,59,31,0)');
  ctx.fillStyle = glow;
  ctx.fillRect(0, 0, CARD_W, CARD_H);

  // Subtle architectural frame
  ctx.strokeStyle = 'rgba(255,255,255,0.12)';
  ctx.lineWidth = 2;
  roundRectPath(ctx, 28, 28, CARD_W - 56, CARD_H - 56, 28);
  ctx.stroke();

  // Accent bar at top edge
  const bar = ctx.createLinearGradient(28, 0, CARD_W - 28, 0);
  bar.addColorStop(0, '#ff3b1f');
  bar.addColorStop(0.5, '#f59e0b');
  bar.addColorStop(1, 'rgba(255,59,31,0)');
  ctx.fillStyle = bar;
  ctx.fillRect(60, 28, 420, 5);
}

function drawFooter(ctx: CanvasRenderingContext2D, ctaLabel: string): void {
  // Bottom link pill integrated into the artwork like a paid social ad
  const pillY = CARD_H - 118;
  roundRectPath(ctx, 64, pillY, CARD_W - 128, 66, 18);
  ctx.fillStyle = 'rgba(21,21,24,0.88)';
  ctx.fill();
  ctx.strokeStyle = 'rgba(255,59,31,0.55)';
  ctx.lineWidth = 1.5;
  ctx.stroke();

  // Left: integrated domain URL
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 22px "Space Grotesk", "Cairo", sans-serif';
  ctx.textBaseline = 'middle';
  ctx.textAlign = 'left';
  ctx.fillText(`🔗  ${SHARE_DOMAIN}`, 92, pillY + 33);

  // Right: ad-style CTA chip
  const ctaW = 240;
  roundRectPath(ctx, CARD_W - 64 - ctaW - 12, pillY + 11, ctaW, 44, 12);
  const ctaGrad = ctx.createLinearGradient(CARD_W - 64 - ctaW, 0, CARD_W - 64, 0);
  ctaGrad.addColorStop(0, '#ff3b1f');
  ctaGrad.addColorStop(1, '#d9260f');
  ctx.fillStyle = ctaGrad;
  ctx.fill();

  ctx.fillStyle = '#ffffff';
  ctx.font = '700 18px "Plus Jakarta Sans", "Cairo", sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText(ctaLabel, CARD_W - 64 - ctaW / 2 - 12, pillY + 33);
}

function drawBrandHeader(ctx: CanvasRenderingContext2D): void {
  roundRectPath(ctx, 64, 58, 48, 48, 12);
  ctx.fillStyle = '#ff3b1f';
  ctx.fill();
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 22px "Space Grotesk", sans-serif';
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.fillText('VN', 88, 83);

  ctx.textAlign = 'left';
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 24px "Space Grotesk", sans-serif';
  ctx.fillText('VN', 128, 83);
  ctx.fillStyle = '#ff3b1f';
  ctx.fillText('DIGITAL', 166, 83);

  ctx.textAlign = 'right';
  ctx.fillStyle = '#a1a1aa';
  ctx.font = '600 15px "Plus Jakarta Sans", sans-serif';
  ctx.fillText('CREATE. CONNECT. INSPIRE.', CARD_W - 64, 83);
}

export async function generateProfileShareCard(
  profile: PublicProfile,
  lang: LanguageCode,
): Promise<string> {
  const canvas = document.createElement('canvas');
  canvas.width = CARD_W;
  canvas.height = CARD_H;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('Canvas unavailable.');

  const [bannerImg, avatarImg] = await Promise.all([
    loadImage(profile.bannerDataUrl ?? ''),
    loadImage(profile.avatarDataUrl ?? ''),
  ]);

  drawBackground(ctx, bannerImg);
  drawBrandHeader(ctx);

  // Avatar circle
  const avX = 160;
  const avY = 278;
  const avR = 96;
  ctx.save();
  ctx.beginPath();
  ctx.arc(avX, avY, avR + 6, 0, Math.PI * 2);
  const ringGrad = ctx.createLinearGradient(avX - avR, avY - avR, avX + avR, avY + avR);
  if (profile.verificationLevel === 'vn_owner') {
    ringGrad.addColorStop(0, '#f59e0b');
    ringGrad.addColorStop(0.5, '#ff3b1f');
    ringGrad.addColorStop(1, '#fde68a');
  } else if (profile.verificationLevel === 'vn_admin') {
    ringGrad.addColorStop(0, '#94a3b8');
    ringGrad.addColorStop(0.5, '#ffffff');
    ringGrad.addColorStop(1, '#64748b');
  } else {
    ringGrad.addColorStop(0, '#ff3b1f');
    ringGrad.addColorStop(1, '#52525b');
  }
  ctx.fillStyle = ringGrad;
  ctx.fill();

  ctx.beginPath();
  ctx.arc(avX, avY, avR, 0, Math.PI * 2);
  ctx.clip();
  if (avatarImg) {
    ctx.drawImage(avatarImg, avX - avR, avY - avR, avR * 2, avR * 2);
  } else {
    ctx.fillStyle = '#1c1c21';
    ctx.fillRect(avX - avR, avY - avR, avR * 2, avR * 2);
    const initials = profile.fullName
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((s) => s[0]?.toUpperCase() ?? '')
      .join('') || 'VN';
    ctx.fillStyle = '#ffffff';
    ctx.font = '700 62px "Space Grotesk", "Cairo", sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(initials, avX, avY);
  }
  ctx.restore();

  // Right column details
  const tx = 296;
  const maxW = CARD_W - tx - 64;
  const badge = badgeMeta(profile.verificationLevel, lang);

  ctx.font = '700 18px "Plus Jakarta Sans", "Cairo", sans-serif';
  const badgeW = Math.max(190, ctx.measureText(badge.label).width + 38);
  roundRectPath(ctx, tx, 178, badgeW, 40, 20);
  const bg = ctx.createLinearGradient(tx, 178, tx + badgeW, 218);
  bg.addColorStop(0, badge.bg1);
  bg.addColorStop(1, badge.bg2);
  ctx.fillStyle = bg;
  ctx.fill();
  ctx.strokeStyle = badge.border;
  ctx.lineWidth = 1.5;
  ctx.stroke();

  ctx.fillStyle = badge.fg;
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText(badge.label, tx + 19, 199);

  // Full name
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 50px "Space Grotesk", "Cairo", sans-serif';
  ctx.fillText(profile.fullName.slice(0, 28), tx, 266);

  // Role & location
  ctx.fillStyle = '#ff6b52';
  ctx.font = '600 24px "Plus Jakarta Sans", "Cairo", sans-serif';
  ctx.fillText(`${profile.specialization}  ·  ${profile.country}`, tx, 316);

  // Headline / CV excerpt
  const excerpt = (profile.cvSummary || profile.headline || profile.bio || '').trim();
  ctx.fillStyle = '#d4d4d8';
  ctx.font = '400 22px "Plus Jakarta Sans", "Cairo", sans-serif';
  const lines = wrapLines(
    ctx,
    excerpt || 'Verified creative professional on VN DIGITAL global network.',
    maxW,
    2,
  );
  lines.forEach((l, i) => ctx.fillText(l, tx, 368 + i * 32));

  // Skills chips
  const skills = profile.skills.slice(0, 4);
  let chipX = tx;
  ctx.font = '600 16px "Plus Jakarta Sans", "Cairo", sans-serif';
  skills.forEach((skill) => {
    const w = ctx.measureText(skill).width + 26;
    if (chipX + w > CARD_W - 64) return;
    roundRectPath(ctx, chipX, 434, w, 34, 17);
    ctx.fillStyle = 'rgba(255,255,255,0.09)';
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.2)';
    ctx.lineWidth = 1;
    ctx.stroke();
    ctx.fillStyle = '#f4f4f5';
    ctx.fillText(skill, chipX + 13, 452);
    chipX += w + 10;
  });

  drawFooter(ctx, lang === 'ar' ? 'زيارة البروفايل ↗' : 'VIEW PROFILE ↗');
  return canvas.toDataURL('image/png');
}

export async function generatePostShareCard(
  post: FeedPost,
  authorAvatarUrl: string | undefined,
  coverImageUrl: string | undefined,
  lang: LanguageCode,
): Promise<string> {
  const canvas = document.createElement('canvas');
  canvas.width = CARD_W;
  canvas.height = CARD_H;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('Canvas unavailable.');

  const [bannerImg, avatarImg] = await Promise.all([
    loadImage(coverImageUrl ?? ''),
    loadImage(authorAvatarUrl ?? ''),
  ]);

  drawBackground(ctx, bannerImg);
  drawBrandHeader(ctx);

  const badge = badgeMeta(post.authorVerification, lang);
  // Post type pill
  roundRectPath(ctx, 64, 146, 200, 36, 18);
  ctx.fillStyle = 'rgba(255,59,31,0.22)';
  ctx.fill();
  ctx.strokeStyle = '#ff3b1f';
  ctx.lineWidth = 1.2;
  ctx.stroke();
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 15px "Plus Jakarta Sans", sans-serif';
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText(post.postType.replace('_', ' ').toUpperCase(), 84, 165);

  // Title
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 46px "Space Grotesk", "Cairo", sans-serif';
  const titleLines = wrapLines(ctx, post.title, CARD_W - 128, 2);
  titleLines.forEach((l, i) => ctx.fillText(l, 64, 232 + i * 56));

  // Body excerpt
  const bodyY = 232 + titleLines.length * 56 + 18;
  ctx.fillStyle = '#d4d4d8';
  ctx.font = '400 24px "Plus Jakarta Sans", "Cairo", sans-serif';
  const bodyLines = wrapLines(ctx, post.body, CARD_W - 128, 2);
  bodyLines.forEach((l, i) => ctx.fillText(l, 64, bodyY + i * 34));

  // Author row above footer
  const ay = 442;
  ctx.save();
  ctx.beginPath();
  ctx.arc(92, ay, 28, 0, Math.PI * 2);
  ctx.clip();
  if (avatarImg) {
    ctx.drawImage(avatarImg, 64, ay - 28, 56, 56);
  } else {
    ctx.fillStyle = '#27272a';
    ctx.fillRect(64, ay - 28, 56, 56);
    ctx.fillStyle = '#ffffff';
    ctx.font = '700 20px "Space Grotesk", sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText((post.authorName[0] ?? 'V').toUpperCase(), 92, ay + 1);
  }
  ctx.restore();

  ctx.textAlign = 'left';
  ctx.fillStyle = '#ffffff';
  ctx.font = '700 22px "Plus Jakarta Sans", "Cairo", sans-serif';
  ctx.fillText(`${post.authorName}   ·   ${badge.label}`, 136, ay - 8);
  ctx.fillStyle = '#a1a1aa';
  ctx.font = '500 17px "Plus Jakarta Sans", "Cairo", sans-serif';
  ctx.fillText(`@${post.authorUsername}  ·  ${post.category}`, 136, ay + 18);

  drawFooter(ctx, lang === 'ar' ? 'افتح في VN DIGITAL ↗' : 'OPEN ON VN ↗');
  return canvas.toDataURL('image/png');
}

export async function dataUrlToPngFile(dataUrl: string, filename: string): Promise<File> {
  const res = await fetch(dataUrl);
  const blob = await res.blob();
  return new File([blob], filename, { type: 'image/png' });
}

export async function shareCardNative(
  dataUrl: string,
  filename: string,
  title: string,
  text: string,
): Promise<'shared' | 'fallback'> {
  try {
    const file = await dataUrlToPngFile(dataUrl, filename);
    const nav = navigator as Navigator & {
      canShare?: (data: ShareData) => boolean;
    };
    if (nav.share && (!nav.canShare || nav.canShare({ files: [file] }))) {
      await nav.share({
        title,
        text: `${text}\n${SHARE_URL}`,
        files: [file],
      });
      return 'shared';
    }
  } catch (err) {
    if (err instanceof Error && err.name === 'AbortError') return 'shared';
  }
  return 'fallback';
}

export function downloadCardPng(dataUrl: string, filename: string): void {
  const a = document.createElement('a');
  a.href = dataUrl;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
}

export { SHARE_URL };
