'use client';
import { IconArrowsHorizontal, IconPlayerPause, IconPlayerPlay } from '@tabler/icons-react';
import { useEffect, useRef, useState } from 'react';
import { Countdown } from '@/components/countdown';
import { ImageComparison, ImageComparisonLayer, ImageComparisonSlider } from '@/components/motion/image-comparison';
import type { Lang } from '@/lib/site';
import { mod } from '@/mod';

const text = {
  fr: { slide: 'Glisser pour comparer', play: 'Lire', pause: 'Arrêter' },
  en: { slide: 'Slide to compare', play: 'Play', pause: 'Pause' },
};

type Props = { lang: Lang; clip: string; open: string; shut: string; first?: boolean; still?: boolean; at?: number };

// The same place twice, before and after, cut by a line the reader moves. `still`: pictures only, no film.
// `at`: second of the clip when the clean-up happens, shown as a countdown.
export function Compare({ lang, clip, open, shut, first, still, at }: Props) {
  const t = text[lang];
  const box = useRef<HTMLDivElement>(null);
  const [near, setNear] = useState(false);
  const [seen, setSeen] = useState(false);
  const [playing, setPlaying] = useState(false);

  useEffect(() => {
    setPlaying(!matchMedia('(prefers-reduced-motion: reduce)').matches);
    const watch = new IntersectionObserver(([entry]) => {
      setSeen(entry.isIntersecting);
      if (entry.isIntersecting) setNear(true);
    }, { threshold: 0.15 });
    watch.observe(box.current!);
    return () => watch.disconnect();
  }, []);

  useEffect(() => {
    const films = [...box.current!.querySelectorAll('video')];
    if (films.length < 2) return;
    if (!playing || !seen) return films.forEach((film) => film.pause());
    films.forEach((film) => void film.play().catch(() => {}));
    // Two films drift apart little by little: the second one follows the first by playing a bit faster or slower.
    // A jump in time is seen as a jerk, so it is kept for a large gap.
    const sync = setInterval(() => {
      const [lead, follow] = films;
      if (!lead.duration || lead.seeking || follow.seeking) return;
      const turn = lead.duration;
      const gap = ((lead.currentTime - follow.currentTime + turn * 1.5) % turn) - turn / 2;
      if (Math.abs(gap) > 0.5) follow.currentTime = lead.currentTime;
      follow.playbackRate = Math.abs(gap) > 0.5 ? 1 : 1 + Math.max(-0.1, Math.min(0.1, gap));
    }, 1000);
    return () => clearInterval(sync);
  }, [playing, seen, near]);

  const layer = (side: 'with' | 'without', alt: string) => (
    <ImageComparisonLayer position={side === 'with' ? 'right' : 'left'}>
      <img src={`/assets/img/${clip}-${side}-pc.webp`} width={1280} height={720} alt={alt} loading={first ? 'eager' : 'lazy'} className="absolute inset-0 size-full object-cover" />
      {near && !still && <video src={`/assets/film/${clip}-${side}.mp4`} muted loop playsInline preload="auto" aria-hidden="true" tabIndex={-1} className="absolute inset-0 size-full object-cover" />}
    </ImageComparisonLayer>
  );

  return (
    <figure ref={box} className="not-prose my-6 overflow-hidden rounded-sm border-2 bg-fd-card">
      <ImageComparison label={t.slide} className="aspect-video">
        {layer('with', open)}
        {layer('without', shut)}
        <span className="absolute top-3 left-3 rounded-sm bg-night px-2 py-1 text-sm font-semibold text-white">{mod.compare[lang][0]}</span>
        <span className="absolute top-3 right-3 rounded-sm bg-main px-2 py-1 text-sm font-semibold text-white">{mod.compare[lang][1]}</span>
        {at && <Countdown lang={lang} box={box} at={at} running={playing && seen && near} />}
        <ImageComparisonSlider className="bg-white">
          <span className="absolute top-1/2 left-1/2 grid size-11 -translate-1/2 place-items-center rounded-sm border-b-4 border-second-dark bg-second text-second-ink"><IconArrowsHorizontal stroke={1.75} aria-hidden="true" /></span>
        </ImageComparisonSlider>
      </ImageComparison>
      <figcaption className="flex min-h-11 items-center justify-between gap-3 pl-3 text-sm text-fd-muted-foreground">
        {t.slide}
        {!still && <button type="button" onClick={() => setPlaying(!playing)} className="flex min-h-11 items-center gap-2 px-3 font-medium text-fd-foreground hover:text-fd-primary">
          {playing ? <IconPlayerPause stroke={1.75} className="size-5" aria-hidden="true" /> : <IconPlayerPlay stroke={1.75} className="size-5" aria-hidden="true" />}
          {playing ? t.pause : t.play}
        </button>}
      </figcaption>
    </figure>
  );
}
