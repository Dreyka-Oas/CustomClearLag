'use client';
// From Motion Primitives (MIT, https://motion-primitives.com/docs/image-comparison). Changed: the line is moved by a
// range input, so keyboard, finger and mouse all work and the page still scrolls; layers hold films, not only images.
import { cn } from 'cn';
import { type MotionValue, motion, useMotionTemplate, useSpring, useTransform } from 'motion/react';
import { createContext, type ReactNode, useContext } from 'react';

const Position = createContext<MotionValue<number> | null>(null);

export function ImageComparison({ label, className, children }: { label: string; className?: string; children: ReactNode }) {
  const position = useSpring(50, { stiffness: 420, damping: 38 });
  return (
    <Position.Provider value={position}>
      <div className={cn('relative overflow-hidden select-none has-focus-visible:outline-3 has-focus-visible:-outline-offset-3 has-focus-visible:outline-fd-primary', className)}>
        {children}
        <input type="range" min={0} max={100} defaultValue={50} aria-label={label} onChange={(event) => position.set(event.target.valueAsNumber)} className="absolute inset-0 m-0 size-full cursor-ew-resize touch-pan-y opacity-0" />
      </div>
    </Position.Provider>
  );
}

export function ImageComparisonLayer({ position, children }: { position: 'left' | 'right'; children: ReactNode }) {
  const at = useContext(Position)!;
  const left = useMotionTemplate`inset(0 0 0 ${at}%)`;
  const right = useTransform(at, (value) => `inset(0 ${100 - value}% 0 0)`);
  return <motion.div className="absolute inset-0" style={{ clipPath: position === 'left' ? left : right }}>{children}</motion.div>;
}

export function ImageComparisonSlider({ className, children }: { className?: string; children?: ReactNode }) {
  const at = useContext(Position)!;
  const x = useTransform(at, (value) => `${value}%`);
  return (
    <motion.div className="pointer-events-none absolute inset-0" style={{ x }}>
      <div className={cn('absolute inset-y-0 -left-0.5 w-1', className)}>{children}</div>
    </motion.div>
  );
}
