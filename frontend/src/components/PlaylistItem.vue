<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import TitleBase from "./TitleBase.vue";
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";

import { useRoute, useRouter } from "vue-router";
import { computed, ref, onUnmounted, watch } from "vue";

import { useGetCoverImage } from "../composables/usegetImageCover";
import TrackList from "./TrackList.vue";
import PlaylistItemSkeleton from "./PlaylistItemSkeleton.vue";

import getIcon from "../utils/getIcon";
import BaseInput from "./BaseInput.vue";
import DropDownMediaOptions from "./DropDownMediaOptions.vue";
import { useDropDown } from "../composables/useDropDown";
import { usePlayerStore } from "../stores/PlayerStore";
import { useClickOutside } from "../composables/useClickOutside";
import EmptyMediaCard from "./EmptyMediaCard.vue";
import NoSearchResult from "./NoSearchResult.vue";
import ModalEditingTrack from "./ModalEditingTrack.vue";
import type { Track } from "../types/interfaces";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
const { isDropDownOpen, toggleDropDown } = useDropDown();
const playerStore = usePlayerStore();

const router = useRouter();
const route = useRoute();
const playlistId = computed(() => Number(route.params.playlistId));

const isActivePlaylist = computed(() => {
  const currentTrack = playerStore.currentTrack;

  if (!currentTrack) return false;

  const tracks = playlistStore.getTracks;

  return tracks.some((track) => track.id === currentTrack.id);
});

const tracks = computed(() => playlistStore.visibleTracks);
const isSearchActive = computed(() => querySearchTrack.value.trim() !== "");

const handlePlayFisrtTrack = () => {
  const tracks = playlistStore.visibleTracks;

  if (tracks.length === 0) return;

  if (isActivePlaylist.value) {
    playerStore.togglePlayingTrack();
  } else {
    playerStore.playTrack(tracks[0]);
  }
};

const querySearchTrack = ref("");
const trackToEdit = ref<Track | null>(null);
const changingOrder = ref(false);

const editIsAllowed = (id: number) =>
  playlistStore.playlist?.tracks.some(link => link.track.id === id && link.canEditTrack);

const changePlaylist = async (action: () => Promise<void>) => {
  if (changingOrder.value) return;
  changingOrder.value = true;
  try {
    await action();
  } finally {
    changingOrder.value = false;
  }
};

const trackSaved = (track: Track) => {
  if (playerStore.currentTrackId === track.id) playerStore.setCurrentTrack(track);
  trackToEdit.value = null;
};

const plOptionsRef = ref<HTMLElement | null>(null);

useClickOutside(plOptionsRef, () => {
  isDropDownOpen.value = false;
});

watch(playlistId, (id) => {
  querySearchTrack.value = "";
  trackToEdit.value = null;
  playlistStore.resetSearch();
  isDropDownOpen.value = false;
  modalStore.closeModal();
  if (!Number.isSafeInteger(id) || id < 1) {
    void router.replace("/collection");
    return;
  }
  void playlistStore.fetchPlaylist(id);
}, { immediate: true });

watch(() => playlistStore.playlist?.coverUrl, (path) => {
  if (path) void getCoverImage(path);
  else cleanUp();
}, { immediate: true });

watch(querySearchTrack, (title) => {
  void playlistStore.findTrackInPlaylist(playlistId.value, title);
}, { flush: "sync" });

onUnmounted(() => {
  cleanUp();
  playlistStore.resetSearch();
});
</script>

