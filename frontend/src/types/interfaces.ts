export interface Playlists {
  coverUrl: string;
  createdAt: string;
  id: number;
  isPublic: boolean;
  playlistTrack?: null;
  title: string;
  user?: null;
}

export interface Track {
  id: number;
  title: string;
  url: string;
  poster: string;
  author: string;
}

export interface User {
  id: number;
  name: string;
  img?: string;
  playlists: Playlists[];
}

export interface RegisterUser {
  id: number;
  email: string;
  name: string;
  birthdate: string;
  country: string;
}
