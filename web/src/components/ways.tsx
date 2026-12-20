'use client';
import Link from 'next/link';
import type { ReactNode } from 'react';
import { InView } from '@/components/motion/in-view';
import { Spotlight } from '@/components/motion/spotlight';
import { type IconName, icons } from '@/icons';

export function Ways({ children }: { children: ReactNode }) {
  return <div className="not-prose my-6 grid grid-cols-1 gap-4 sm:grid-cols-2">{children}</div>;
}

// Cards only slide, they never fade: the text stays readable while the page loads.
export function Way({ clip, icon, title, href, order = 0, children }: { clip: string; icon: IconName; title: string; href: string; order?: number; children: ReactNode }) {
  const Icon = icons[icon];
  return (
    <InView once viewOptions={{ margin: '0px 0px -60px' }} variants={{ hidden: { y: 36 + order * 10 }, visible: { y: 0 } }} transition={{ type: 'spring', stiffness: Math.max(80, 170 - order * 20), damping: 20 }}>
      <Link href={href} className="way group block h-full rounded-sm border-2 bg-fd-card">
        <Spotlight className="z-10 bg-second opacity-0 mix-blend-soft-light" size={260} />
        <span className="block overflow-hidden"><img src={`/assets/img/${clip}-with-pc.webp`} width={1280} height={720} alt="" loading="lazy" className="aspect-[2/1] object-cover transition-transform duration-500 group-hover:scale-105" /></span>
        <span className="flex items-center gap-2 px-4 pt-4 font-display text-xl font-bold"><Icon stroke={1.75} className="text-fd-primary" aria-hidden="true" />{title}</span>
        <span className="block px-4 pt-1 pb-4 text-fd-muted-foreground">{children}</span>
      </Link>
    </InView>
  );
}