<template>
  <PlaylistItemSkeleton v-if="playlistStore.isLoading" />
  <p v-else-if="playlistStore.loadError" role="alert">{{ playlistStore.loadError }}</p>

  <div v-else-if="playlistStore.playlist?.id === playlistId" class="flex flex-col gap-5 min-w-0 max-md:gap-2">
    <div
      class="flex gap-x-4 max-md:gap-x-4 max-md:flex-row max-md:items-start max-sm:flex-col max-sm:items-center max-sm:gap-4"
    >
      <div>
        <MediaImage
          class="w-50 h-50 rounded-lg object-cover flex-shrink-0"
          :src="coverImage"
        />
      </div>

      <div
        class="flex flex-col self-end flex-1 min-w-0 overflow-hidden max-md:gap-4 max-sm:w-full"
      >
        <span class="text-sm font-medium text-(--dark-theme-forth)"
          >Плейлист</span
        >
        <TitleBase
          size="h1"
          class="truncate pb-2 leading-[1.25]! max-sm:text-center max-sm:text-4xl"
        >
          {{ playlistStore.playlist?.title }}
        </TitleBase>
      </div>
    </div>

    <div class="flex gap-x-2 max-sm:hidden">
      <button
        class="bg-(--dark-theme-primary-opposite) rounded-full p-2 w-10 h-10 flex items-center justify-center cursor-pointer"
        aria-label="Запустить трек"
        @click="handlePlayFisrtTrack"
      >
        <component
          v-if="!playerStore.isPlaying || !isActivePlaylist"
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('play')"
        ></component>

        <component
          v-else-if="playerStore.isPlaying && isActivePlaylist"
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('pause')"
        ></component>
      </button>

      <button
        class="bg-(--dark-theme-secondary) rounded-full w-10 h-10 p-2 flex items-center justify-center cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
        @click="modalStore.openModal('ModalEditingPlaylist')"
        aria-label="Открыть модальное окно для редактирования плейлиста"
      >
        <component
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('pencil')"
        ></component>
      </button>

      <button
        type="button"
        @click="modalStore.openModal('ModalAddTrackToPlaylist')"
        class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
        aria-label="Загрузить трек"
      >
        <component class="w-4 h-4 text-(--dark-theme-fifth)" :is="getIcon('upload')" />
      </button>

      <div class="relative" ref="plOptionsRef">
        <button
          class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
          aria-label="Дополнительные опции для плейлиста"
          @click="toggleDropDown"
        >
          <component
            class="w-4 h-4 text-(--dark-theme-fifth)"
            :is="getIcon('dots')"
          ></component>
        </button>
        <DropDownMediaOptions v-model:open="isDropDownOpen" />
      </div>
    </div>

    <BaseInput
      key="searchInput"
      variant="search"
      placeholder="Поиск трека..."
      v-model="querySearchTrack"
    >
      <template #icon>
        <component :is="getIcon('search')"></component>
      </template>
    </BaseInput>

    <!---Если треков нету в плейлисте-->

    <p v-if="playlistStore.isSearching" role="status">Поиск…</p>
    <p v-else-if="playlistStore.searchError" role="alert">{{ playlistStore.searchError }}</p>
    <NoSearchResult v-else-if="isSearchActive && tracks.length === 0" />

    <EmptyMediaCard v-else-if="tracks.length === 0" />

    <!-- Треки -->
    <TrackList v-else :tracks="tracks">
      <template #actions="{ track, index }">
        <details v-if="editIsAllowed(track.id) || (playlistStore.playlist?.canManage && !isSearchActive)"
          class="relative">
          <summary class="cursor-pointer list-none px-2" :aria-label="`Действия для ${track.title}`">⋯</summary>
          <div class="absolute right-0 z-10 grid min-w-44 gap-1 rounded-lg bg-(--dark-theme-secondary) p-2 text-left">
            <button v-if="editIsAllowed(track.id)" type="button" @click="trackToEdit = track">Редактировать</button>
            <template v-if="playlistStore.playlist?.canManage && !isSearchActive">
              <button type="button" :disabled="changingOrder || index === 0"
                @click="changePlaylist(() => playlistStore.moveTrackLink(playlistId, index, -1))">Выше</button>
              <button type="button" :disabled="changingOrder || index === tracks.length - 1"
                @click="changePlaylist(() => playlistStore.moveTrackLink(playlistId, index, 1))">Ниже</button>
              <button type="button" :disabled="changingOrder"
                @click="changePlaylist(async () => {
                  const link = playlistStore.playlist?.tracks[index];
                  if (link) await playlistStore.removeTrackLink(playlistId, link.playlistTrackId);
                })">Убрать из плейлиста</button>
            </template>
          </div>
        </details>
      </template>
    </TrackList>
    <ModalEditingTrack v-if="trackToEdit" :track="trackToEdit" @close="trackToEdit = null" @saved="trackSaved" />
  </div>
</template>
