import type { ReactNode } from 'react';

// The summary card of game wikis: rows are written in the page itself.
export function Infobox({ title, children }: { title: string; children: ReactNode }) {
  return (
    <aside className="infobox not-prose mb-6 overflow-hidden rounded-sm border-2 bg-fd-card text-sm lg:float-right lg:mb-6 lg:ml-8 lg:w-72">
      <p className="bg-second px-3 py-2 text-center font-display text-lg font-bold text-second-ink">{title}</p>
      <img src="/assets/img/icon.png" width={128} height={128} alt="" className="mx-auto my-4 rounded-lg max-lg:size-20" />
      <dl>{children}</dl>
    </aside>
  );
}

export function Row({ name, children }: { name: string; children: ReactNode }) {
  return (
    <div className="grid grid-cols-[6.5rem_1fr] border-t">
      <dt className="bg-fd-muted px-3 py-2 font-semibold">{name}</dt>
      <dd className="px-3 py-2 [&_a]:underline">{children}</dd>
    </div>
  );
}
