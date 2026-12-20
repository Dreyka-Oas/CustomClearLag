import { loader } from 'fumadocs-core/source';
import { metaSchema, pageSchema } from 'fumadocs-core/source/schema';
import { defineDocs } from 'fumadocs-mdx/macro';
import { z } from 'zod';
import { type IconName, icons } from '@/icons';
import { i18n } from './site';

const docs = defineDocs({ dir: 'content', docs: { schema: pageSchema.extend({ headline: z.string().optional() }) }, meta: { schema: metaSchema } });

export const source = loader(docs.toFumadocsSource(), {
  baseUrl: '/',
  i18n,
  icon(name) {
    const Icon = icons[name as IconName];
    return Icon && <Icon stroke={1.75} />;
  },
});
