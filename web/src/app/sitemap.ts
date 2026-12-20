import type { MetadataRoute } from 'next';
import { languages, siteUrl } from '@/lib/site';
import { source } from '@/lib/source';

export const dynamic = 'force-static';

export default function sitemap(): MetadataRoute.Sitemap {
  return source.getPages().map((page) => ({
    url: `${siteUrl}${page.url}`,
    alternates: { languages: Object.fromEntries(Object.entries(languages(page.slugs)).map(([lang, path]) => [lang, `${siteUrl}${path}`])) },
  }));
}
