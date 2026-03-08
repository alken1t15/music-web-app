<script setup lang="ts">
import TitleBase from "./TitleBase.vue";
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";

import { useRoute, useRouter } from "vue-router";
import { computed, onMounted, ref, onUnmounted, watch } from "vue";

import { useGetCoverImage } from "../composables/usegetImageCover";
import TrackList from "./TrackList.vue";
import PlaylistItemSkeleton from "./PlaylistItemSkeleton.vue";

import getIcon from "../utils/getIcon";
import { useLoadingStore } from "../stores/LoadingStore";
import BaseInput from "./BaseInput.vue";
import DropDownMediaOptions from "./DropDownMediaOptions.vue";
import { useDropDown } from "../composables/useDropDown";
import { usePlayerStore } from "../stores/PlayerStore";
import { useClickOutside } from "../composables/useClickOutside";
import EmptyMediaCard from "./EmptyMediaCard.vue";
import NoSearchResult from "./NoSearchResult.vue";
import { useFileStore } from "../stores/FileStore";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
// const { isLoading } = useLoading();
const loadingStore = useLoadingStore();
const { isDropDownOpen, toggleDropDown } = useDropDown();
const playerStore = usePlayerStore();
const fileStore = useFileStore();

const router = useRouter();
const route = useRoute();
const playlistId = Number(route.params.playlistId);

const isActivePlaylist = computed(() => {
  const currentTrack = playerStore.currentTrack;

  if (!currentTrack) return false;

  const tracks = playlistStore.getTracks;

  return tracks.some((track) => track.id === currentTrack.id);
});

const tracks = computed(() => playlistStore.getTracks);
const isSearchActive = computed(() => querySearchTrack.value.trim() !== "");

const handlegetCoverImage = () => {
  if (playlistStore.playlist) {
    getCoverImage(playlistStore.playlist.coverUrl);
  }
};

const handleFetchPlaylist = async () => {
  if (!playlistId || isNaN(playlistId)) {
    console.error("Некорректный ID плейлиста:", playlistId);
    router.push("/collection");
    return;
  }

  await playlistStore.fetchPlaylist(playlistId);
};

const handlePlayFisrtTrack = () => {
  const tracks = playlistStore.getTracks;

  if (tracks.length === 0) return;

  if (isActivePlaylist.value) {
    playerStore.togglePlayingTrack();
  } else {
    playerStore.playTrack(tracks[0]);
  }
};

const querySearchTrack = ref("");

const findTrack = computed(() => {
  return {
    id: playlistId,
    title: querySearchTrack.value,
  };
});

const handleSearchTrack = async (): Promise<void> => {
  await playlistStore.findTrackInPlaylist(findTrack.value);
};

const plOptionsRef = ref<HTMLElement | null>(null);

useClickOutside(plOptionsRef, () => {
  isDropDownOpen.value = false;
});

const fileDownloadRef = ref<HTMLInputElement | null>(null);

const handleUploadTrack = (event: Event) => {
  const target = event.target;

  if (target instanceof HTMLInputElement) {
    const file = target.files?.[0];

    if (file) {
      fileStore.uploadTrackToPlaylist(file, playlistId);
    }
  }
};

onMounted(async () => {
  await handleFetchPlaylist();
  handlegetCoverImage();
});

onUnmounted(() => {
  cleanUp();
});

watch(querySearchTrack, () => {
  handleSearchTrack();
});
</script>

<template>
  <PlaylistItemSkeleton v-if="loadingStore.isLoading" />

  <div v-else class="flex flex-col gap-5 min-w-0 max-md:gap-2">
    <div
      class="flex gap-x-4 max-md:gap-x-4 max-md:flex-row max-md:items-start max-sm:flex-col max-sm:items-center max-sm:gap-4"
    >
      <div>
        <img
          class="w-50 h-50 rounded-lg object-cover flex-shrink-0"
          :src="coverImage ? coverImage : '/favorite.jpg'"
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
          class="truncate max-sm:text-center max-sm:text-4xl"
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

      <input
        type="file"
        ref="fileDownloadRef"
        @change="handleUploadTrack"
        accept="audio/*"
        class="hidden"
      />

      <button
        @click="fileDownloadRef?.click()"
        class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
        aria-label="Загрузить трек"
      >
        <component
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('upload')"
        ></component>
      </button>

      <!-- <button
        @click="modalStore.openModal('ModalAddTrackToPlaylist')"
        class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
        aria-label="Загрузить трек"
      >
        <component
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('upload')"
        ></component>
      </button> -->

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

    <NoSearchResult v-if="isSearchActive && tracks.length === 0" />

    <EmptyMediaCard v-else-if="tracks.length === 0" />

    <!-- Треки -->
    <TrackList v-else :tracks="tracks" />
  </div>
</template>
