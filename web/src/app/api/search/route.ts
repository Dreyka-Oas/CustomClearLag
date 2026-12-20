import { createFromSource } from 'fumadocs-core/search/server';
import { source } from '@/lib/source';

export const revalidate = false;

// Own components reach the index as source code: keep the words readers see, drop the tags.
function readable(content: string) {
  return content
    .replace(/^<Row name="([^"]*)">/, '$1 ')
    .replace(/<\/?[A-Z][^>]*>/g, '')
    .trim();
}

export const { staticGET: GET } = createFromSource(source, {
  async buildIndex(page) {
    const { title, description, structuredData } = page.data;
    const data = typeof structuredData === 'function' ? await structuredData() : structuredData;
    const contents = data.contents
      .map((block) => ({ ...block, content: readable(block.content) }))
      .filter((block) => block.content);
    return { id: `${page.locale}:${page.url}`, title, description, url: page.url, structuredData: { ...data, contents } };
  },
});
