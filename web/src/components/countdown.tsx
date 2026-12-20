'use client';
import { IconClock, IconSparkles } from '@tabler/icons-react';
import { type RefObject, useEffect, useState } from 'react';
import type { Lang } from '@/lib/site';

const text = {
  fr: { before: 'Nettoyage dans', after: 'Nettoyé' },
  en: { before: 'Clean-up in', after: 'Cleaned' },
};

type Props = { lang: Lang; box: RefObject<HTMLElement | null>; at: number; running: boolean };

/** Seconds left before the clean-up seen in a clip. `at`: its moment in the clip, read on the last film of `box`. */
export function Countdown({ lang, box, at, running }: Props) {
  const [left, setLeft] = useState<number>();

  useEffect(() => {
    if (!running) return;
    const tick = setInterval(() => {
      const film = [...box.current!.querySelectorAll('video')].at(-1);
      if (film && film.readyState > 1) setLeft(Math.max(0, Math.ceil(at - film.currentTime)));
    }, 100);
    return () => clearInterval(tick);
  }, [box, at, running]);

  if (left === undefined) return null;
  const Icon = left ? IconClock : IconSparkles;
  return (
    <span aria-hidden="true" className={`pointer-events-none absolute right-3 bottom-3 flex items-center gap-2 rounded-sm px-3 py-1.5 text-sm font-semibold text-white tabular-nums sm:text-base ${left ? 'bg-night' : 'bg-main'}`}>
      <Icon stroke={1.75} className="size-5" />
      {left ? `${text[lang].before} ${left} s` : text[lang].after}
    </span>
  );
}
