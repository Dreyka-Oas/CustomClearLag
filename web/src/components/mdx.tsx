import defaults from 'fumadocs-ui/mdx';
import type { ComponentProps } from 'react';
import { fetchReleases } from '@/lib/releases';
import type { Lang } from '@/lib/site';
import { Compare } from './compare';
import { Film } from './film';
import { History } from './history';
import { Infobox, Row } from './infobox';
import { Buttons } from './links';
import { ReleaseFact, VersionsTable } from './releases';
import { Way, Ways } from './ways';

// A build without network still works: the page then fills its list in the browser.
const built = fetchReleases().catch(() => []);

export function getMDXComponents(lang: Lang) {
  return {
    ...defaults,
    Infobox, Row, Ways, Way,
    Buttons: () => <Buttons lang={lang} />,
    History: async () => <History lang={lang} built={await built} />,
    VersionsTable: async () => <VersionsTable lang={lang} built={await built} />,
    ReleaseFact: async ({ show }: Pick<ComponentProps<typeof ReleaseFact>, 'show'>) => <ReleaseFact lang={lang} built={await built} show={show} />,
    Compare: (props: Omit<ComponentProps<typeof Compare>, 'lang'>) => <Compare lang={lang} {...props} />,
    Film: (props: Omit<ComponentProps<typeof Film>, 'lang'>) => <Film lang={lang} {...props} />,
  };
}
