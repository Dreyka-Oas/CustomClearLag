import { IconBrandGithub, IconBrandLinktree, IconBrandPatreon, IconBrandReddit, IconBrandTiktok, IconBrandX, IconBrandYoutube, IconBug } from '@tabler/icons-react';
import type { ReactNode } from 'react';
import { type Lang, links } from '@/lib/site';
import { mod } from '@/mod';

// Logos from Simple Icons (CC0): Tabler has neither of these two.
const logos = {
  modrinth: 'M12.252.004a11.78 11.768 0 0 0-8.92 3.73 11 10.999 0 0 0-2.17 3.11 11.37 11.359 0 0 0-1.16 5.169c0 1.42.17 2.5.6 3.77.24.759.77 1.899 1.17 2.529a12.3 12.298 0 0 0 8.85 5.639c.44.05 2.54.07 2.76.02.2-.04.22.1-.26-1.7l-.36-1.37-1.01-.06a8.5 8.489 0 0 1-5.18-1.8 5.34 5.34 0 0 1-1.3-1.26c0-.05.34-.28.74-.5a37.572 37.545 0 0 1 2.88-1.629c.03 0 .5.45 1.06.98l1 .97 2.07-.43 2.06-.43 1.47-1.47c.8-.8 1.48-1.5 1.48-1.52 0-.09-.42-1.63-.46-1.7-.04-.06-.2-.03-1.02.18-.53.13-1.2.3-1.45.4l-.48.15-.53.53-.53.53-.93.1-.93.07-.52-.5a2.7 2.7 0 0 1-.96-1.7l-.13-.6.43-.57c.68-.9.68-.9 1.46-1.1.4-.1.65-.2.83-.33.13-.099.65-.579 1.14-1.069l.9-.9-.7-.7-.7-.7-1.95.54c-1.07.3-1.96.53-1.97.53-.03 0-2.23 2.48-2.63 2.97l-.29.35.28 1.03c.16.56.3 1.16.31 1.34l.03.3-.34.23c-.37.23-2.22 1.3-2.84 1.63-.36.2-.37.2-.44.1-.08-.1-.23-.6-.32-1.03-.18-.86-.17-2.75.02-3.73a8.84 8.839 0 0 1 7.9-6.93c.43-.03.77-.08.78-.1.06-.17.5-2.999.47-3.039-.01-.02-.1-.02-.2-.03Zm3.68.67c-.2 0-.3.1-.37.38-.06.23-.46 2.42-.46 2.52 0 .04.1.11.22.16a8.51 8.499 0 0 1 2.99 2 8.38 8.379 0 0 1 2.16 3.449 6.9 6.9 0 0 1 .4 2.8c0 1.07 0 1.27-.1 1.73a9.37 9.369 0 0 1-1.76 3.769c-.32.4-.98 1.06-1.37 1.38-.38.32-1.54 1.1-1.7 1.14-.1.03-.1.06-.07.26.03.18.64 2.56.7 2.78l.06.06a12.07 12.058 0 0 0 7.27-9.4c.13-.77.13-2.58 0-3.4a11.96 11.948 0 0 0-5.73-8.578c-.7-.42-2.05-1.06-2.25-1.06Z',
  curseforge: 'M18.326 9.2145S23.2261 8.4418 24 6.1882h-7.5066V4.4H0l2.0318 2.3576V9.173s5.1267-.2665 7.1098 1.2372c2.7146 2.516-3.053 5.917-3.053 5.917L5.0995 19.6c1.5465-1.4726 4.494-3.3775 9.8983-3.2857-2.0565.65-4.1245 1.6651-5.7344 3.2857h10.9248l-1.0288-3.2726s-7.918-4.6688-.8336-7.1127z',
};

function Logo({ name }: { name: keyof typeof logos }) {
  return (
    <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
      <path d={logos[name]} />
    </svg>
  );
}

const text = {
  fr: { get: 'Télécharger', follow: 'Suivre', give: 'Soutenir', bug: 'Signaler un problème', by: `${mod.name}, par`, licence: `sous licence ${mod.licence}.`, mojang: 'Minecraft est une marque de Mojang. Ce mod n’est ni fait ni soutenu par Mojang.' },
  en: { get: 'Download', follow: 'Follow', give: 'Support', bug: 'Report a problem', by: `${mod.name}, by`, licence: `under the ${mod.licence} license.`, mojang: 'Minecraft is a trademark of Mojang. This mod is neither made nor endorsed by Mojang.' },
};

type Place = { name: string | Record<Lang, string>; logo: ReactNode; href: string; look?: string };

const brand = { stroke: 1.75, 'aria-hidden': true } as const;

const places: Record<'get' | 'follow' | 'give', Place[]> = {
  get: [
    ...(mod.published ? [
    { name: 'Modrinth', logo: <Logo name="modrinth" />, href: links.modrinth, look: 'block-button-main' },
    { name: 'CurseForge', logo: <Logo name="curseforge" />, href: links.curseforge },
    ] : []),
    { name: 'GitHub', logo: <IconBrandGithub {...brand} />, href: links.github },
  ],
  follow: [
    { name: 'YouTube', logo: <IconBrandYoutube {...brand} />, href: links.youtube },
    { name: 'TikTok', logo: <IconBrandTiktok {...brand} />, href: links.tiktok },
    { name: 'X', logo: <IconBrandX {...brand} />, href: links.x },
    { name: 'Reddit', logo: <IconBrandReddit {...brand} />, href: links.reddit },
    { name: { fr: 'Tous mes liens', en: 'All my links' }, logo: <IconBrandLinktree {...brand} />, href: links.linktree },
  ],
  give: [
    { name: 'Patreon', logo: <IconBrandPatreon {...brand} />, href: links.patreon, look: 'block-button-second' },
  ],
};

export function Buttons({ lang }: { lang: Lang }) {
  const t = text[lang];
  return (
    <div className="not-prose my-6 grid gap-4">
      {(['get', 'follow', 'give'] as const).map((group) => (
        <div key={group} role="group" aria-label={t[group]} className="grid gap-2 sm:grid-cols-[6.5rem_1fr] sm:gap-3">
          <span className="text-sm font-semibold text-fd-muted-foreground sm:pt-3.5">{t[group]}</span>
          <div className="grid grid-cols-2 gap-3 sm:flex sm:flex-wrap">
            {places[group].map((place) => <a key={place.href} href={place.href} className={`block-button ${place.look ?? ''}`}>{place.logo}{typeof place.name === 'string' ? place.name : place.name[lang]}</a>)}
          </div>
        </div>
      ))}
    </div>
  );
}

export function PageEnd({ lang }: { lang: Lang }) {
  const t = text[lang];
  return (
    <footer className="mt-10 border-t pt-4 text-sm text-fd-muted-foreground">
      <Buttons lang={lang} />
      <a href={links.issues} className="inline-flex min-h-11 items-center gap-2 font-medium text-fd-foreground hover:text-fd-primary"><IconBug stroke={1.75} className="size-5" aria-hidden="true" />{t.bug}</a>
      <p className="mt-2">{t.by} <a href={links.author} className="underline">Dreyka Oas</a>, {t.licence} {t.mojang}</p>
    </footer>
  );
}
