const AVATAR_MAX_DIM = 160;
const AVATAR_MAX_CHARS = 115_000;
const BANNER_MAX_W = 640;
const BANNER_MAX_H = 260;
const BANNER_MAX_CHARS = 240_000;

function readFileAsImage(file: File): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Could not read image file.'));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error('Invalid image file.'));
      img.onload = () => resolve(img);
      img.src = String(reader.result ?? '');
    };
    reader.readAsDataURL(file);
  });
}

function encodeResized(
  img: HTMLImageElement,
  targetW: number,
  targetH: number,
  maxChars: number,
  cover: boolean,
): string {
  const canvas = document.createElement('canvas');
  canvas.width = targetW;
  canvas.height = targetH;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('Canvas is unavailable in this browser.');

  ctx.fillStyle = '#0b0b0d';
  ctx.fillRect(0, 0, targetW, targetH);

  const srcRatio = img.naturalWidth / Math.max(1, img.naturalHeight);
  const dstRatio = targetW / targetH;
  let sx = 0;
  let sy = 0;
  let sw = img.naturalWidth;
  let sh = img.naturalHeight;

  if (cover) {
    if (srcRatio > dstRatio) {
      sw = Math.round(img.naturalHeight * dstRatio);
      sx = Math.round((img.naturalWidth - sw) / 2);
    } else {
      sh = Math.round(img.naturalWidth / dstRatio);
      sy = Math.round((img.naturalHeight - sh) / 2);
    }
  }

  ctx.drawImage(img, sx, sy, sw, sh, 0, 0, targetW, targetH);

  let quality = 0.82;
  let dataUrl = canvas.toDataURL('image/jpeg', quality);
  while (dataUrl.length > maxChars && quality > 0.35) {
    quality -= 0.1;
    dataUrl = canvas.toDataURL('image/jpeg', quality);
  }
  if (dataUrl.length > maxChars) {
    throw new Error('Image is still too large after compression. Choose a simpler image.');
  }
  return dataUrl;
}

export async function compressAvatarFile(file: File): Promise<string> {
  if (!file.type.startsWith('image/')) {
    throw new Error('Please choose a valid image file.');
  }
  const img = await readFileAsImage(file);
  return encodeResized(img, AVATAR_MAX_DIM, AVATAR_MAX_DIM, AVATAR_MAX_CHARS, true);
}

export async function compressBannerFile(file: File): Promise<string> {
  if (!file.type.startsWith('image/')) {
    throw new Error('Please choose a valid image file.');
  }
  const img = await readFileAsImage(file);
  return encodeResized(img, BANNER_MAX_W, BANNER_MAX_H, BANNER_MAX_CHARS, true);
}
