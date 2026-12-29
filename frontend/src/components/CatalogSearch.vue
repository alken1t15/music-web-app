<script setup lang="ts">
import { ref, watch } from "vue";
import { usePagedItems } from "../composables/usePagedItems";
import { getAlbum, getArtistAlbums, getTrack, searchCatalog, type Album, type CatalogItem, type CatalogType } from "../services/musicApi";
import { usePlayerStore } from "../stores/PlayerStore";
import TrackList from "./TrackList.vue";
import ButtonBase from "./ButtonBase.vue";
import AddTrackToPlaylistDialog from "./AddTrackToPlaylistDialog.vue";
import type { Track } from "../types/interfaces";
import getErrorMessage from "../utils/getErrorMessage";

const tabs: { key: CatalogType; label: string }[] = [
  { key: "TRACK", label: "Треки" }, { key: "ALBUM", label: "Альбомы" }, { key: "ARTIST", label: "Артисты" },
];
const query = ref("");
const type = ref<CatalogType>("TRACK");
const selected = ref<Track | null>(null);
const detail = ref<{ name: string; albums?: Album[]; tracks?: Track[] } | null>(null);
const opening = ref(false);
const detailError = ref("");
let openRequest = 0;
const player = usePlayerStore();
const { items, pending, hasNext, error, load, reset } = usePagedItems(
  (page, signal) => searchCatalog(query.value.trim(), type.value, page, signal),
  "Не удалось выполнить поиск.",
);

const clearDetail = () => {
  openRequest++;
  detail.value = null;
  detailError.value = "";
  opening.value = false;
};

watch([query, type], (_, __, onCleanup) => {
  clearDetail();
  reset();
  if (!query.value.trim()) return;
  const timer = window.setTimeout(() => void load(true), 250);
  onCleanup(() => window.clearTimeout(timer));
});

const open = async (kind: CatalogType, item: CatalogItem, add = false) => {
  const request = ++openRequest;
  opening.value = true;
  detailError.value = "";
  try {
    if (kind === "TRACK") {
      const track = await getTrack(item.id);
      if (openRequest !== request) return;
      if (add) selected.value = track;
      else void player.playTrack(track);
    } else if (kind === "ALBUM") {
      const album = await getAlbum(item.id);
      if (openRequest === request) detail.value = { name: album.title, tracks: album.tracks ?? [] };
    } else {
      const albums = await getArtistAlbums(item.id);
      if (openRequest === request) detail.value = { name: item.name, albums: albums ?? [] };
    }
  } catch (cause) {
    if (openRequest === request) detailError.value = getErrorMessage(cause).message;
  } finally {
    if (openRequest === request) opening.value = false;
  }
};
</script>

<template>
  <section class="grid min-w-0 gap-4">
    <h1 class="text-3xl font-semibold">Поиск по каталогу</h1>
    <label class="grid max-w-xl gap-1">
      Название трека, альбома или артиста
      <input v-model="query" maxlength="100" type="search" class="rounded-lg border border-gray-500 px-3 py-2" />
    </label>
    <div class="flex flex-wrap gap-2" aria-label="Тип результатов">
      <button v-for="tab in tabs" :key="tab.key" type="button" :aria-pressed="tab.key === type"
        :class="tab.key === type ? 'bg-(--dark-theme-primary-opposite)' : 'bg-(--dark-theme-secondary)'"
        class="rounded-lg px-4 py-2" @click="type = tab.key">{{ tab.label }}</button>
    </div>
    <p v-if="detailError" role="alert">{{ detailError }}</p>
    <p v-if="opening" role="status">Загружаем…</p>
    <template v-if="detail">
      <button type="button" class="justify-self-start underline" @click="clearDetail">К результатам поиска</button>
      <h2 class="text-xl font-semibold">{{ detail.name }}</h2>
      <ul v-if="detail.albums?.length" class="divide-y divide-gray-700">
        <li v-for="album in detail.albums" :key="album.id" class="py-2">
          <button type="button" class="text-left underline" :disabled="opening"
            @click="open('ALBUM', { id: album.id, name: album.title, imageUrl: album.coverUrl })">{{ album.title }}</button>
        </li>
      </ul>
      <TrackList v-else-if="detail.tracks?.length" :tracks="detail.tracks">
        <template #actions="{ track }">
          <button type="button" class="rounded px-2 py-1 text-sm underline" @click="selected = track">Добавить в плейлист</button>
        </template>
      </TrackList>
      <p v-else>Здесь пока нет записей.</p>
    </template>
    <template v-else>
      <ul v-if="items.length" class="divide-y divide-gray-700">
        <li v-for="item in items" :key="item.id" class="flex flex-wrap items-center justify-between gap-2 py-3">
          <button type="button" class="break-words text-left font-medium hover:underline" :disabled="opening"
            @click="open(type, item)">{{ item.name }}</button>
          <div v-if="type === 'TRACK'" class="flex flex-wrap gap-3 text-sm">
            <button type="button" class="underline" :disabled="opening" @click="open(type, item)">Воспроизвести</button>
            <button type="button" class="underline" :disabled="opening" @click="open(type, item, true)">Добавить в плейлист</button>
          </div>
        </li>
      </ul>
      <p v-if="pending" role="status">Ищем в каталоге…</p>
      <p v-else-if="error" role="alert">{{ error }}</p>
      <p v-else-if="query.trim() && !items.length">Совпадений нет.</p>
      <ButtonBase v-if="hasNext || error" type="button" :disabled="pending" class="justify-self-start" @click="load()">
        {{ error ? "Повторить" : "Загрузить ещё" }}
      </ButtonBase>
    </template>
    <AddTrackToPlaylistDialog v-if="selected" :track="selected" @close="selected = null" />
  </section>
</template>
