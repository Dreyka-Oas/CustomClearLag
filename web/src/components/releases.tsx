'use client';
import { useEffect, useState } from 'react';
import { fetchReleases, gamesOf, loaderNames, loaders, newestFor, type Release } from '@/lib/releases';
import { type Lang, links } from '@/lib/site';

const text = {
  fr: { none: 'non', beta: 'bêta', alpha: 'alpha', to: 'à', from: 'de ', empty: 'La liste est sur Modrinth.' },
  en: { none: 'no', beta: 'beta', alpha: 'alpha', to: 'to', from: '', empty: 'The list is on Modrinth.' },
};

// The page is built with the list of that day, then asks Modrinth again: a new file shows up without a rebuild.
export function useReleases(built: Release[]) {
  const [releases, setReleases] = useState(built);
  useEffect(() => {
    let left = false;
    fetchReleases().then((fresh) => { if (!left) setReleases(fresh); }, () => { /* Modrinth unreachable: the built list stays. */ });
    return () => { left = true; };
  }, []);
  return releases;
}

type Props = { built: Release[]; lang: Lang };

export function VersionsTable({ built, lang }: Props) {
  const releases = useReleases(built);
  const t = text[lang];
  if (!releases.length) return <p><a href={`${links.modrinth}/versions`}>{t.empty}</a></p>;
  return (
    <table>
      <thead>
        <tr><th>Minecraft</th>{loaders.map((l) => <th key={l}>{loaderNames[l]}</th>)}</tr>
      </thead>
      <tbody>
        {gamesOf(releases).reverse().map((game) => (
          <tr key={game}>
            <td>{game}</td>
            {loaders.map((loader) => {
              const found = newestFor(releases, game, loader);
              if (!found) return <td key={loader} className="text-fd-muted-foreground">{t.none}</td>;
              const channel = found.channel === 'beta' || found.channel === 'alpha' ? ` ${t[found.channel]}` : '';
              return <td key={loader}><a href={`${links.modrinth}/version/${found.id}`}>{found.version}</a>{channel}</td>;
            })}
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export function ReleaseFact({ built, lang, show }: Props & { show: 'version' | 'games' | 'loaders' }) {
  const releases = useReleases(built);
  const t = text[lang];
  if (!releases.length) return <a href={links.modrinth}>Modrinth</a>;
  if (show === 'version') return releases[0].version;
  if (show === 'loaders') return loaders.filter((l) => releases.some((r) => r.loaders.includes(l))).map((l) => loaderNames[l]).join(', ');
  const games = gamesOf(releases);
  return `${t.from}${games[0]} ${t.to} ${games.at(-1)}`;
}
