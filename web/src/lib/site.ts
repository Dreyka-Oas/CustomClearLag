import { defineI18n } from 'fumadocs-core/i18n';
import { mod } from '@/mod';

// French is served without a prefix, English under /en.
export const i18n = defineI18n({ defaultLanguage: 'fr', languages: ['fr', 'en'], hideLocale: 'default-locale' });
export type Lang = 'fr' | 'en';

export const siteUrl = mod.site;

const repo = `https://github.com/Dreyka-Oas/${mod.github}`;

export const links = {
  modrinth: `https://modrinth.com/mod/${mod.modrinth}`,
  curseforge: mod.curseforge ?? 'https://www.curseforge.com/members/dreykaoas_official/projects',
  github: repo,
  issues: `${repo}/issues`,
  youtube: 'https://www.youtube.com/@OasWork',
  tiktok: 'https://www.tiktok.com/@dreyka_oas',
  x: 'https://x.com/DreykaOW',
  reddit: 'https://www.reddit.com/user/Dreyka-Oas/',
  linktree: 'https://linktr.ee/Dreyka_Oas',
  patreon: 'https://www.patreon.com/DreykaOas',
  author: 'https://modrinth.com/user/DreykaOas',
};

/** The same page in each language, as search engines want it. */
export function languages(slugs: string[]) {
  const path = `/${slugs.join('/')}`;
  return { fr: path, en: `/en${path === '/' ? '' : path}`, 'x-default': path };
}
