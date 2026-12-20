'use client';
import { IconLanguage } from '@tabler/icons-react';
import { usePathname } from 'next/navigation';

// A plain link to the same page in the other language: the two languages have their own root layout.
export function LanguageLink({ lang }: { lang: 'fr' | 'en' }) {
  const path = usePathname();
  const href = lang === 'fr' ? `/en${path === '/' ? '' : path}` : path.replace(/^\/en/, '') || '/';
  return (
    <a href={href} hrefLang={lang === 'fr' ? 'en' : 'fr'} className="flex min-h-11 items-center gap-2 px-2 text-sm font-medium hover:text-fd-primary">
      <IconLanguage stroke={1.75} className="size-5" aria-hidden="true" />
      {lang === 'fr' ? 'English' : 'Français'}
    </a>
  );
}
