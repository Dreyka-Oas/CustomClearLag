'use client';
import Markdown, { type Components } from 'react-markdown';
import { gamesOf, type Release } from '@/lib/releases';
import { type Lang, links } from '@/lib/site';
import { useReleases } from './releases';

const text = {
  fr: { empty: 'La liste est sur Modrinth.', bare: 'Aucun texte publié pour cette version.' },
  en: { empty: 'The list is on Modrinth.', bare: 'No text was published for this version.' },
};

// Published texts start at any title level: all of them go under the version's own title.
const parts: Components = {
  h1: 'h3', h2: 'h3', h3: 'h4', h4: 'h5', h5: 'h6',
  img: () => null,
};

/** One entry per mod version: its files for each loader come as separate releases. */
function byVersion(releases: Release[]) {
  const entries: Release[][] = [];
  for (const release of releases) {
    const last = entries.at(-1);
    if (last?.[0].version === release.version) last.push(release);
    else entries.push([release]);
  }
  return entries;
}

// The title "Changelog" and the date are already written above the text.
const trimmed = (changelog: string) => changelog.replace(/^#+\s*changelog.*\n?/i, '').replace(/^\s*\*date:.*\*\s*\n?/i, '').trim();

export function History({ built, lang }: { built: Release[]; lang: Lang }) {
  const releases = useReleases(built);
  const t = text[lang];
  if (!releases.length) return <p><a href={`${links.modrinth}/changelog`}>{t.empty}</a></p>;
  return byVersion(releases).map((files) => {
    const { id, version, date } = files[0];
    const games = gamesOf(files);
    const texts = [...new Set(files.map((f) => trimmed(f.changelog)).filter(Boolean))];
    return (
      <section key={id}>
        <h2 id={id}>{version}</h2>
        <p className="text-sm text-fd-muted-foreground">
          <time dateTime={date}>{new Date(date).toLocaleDateString(lang, { dateStyle: 'long', timeZone: 'UTC' })}</time>
          {games.length > 0 && ` · Minecraft ${games.join(', ')}`}
        </p>
        {texts.length ? <div lang="en">{texts.map((words) => <Markdown key={words} components={parts}>{words}</Markdown>)}</div> : <p>{t.bare}</p>}
      </section>
    );
  });
}
