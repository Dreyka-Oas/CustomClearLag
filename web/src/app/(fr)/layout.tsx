import type { ReactNode } from 'react';
import { Root } from '@/lib/root';

export { metadata, viewport } from '@/lib/root';

export default function Layout({ children }: { children: ReactNode }) {
  return <Root lang="fr">{children}</Root>;
}
