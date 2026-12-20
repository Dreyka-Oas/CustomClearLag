/** Everything the site needs to know about the mod, apart from its pages (content/) and its colours (app/theme.css). */
export const mod = {
  name: 'Custom Clear Lag',
  modrinth: 'custom-clear-lag',
  github: 'CustomClearLag',
  licence: 'MIT',
  /** Address of the site: Worker name of wrangler.jsonc, then the account's subdomain. */
  site: 'https://custom-clear-lag.persodreykaoas.workers.dev',
  /** Cloudflare Web Analytics token, public by nature; site-template/publish.py writes it. */
  analytics: '0717e75f8d604e47b415d58ad59747dc',
  /** Google Search Console, HTML tag method: the content of its tag. Kept, or the site is no longer his there. */
  google: 'SYeOheDbFy4HtJvZWGavtLYdtWgPxfjJDl5CVWm0KHs',
  /** Modrinth and CurseForge buttons: shown once both carry the version the pages describe. */
  published: false,
  /** Colour of the phone's browser bar: the two page backgrounds of app/theme.css. */
  bar: { light: '#e8f3ec', dark: '#1a2f27' },
  /** Labels on the left and right of every before/after film. */
  compare: { fr: ['Sans le mod', 'Avec le mod'], en: ['Without the mod', 'With the mod'] },
  /** The mod's own CurseForge page; without one the button opens the author's page. */
  curseforge: 'https://www.curseforge.com/minecraft/mc-mods/custom-clear-lag' as string | undefined,
};
