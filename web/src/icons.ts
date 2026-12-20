import { IconAdjustments, IconDiamond, IconHistory, IconHome, IconLayoutGrid, IconMessage2, IconPaw, IconTable, IconTerminal2 } from '@tabler/icons-react';

/** Tabler icons that pages and cards call by name: add the ones the mod needs, remove the others. */
export const icons = {
  Adjustments: IconAdjustments,
  Diamond: IconDiamond,
  History: IconHistory,
  Home: IconHome,
  LayoutGrid: IconLayoutGrid,
  Message2: IconMessage2,
  Paw: IconPaw,
  Table: IconTable,
  Terminal2: IconTerminal2,
};
export type IconName = keyof typeof icons;
