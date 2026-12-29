import { defineStore } from "pinia";
import { ref, watch } from "vue";
import { isAxiosError } from "axios";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import { useToast } from "../composables/useToast";
import type { Track } from "../types/interfaces";

type Progress = {
  revision: number;
  position: { track: Track; positionMs: number; updatedAt: string } | null;
};

export const usePlaybackProgressStore = defineStore("playbackProgress", () => {
  const { token } = useAuth();
  const { info } = useToast();
  const progress = ref<Progress | null>(null);
  let read: Promise<void> | null = null;
  let writing = false;
  let blocked = false;
  let queued: { trackId: number; positionMs: number } | null = null;

  watch(token, () => {
    progress.value = null;
    queued = null;
    blocked = false;
    read = null;
  }, { flush: "sync" });

  const refresh = () => {
    const session = token.value;
    if (!session) return Promise.resolve();
    if (read) return read;
    const request = api.get<Progress>("/playback/progress").then(({ data }) => {
      if (session === token.value) progress.value = data;
    }).catch(() => {}).finally(() => {
      if (read === request) read = null;
    });
    read = request;
    return request;
  };

  const begin = async () => {
    if (blocked || !progress.value) await refresh();
    blocked = false;
  };

  const save = async (trackId: number, positionMs: number) => {
    if (!token.value || blocked) return;
    queued = { trackId, positionMs };
    if (writing) return;
    writing = true;
    const session = token.value;
    try {
      if (!progress.value) await refresh();
      while (queued && progress.value && session === token.value && !blocked) {
        const position = queued;
        queued = null;
        const { data } = await api.put<Progress>("/playback/progress", {
          ...position, expectedRevision: progress.value.revision,
        });
        if (session === token.value) progress.value = data;
      }
    } catch (error) {
      if (session === token.value && isAxiosError(error) && error.response?.status === 409) {
        blocked = true;
        queued = null;
        await refresh();
        if (session === token.value) info("Позиция обновлена на другом устройстве.");
      }
    } finally {
      writing = false;
      if (queued && progress.value && !blocked && session !== token.value) {
        void save(queued.trackId, queued.positionMs);
      }
    }
  };

  return { progress, refresh, begin, save };
});
