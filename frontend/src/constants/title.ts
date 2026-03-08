export const TITLE_STYLES = {
  h1: { size: 'text-8xl', weight: 'font-extrabold' },
  h2: { size: 'text-5xl', weight: 'font-bold' },
  h3: { size: 'text-3xl', weight: 'font-bold' },
  h4: { size: 'text-2xl', weight: 'font-semibold' },
  h5: { size: 'text-xl', weight: 'font-semibold' },
  h6: { size: 'text-base', weight: 'font-medium' },
} as const;

export type TitleSize = keyof typeof TITLE_STYLES;
