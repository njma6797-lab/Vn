export const DISCIPLINE_FILTERS = [
  'All',
  'Motion Graphics',
  'UI/UX',
  'Direction',
  'Copywriting',
] as const;

export type DisciplineFilter = (typeof DISCIPLINE_FILTERS)[number];

export const PORTFOLIO_DISCIPLINE_FILTERS = [
  'All',
  'Motion Graphics',
  'UI/UX',
  'Direction',
  'Copywriting',
  'Advertising',
  'Branding',
  'Photography',
] as const;

export type PortfolioDisciplineFilter = (typeof PORTFOLIO_DISCIPLINE_FILTERS)[number];

/**
 * Normalizes English & Arabic text so users don't have to type exact spelling,
 * accents, punctuation, or diacritics to match professionals, tags, or projects.
 */
export function normalizeSearchText(input: string): string {
  return input
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    // Arabic diacritics & tatweel
    .replace(/[\u0617-\u061A\u064B-\u0652\u0640]/g, '')
    // Normalize common Arabic letter variants
    .replace(/[أإآٱ]/g, 'ا')
    .replace(/ى/g, 'ي')
    .replace(/ة/g, 'ه')
    .replace(/ؤ/g, 'و')
    .replace(/ئ/g, 'ي')
    .replace(/[^a-z0-9\u0600-\u06ff\s/+]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function isSubsequence(needle: string, haystack: string): boolean {
  if (needle.length < 2) return false;
  let i = 0;
  for (let j = 0; j < haystack.length && i < needle.length; j += 1) {
    if (haystack[j] === needle[i]) i += 1;
  }
  return i === needle.length;
}

function editDistanceAtMostOne(a: string, b: string): boolean {
  if (Math.abs(a.length - b.length) > 1) return false;
  let diffs = 0;
  let i = 0;
  let j = 0;
  while (i < a.length && j < b.length) {
    if (a[i] === b[j]) {
      i += 1;
      j += 1;
    } else {
      diffs += 1;
      if (diffs > 1) return false;
      if (a.length > b.length) i += 1;
      else if (b.length > a.length) j += 1;
      else {
        i += 1;
        j += 1;
      }
    }
  }
  if (i < a.length || j < b.length) diffs += 1;
  return diffs <= 1;
}

const SYNONYM_GROUPS: string[][] = [
  ['motion', 'motion graphics', 'animation', '3d', 'after effects', 'cinema 4d', 'video', 'موشن', 'حركة', 'انيميشن'],
  ['ui', 'ux', 'ui/ux', 'uiux', 'figma', 'product design', 'web design', 'واجهة', 'تجربة مستخدم'],
  ['direction', 'director', 'creative director', 'art director', 'film director', 'اخراج', 'مخرج'],
  ['copywriting', 'copywriter', 'scriptwriter', 'writer', 'content', 'كتابة', 'محتوى', 'نصوص'],
  ['branding', 'brand', 'identity', 'logo', 'packaging', 'هوية', 'براند'],
  ['advertising', 'ads', 'campaign', 'marketing', 'اعلان', 'حملة', 'تسويق'],
  ['photography', 'photographer', 'photo', 'retouch', 'تصوير', 'مصور'],
];

function expandTokenSynonyms(token: string): string[] {
  const expanded = new Set([token]);
  for (const group of SYNONYM_GROUPS) {
    if (group.some((term) => term === token || term.includes(token) || (token.length >= 3 && token.includes(term)))) {
      for (const term of group) expanded.add(normalizeSearchText(term));
    }
  }
  return Array.from(expanded);
}

/**
 * Flexible multi-token + typo-tolerant + synonym-aware search matcher.
 */
export function fuzzyMatches(query: string, ...fields: Array<string | undefined>): boolean {
  const qNorm = normalizeSearchText(query);
  if (!qNorm) return true;
  const hay = normalizeSearchText(fields.filter(Boolean).join(' '));
  if (!hay) return false;
  if (hay.includes(qNorm)) return true;

  const hayWords = hay.split(' ').filter(Boolean);
  const tokens = qNorm.split(' ').filter(Boolean);

  return tokens.every((token) => {
    const candidates = expandTokenSynonyms(token);
    return candidates.some((cand) => {
      if (hay.includes(cand)) return true;
      if (cand.length >= 4 && hayWords.some((w) => w.length >= 3 && editDistanceAtMostOne(cand, w))) {
        return true;
      }
      if (cand.length >= 3 && hayWords.some((w) => w.startsWith(cand.slice(0, 3)) && isSubsequence(cand, w))) {
        return true;
      }
      return false;
    });
  });
}

export function matchesDiscipline(filter: string, ...fields: Array<string | undefined>): boolean {
  if (!filter || filter === 'All') return true;
  const hay = normalizeSearchText(fields.filter(Boolean).join(' '));
  switch (filter) {
    case 'Motion Graphics':
      return /(motion|animat|3d|after effects|cinema 4d|vfx|video|موشن|حركه|انيميشن)/.test(hay);
    case 'UI/UX':
      return /(ui|ux|figma|product design|interface|web design|wireframe|prototype|واجهه|تجربه مستخدم)/.test(hay);
    case 'Direction':
      return /(director|direction|art director|creative director|campaign lead|اخراج|مخرج)/.test(hay);
    case 'Copywriting':
      return /(copywrit|scriptwrit|writer|content|storytell|caption|كتابه|محتوي|نصوص)/.test(hay);
    case 'Advertising':
      return /(advert|campaign|marketing|media buy|growth|اعلان|حمله|تسويق)/.test(hay);
    case 'Branding':
      return /(brand|identity|logo|packaging|typography|هويه|براند)/.test(hay);
    case 'Photography':
      return /(photo|retouch|studio|editorial|shoot|تصوير|مصور)/.test(hay);
    default:
      return hay.includes(normalizeSearchText(filter));
  }
}
