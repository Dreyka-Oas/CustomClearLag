'use client';
import { IconPlayerPause, IconPlayerPlay } from '@tabler/icons-react';
import { useEffect, useRef, useState } from 'react';
import { Countdown } from '@/components/countdown';
import type { Lang } from '@/lib/site';

const text = {
  fr: { play: 'Lire', pause: 'Arrêter' },
  en: { play: 'Play', pause: 'Pause' },
};

type Props = { lang: Lang; clip: string; alt: string; first?: boolean; at?: number; children: string };

export function Film({ lang, clip, alt, first, at, children }: Props) {
  const t = text[lang];
  const box = useRef<HTMLElement>(null);
  const film = useRef<HTMLVideoElement>(null);
  const [near, setNear] = useState(false);
  const [seen, setSeen] = useState(false);
  const [playing, setPlaying] = useState(false);
  const picture = `/assets/img/${clip}-with-pc.webp`;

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
    if (playing && seen) void film.current?.play().catch(() => {});
    else film.current?.pause();
  }, [playing, seen, near]);

  return (
    <figure ref={box} className="not-prose my-6 overflow-hidden rounded-sm border-2 bg-fd-card">
      <div className="relative aspect-video">
        <img src={picture} width={1280} height={720} alt={alt} loading={first ? 'eager' : 'lazy'} className="absolute inset-0 size-full object-cover" />
        {near && <video ref={film} src={`/assets/film/${clip}-with.mp4`} poster={picture} muted loop playsInline preload="auto" aria-hidden="true" tabIndex={-1} className="absolute inset-0 size-full object-cover" />}
        {at && <Countdown lang={lang} box={box} at={at} running={playing && seen && near} />}
      </div>
      <figcaption className="flex min-h-11 items-center justify-between gap-3 pl-3 text-sm text-fd-muted-foreground">
        {children}
        <button type="button" onClick={() => setPlaying(!playing)} className="flex min-h-11 items-center gap-2 px-3 font-medium text-fd-foreground hover:text-fd-primary">
          {playing ? <IconPlayerPause stroke={1.75} className="size-5" aria-hidden="true" /> : <IconPlayerPlay stroke={1.75} className="size-5" aria-hidden="true" />}
          {playing ? t.pause : t.play}
        </button>
      </figcaption>
    </figure>
  );
}
