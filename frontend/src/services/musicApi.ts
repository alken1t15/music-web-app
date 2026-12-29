import api from "./apiInstance";
import type { Track } from "../types/interfaces";

export type Page<T> = { items: T[]; hasNext: boolean };
export type CatalogType = "TRACK" | "ALBUM" | "ARTIST";
export type CatalogItem = { id: number; name: string; imageUrl: string };
export type Album = { id: number; title: string; coverUrl: string; tracks?: Track[] };
export type HistoryEntry = { track: Track; playedAt: string };
type RankedItem = { id: number; name: string; plays: number };
export type HistoryStats = { tracks: RankedItem[]; artists: RankedItem[] };

export const searchCatalog = async (q: string, type: CatalogType, page: number, signal: AbortSignal) =>
  (await api.get<Page<CatalogItem>>("/catalog/search", { params: { q, type, page }, signal })).data;

export const getTrack = async (id: number) => (await api.get<Track>(`/tracks/${id}`)).data;

export const getAlbum = async (id: number) => (await api.get<Album>(`/album/${id}`)).data;

export const getArtistAlbums = async (id: number) =>
  (await api.get<{ albums: Album[] }>(`/artist/${id}`)).data.albums;

export const getUploads = async (q: string, page: number, signal: AbortSignal) =>
  (await api.get<Page<Track>>("/tracks/uploads", { params: { q, page }, signal })).data;

export const getHistory = async (page: number, signal: AbortSignal) =>
  (await api.get<Page<HistoryEntry>>("/history", { params: { page }, signal })).data;

export const getHistoryStats = async (days: number, signal: AbortSignal) =>
  (await api.get<HistoryStats>("/history/stats", { params: { days }, signal })).data;

export const downloadHistory = async (from: string, to: string) => {
  const { data } = await api.get<Blob>("/history/export", { params: { from, to }, responseType: "blob" });
  const url = URL.createObjectURL(data);
  const link = document.createElement("a");
  link.href = url;
  link.download = "listening-history.csv";
  link.click();
  window.setTimeout(() => URL.revokeObjectURL(url), 1000);
};

export const recordListening = (trackId: number, eventId: string) =>
  api.post("/history", { trackId, eventId, device: "web" });

export const getStreamSource = async (trackId: number) => {
  const { data } = await api.get<{ token: string; expiresAt: string }>(`/tracks/${trackId}/stream-ticket`);
  return {
    url: api.getUri({ url: `/file/stream/${trackId}`, params: { ticket: data.token } }),
    expiresAt: Date.parse(data.expiresAt),
  };
};
