const base = import.meta.env.BASE_URL;

export const DEFAULT_COVER = `${base}default.png`;
export const DEFAULT_AVATAR = `${base}icons/profile.svg`;

export const hasCover = (name?: string | null) =>
  Boolean(name && name.toLowerCase() !== "default.png");
