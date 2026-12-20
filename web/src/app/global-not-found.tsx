import type { Metadata } from 'next';
import { mod } from '@/mod';
import './global.css';

export const metadata: Metadata = { title: `404 | ${mod.name}`, icons: '/assets/img/icon.png', robots: { index: false } };

export default function NotFound() {
  return (
    <html lang="fr">
      <body className="grid min-h-dvh place-items-center p-6 text-center">
        <main>
          <img src="/assets/img/icon.png" width={96} height={96} alt="" className="mx-auto mb-6 rounded-lg" />
          <h1 className="font-display text-4xl font-extrabold">Cette page n’existe pas.</h1>
          <p className="mt-2 text-fd-muted-foreground" lang="en">This page does not exist.</p>
          <p className="mt-8 flex flex-wrap justify-center gap-3">
            <a href="/" className="block-button block-button-main">Retour au wiki</a>
            <a href="/en" className="block-button" lang="en">Back to the wiki</a>
          </p>
        </main>
      </body>
    </html>
  );
}
