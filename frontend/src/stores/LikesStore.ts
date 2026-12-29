import { defineStore } from "pinia";
import { ref, watch } from "vue";
import { useAuth } from "../composables/useAuth";
import api from "../services/apiInstance";
import type { Track } from "../types/interfaces";

export type LikesPage = { items: { track: Track; likedAt: string }[]; hasNext: boolean };

export const useLikesStore = defineStore("trackLikes", () => {
  const { token } = useAuth();
  const liked = ref<Record<number, boolean>>({});
  const pending = ref<Record<number, boolean>>({});
  watch(token, () => {
    liked.value = {};
    pending.value = {};
  }, { flush: "sync" });

  const loadStatus = async (id: number) => {
    if (id in liked.value || pending.value[id]) return;
    const session = token.value;
    pending.value[id] = true;
    try {
      const { data } = await api.get<{ liked: boolean }>(`/tracks/${id}/like`);
      if (token.value === session) liked.value[id] = data.liked;
    } finally {
      if (token.value === session) delete pending.value[id];
    }
  };

  const toggle = async (id: number) => {
    if (pending.value[id] || !(id in liked.value)) return;
    const session = token.value;
    const next = !liked.value[id];
    pending.value[id] = true;
    try {
      if (next) await api.put(`/tracks/${id}/like`);
      else await api.delete(`/tracks/${id}/like`);
      if (token.value === session) liked.value[id] = next;
    } finally {
      if (token.value === session) delete pending.value[id];
    }
  };

  const loadPage = async (page: number) => {
    const session = token.value;
    const { data } = await api.get<LikesPage>("/tracks/likes", { params: { page, size: 20 } });
    if (token.value === session) {
      for (const { track } of data.items) {
        if (!(track.id in liked.value)) liked.value[track.id] = true;
      }
    }
    return data;
  };

  return { liked, pending, loadStatus, toggle, loadPage };
});
