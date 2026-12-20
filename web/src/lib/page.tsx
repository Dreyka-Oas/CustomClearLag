import { DocsBody, DocsDescription, DocsPage, DocsTitle } from 'fumadocs-ui/layouts/docs/page';
import type { Metadata } from 'next';
import { notFound } from 'next/navigation';
import { PageEnd } from '@/components/links';
import { getMDXComponents } from '@/components/mdx';
import { mod } from '@/mod';
import { type Lang, languages, links, siteUrl } from './site';
import { source } from './source';

type Props = { params: Promise<{ slug?: string[] }> };

// What the mod is, in the words search engines read (schema.org).
const about = (lang: Lang, description?: string) => ({
  '@context': 'https://schema.org',
  '@type': 'SoftwareApplication',
  name: mod.name,
  description,
  url: `${siteUrl}${languages([])[lang]}`,
  image: `${siteUrl}/assets/img/icon.png`,
  applicationCategory: 'GameApplication',
  operatingSystem: 'Windows, macOS, Linux',
  inLanguage: lang,
  downloadUrl: links.modrinth,
  sameAs: [links.modrinth, links.github],
  author: { '@type': 'Person', name: 'Dreyka Oas', url: links.author },
  offers: { '@type': 'Offer', price: 0, priceCurrency: 'EUR' },
});

// The same page code serves both languages; only the route folder differs.
export function pagesIn(lang: Lang) {
  async function Page({ params }: Props) {
    const { slug } = await params;
    const page = source.getPage(slug, lang);
    if (!page) notFound();
    const { body: Content, toc } = await page.data.load();
    const home = page.slugs.length === 0;

    return (
      <DocsPage toc={toc} full={home} breadcrumb={{ enabled: !home, includePage: true, includeRoot: true, includeSeparator: true }}>
        <DocsTitle className="font-display text-4xl font-extrabold tracking-tight text-balance sm:text-5xl">{page.data.headline ?? page.data.title}</DocsTitle>
        <DocsDescription className="mb-2 max-w-2xl text-lg">{page.data.description}</DocsDescription>
        <DocsBody>
          <Content components={getMDXComponents(lang)} />
        </DocsBody>
        <PageEnd lang={lang} />
        {home && <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(about(lang, page.data.description)) }} />}
      </DocsPage>
    );
  }

  const generateStaticParams = () => source.getPages(lang).map((page) => ({ slug: page.slugs }));

  async function generateMetadata({ params }: Props): Promise<Metadata> {
    const { slug } = await params;
    const page = source.getPage(slug, lang);
    if (!page) notFound();
    const kind = lang === 'fr' ? 'mod Minecraft' : 'Minecraft mod';
    const title = page.data.headline ? `${mod.name}, ${kind} | ${page.data.headline}` : `${page.data.title} | ${mod.name}, ${kind}`;
    const { description } = page.data;
    const image = { url: '/assets/img/share.jpg', width: 1200, height: 630, alt: mod.name };
    return {
      title: { absolute: title },
      description,
      alternates: { canonical: page.url, languages: languages(page.slugs) },
      openGraph: { title, description, url: page.url, siteName: mod.name, locale: lang === 'fr' ? 'fr_FR' : 'en_US', type: 'website', images: [image] },
      twitter: { card: 'summary_large_image', title, description, images: [image] },
    };
  }

  return { Page, generateStaticParams, generateMetadata };
}
