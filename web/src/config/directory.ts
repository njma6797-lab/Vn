export const OFFICIAL_DOMAIN = 'https://vndigital.duckdns.org';
export const OWNER_EMAIL = 'njma6797@gmail.com';
export const RELEASES_URL = 'https://github.com/njma6797-lab/Vn/releases/latest';

export const CREATIVE_CATEGORIES: Record<string, string[]> = {
  'Digital Marketing': [
    'Digital Marketing Specialist',
    'Social Media Manager',
    'Media Buyer',
    'Performance Marketer',
    'SEO Specialist',
    'Marketing Strategist',
    'Growth Marketer',
    'Marketing Analyst',
  ],
  'Creative Advertising': [
    'Creative Director',
    'Advertising Specialist',
    'Creative Strategist',
    'Campaign Manager',
    'Art Director',
    'Copywriter',
    'Brand Strategist',
  ],
  Design: [
    'Graphic Designer',
    'UI/UX Designer',
    'Web Designer',
    'Motion Designer',
    'Brand Identity Designer',
    'Illustrator',
    '3D Designer',
  ],
  Photography: [
    'Photographer',
    'Product Photographer',
    'Fashion Photographer',
    'Commercial Photographer',
    'Photo Editor',
    'Retoucher',
  ],
  'Video & Content': [
    'Video Editor',
    'Videographer',
    'Content Creator',
    'Video Producer',
    'Creative Producer',
    'Scriptwriter',
  ],
};

export const ALL_CATEGORY_NAMES = Object.keys(CREATIVE_CATEGORIES);
export const ALL_SPECIALIZATIONS = Object.values(CREATIVE_CATEGORIES).flat();

export const PORTFOLIO_FILTERS = [
  'All',
  'Advertising',
  'UI/UX',
  'Motion',
  'Branding',
  'Photography',
] as const;

export type PortfolioFilter = (typeof PORTFOLIO_FILTERS)[number];

export const COUNTRIES = [
  'United Kingdom',
  'United Arab Emirates',
  'United States',
  'Saudi Arabia',
  'Germany',
  'France',
  'Netherlands',
  'Canada',
  'Japan',
  'Singapore',
  'Spain',
  'Italy',
  'Egypt',
  'Jordan',
  'Qatar',
  'Kuwait',
  'Australia',
  'Switzerland',
  'Sweden',
];

export const QUICK_ROLE_FILTERS = [
  'Creative Director',
  'UI/UX Designer',
  'Brand Identity Designer',
  'Motion Designer',
  'Performance Marketer',
  'Commercial Photographer',
  'Video Producer',
];

export const PROJECT_IMAGE_KEYS = [
  { key: 'branding', label: 'Branding', path: './assets/images/branding.jpg' },
  { key: 'campaign', label: 'Campaign', path: './assets/images/campaign.jpg' },
  { key: 'digital', label: 'Digital / Motion', path: './assets/images/digital.jpg' },
  { key: 'cover', label: 'VN Editorial Cover', path: './assets/og/vn-social-cover.png' },
] as const;

export function resolveImageKey(key?: string): string {
  const match = PROJECT_IMAGE_KEYS.find((item) => item.key === key);
  return match ? match.path : './assets/images/branding.jpg';
}

export function matchesPortfolioFilter(category: string, title: string, skills: string[], filter: PortfolioFilter): boolean {
  if (filter === 'All') return true;
  const hay = `${category} ${title} ${skills.join(' ')}`.toLowerCase();
  switch (filter) {
    case 'Advertising':
      return hay.includes('advert') || hay.includes('campaign') || hay.includes('marketing') || hay.includes('copy');
    case 'UI/UX':
      return hay.includes('ui') || hay.includes('ux') || hay.includes('web') || hay.includes('product design') || hay.includes('figma');
    case 'Motion':
      return hay.includes('motion') || hay.includes('video') || hay.includes('3d') || hay.includes('animation') || hay.includes('cinema');
    case 'Branding':
      return hay.includes('brand') || hay.includes('identity') || hay.includes('design') || hay.includes('packaging');
    case 'Photography':
      return hay.includes('photo') || hay.includes('retouch') || hay.includes('studio');
    default:
      return true;
  }
}
