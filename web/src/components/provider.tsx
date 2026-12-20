'use client';
import SearchDialog from '@/components/search';
import type { I18nProviderProps } from 'fumadocs-ui/contexts/i18n';
import { RootProvider } from 'fumadocs-ui/provider/next';
import { MotionConfig } from 'motion/react';
import type { ReactNode } from 'react';

export function Provider({ i18n, children }: { i18n: I18nProviderProps; children: ReactNode }) {
  return (
    <RootProvider search={{ SearchDialog }} theme={{ hotKey: false }} i18n={i18n}>
      <MotionConfig reducedMotion="user">{children}</MotionConfig>
    </RootProvider>
  );
}
