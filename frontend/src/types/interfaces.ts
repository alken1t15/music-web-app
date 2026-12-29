
export interface Playlist {
  coverUrl: string;
  createdAt: string;
  id: number;
  isPublic: boolean;
  playlistTrack: null;
  title: string;
  user: null;
  tracks: PlaylistItem[];
  canManage?: boolean;
  favorites?: boolean;
}

export interface PlaylistItem {
  playlistTrackId: number;
  canEditTrack?: boolean;
  addedAt: string;
  track: Track;
  trackOrder: null;
}

export interface Track {
  id: number;
  title: string;
  durationSec: number;
  audioUrl: string;
  coverUrl: string;
}

export interface EditingPLaylist {
  id: number;
  title: string;
  isPublic: boolean;
  coverUrl: string;
}

export interface AddTrackToPlaylist {
  idPlaylist: number,
  musicId: number,
}

export interface NewPlaylist {
  title: string;
  isPublic: boolean;
  playlistCover: string;
}

export interface FindTrackInPlaylist {
  id: number;
  title: string
}

export interface User {
  id: number;
  name: string;
  img: string;
  playlists: Playlist[];
}

export interface RegisterUser {
  id: number;
  email: string;
  name: string;
  birthdate: string;
  country: string;
}

export interface MediaPoster {
  id: number,
  coverUrl: string
}



