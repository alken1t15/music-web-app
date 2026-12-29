<script setup lang="ts">
import { ref, watch } from "vue";
import TrackList from "./TrackList.vue";
import ModalEditingTrack from "./ModalEditingTrack.vue";
import AddTrackToPlaylistDialog from "./AddTrackToPlaylistDialog.vue";
import ButtonBase from "./ButtonBase.vue";
import { getUploads } from "../services/musicApi";
import { usePagedItems } from "../composables/usePagedItems";
import { usePlayerStore } from "../stores/PlayerStore";
import type { Track } from "../types/interfaces";

const query = ref("");
const selected = ref<Track | null>(null);
const action = ref<"edit" | "add">("edit");
const player = usePlayerStore();
const { items, pending, hasNext, error, load, reset } = usePagedItems(
  (page, signal) => getUploads(query.value.trim(), page, signal),
  "Не удалось загрузить ваши треки.",
);

watch(query, (_, __, onCleanup) => {
  reset();
  const timer = window.setTimeout(() => void load(true), 250);
  onCleanup(() => window.clearTimeout(timer));
}, { immediate: true });

const open = (track: Track, mode: "edit" | "add") => {
  action.value = mode;
  selected.value = track;
};
const saved = (track: Track) => {
  if (player.currentTrackId === track.id) player.setCurrentTrack(track);
  selected.value = null;
  void load(true);
};
</script>

<template>
  <section class="grid min-w-0 gap-4">
    <h1 class="text-3xl font-semibold">Мои загрузки</h1>
    <label class="grid max-w-md gap-1">
      Поиск по названию
      <input v-model="query" maxlength="100" type="search" class="rounded-lg border border-gray-500 px-3 py-2" />
    </label>
    <TrackList v-if="items.length" :tracks="items">
      <template #actions="{ track }">
        <details class="relative">
          <summary class="cursor-pointer list-none px-2" :aria-label="`Действия для ${track.title}`">⋯</summary>
          <div class="absolute right-0 z-10 grid min-w-44 gap-1 rounded-lg bg-(--dark-theme-secondary) p-2 text-left">
            <button type="button" @click="open(track, 'edit')">Редактировать</button>
            <button type="button" @click="open(track, 'add')">Добавить в плейлист</button>
          </div>
        </details>
      </template>
    </TrackList>
    <p v-if="pending" role="status">Загружаем треки…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="!items.length">{{ query.trim() ? "Треки не найдены." : "У вас пока нет загрузок." }}</p>
    <ButtonBase v-if="hasNext || error" type="button" :disabled="pending" class="justify-self-start" @click="load()">
      {{ error ? "Повторить" : "Загрузить ещё" }}
    </ButtonBase>
    <ModalEditingTrack v-if="selected && action === 'edit'" :track="selected" @saved="saved" @close="selected = null" />
    <AddTrackToPlaylistDialog v-else-if="selected" :track="selected" @close="selected = null" />
  </section>
</template>
