import type { Metadata, Viewport } from 'next';
import { fr } from '@fumadocs/language/fr';
import { i18nProvider, uiTranslations } from 'fumadocs-ui/i18n';
import { DocsLayout } from 'fumadocs-ui/layouts/docs';
import type { ReactNode } from 'react';
import { LanguageLink } from '@/components/language-link';
import { Provider } from '@/components/provider';
import { mod } from '@/mod';
import { i18n, type Lang, siteUrl } from './site';
import { source } from './source';
import '@/app/global.css';

const translations = i18n.translations().extend(uiTranslations()).preset('fr', fr());

export const viewport: Viewport = {
  colorScheme: 'light dark',
  themeColor: [
    { media: '(prefers-color-scheme: light)', color: mod.bar.light },
    { media: '(prefers-color-scheme: dark)', color: mod.bar.dark },
  ],
};

export const metadata: Metadata = {
  metadataBase: new URL(siteUrl),
  title: { default: mod.name, template: `%s | ${mod.name}` },
  icons: '/assets/img/icon.png',
  verification: mod.google ? { google: mod.google } : undefined,
};

export function Root({ lang, children }: { lang: Lang; children: ReactNode }) {
  return (
    <html lang={lang} suppressHydrationWarning>
      <body>
        <Provider i18n={i18nProvider(translations, lang)}>
          <DocsLayout
            tree={source.getPageTree(lang)}
            nav={{
              url: lang === 'fr' ? '/' : '/en',
              title: (
                <>
                  <img src="/assets/img/icon.png" width={32} height={32} alt="" className="rounded-sm" />
                  <span className="font-display text-lg font-bold">{mod.name}</span>
                </>
              ),
            }}
            themeSwitch={{ enabled: false }}
            slots={{ languageSelect: false }}
            sidebar={{ footer: <LanguageLink lang={lang} /> }}
          >
            {children}
          </DocsLayout>
        </Provider>
        {mod.analytics && <script defer src="https://static.cloudflareinsights.com/beacon.min.js" data-cf-beacon={JSON.stringify({ token: mod.analytics })} />}
      </body>
    </html>
  );
}
