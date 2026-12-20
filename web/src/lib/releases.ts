import { mod } from '@/mod';

const API = `https://api.modrinth.com/v2/project/${mod.modrinth}/version`;

export const loaders = ['fabric', 'neoforge', 'forge'] as const;
export type Loader = (typeof loaders)[number];
export const loaderNames: Record<Loader, string> = { fabric: 'Fabric', neoforge: 'NeoForge', forge: 'Forge' };

export type Release = { id: string; version: string; channel: string; date: string; loaders: string[]; games: string[]; changelog: string };

type ModrinthVersion = { id: string; version_number: string; version_type: string; date_published: string; loaders: string[]; game_versions: string[]; changelog: string | null };

/** Every file published on Modrinth, newest first. */
export async function fetchReleases(): Promise<Release[]> {
  const answer = await fetch(API);
  if (!answer.ok) throw new Error(`Modrinth answered ${answer.status}`);
  const versions: ModrinthVersion[] = await answer.json();
  return versions
    .map((v) => ({ id: v.id, version: v.version_number, channel: v.version_type, date: v.date_published, loaders: v.loaders, games: v.game_versions, changelog: v.changelog ?? '' }))
    .sort((a, b) => b.date.localeCompare(a.date));
}

const compareGames = (a: string, b: string) => a.localeCompare(b, 'en', { numeric: true });

/** Minecraft versions with at least one file, oldest first; snapshots left out. */
export function gamesOf(releases: Release[]) {
  return [...new Set(releases.flatMap((r) => r.games))].filter((g) => /^\d+(\.\d+)+$/.test(g)).sort(compareGames);
}

export function newestFor(releases: Release[], game: string, loader: Loader) {
  return releases.find((r) => r.games.includes(game) && r.loaders.includes(loader));
}
