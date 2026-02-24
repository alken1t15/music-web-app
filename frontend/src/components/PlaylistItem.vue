<script setup lang="ts">
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";

import { useRoute, useRouter } from "vue-router";
import { computed, onMounted, ref, onUnmounted } from "vue";

import { useGetCoverImage } from "../composables/usegetImageCover";
import TrackList from "./TrackList.vue";
import PlaylistItemSkeleton from "./PlaylistItemSkeleton.vue";

import getIcon from "../utils/getIcon";
import { useLoadingStore } from "../stores/LoadingStore";
import BaseInput from "./BaseInput.vue";
import DropDownMediaOptions from "./DropDownMediaOptions.vue";
import { useDropDown } from "../composables/useDropDown";
import { usePlayerStore } from "../stores/PlayerStore";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
// const { isLoading } = useLoading();
const loadingStore = useLoadingStore();
const { isDropDownOpen } = useDropDown();
const playerStore = usePlayerStore();

const router = useRouter();
const route = useRoute();
const playlistId = Number(route.params.playlistId);

const handlegetCoverImage = () => {
  if (playlistStore.playlist) {
    getCoverImage(playlistStore.playlist.coverUrl);
  }
};

const querySearchTrack = ref("");

const findTrack = computed(() => {
  return {
    id: playlistId,
    title: querySearchTrack.value,
  };
});

const handleFetchPlaylist = async () => {
  if (!playlistId || isNaN(playlistId)) {
    console.error("Некорректный ID плейлиста:", playlistId);
    router.push("/collection");
    return;
  }

  await playlistStore.fetchPlaylist(playlistId);
};

const handleSearchTrack = async (): Promise<void> => {
  await playlistStore.findTrackInPlaylist(findTrack.value);
};

onMounted(async () => {
  await handleFetchPlaylist();
  handlegetCoverImage();
});

onUnmounted(() => {
  cleanUp();
});

const test = () => {
  console.log("test input");
};

console.log("findTrack.value: ", findTrack.value);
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
        class="flex self-end flex-1 min-w-0 overflow-hidden max-md:gap-4 max-sm:w-full"
      >
        <h1
          class="font-bold text-8xl truncate max-sm:text-center max-sm:text-4xl"
        >
          {{ playlistStore.playlist?.title }}
        </h1>
      </div>
    </div>

    <div class="flex gap-x-2 max-sm:hidden">
      <button
        class="bg-(--dark-theme-primary-opposite) rounded-full p-2 w-10 h-10 flex items-center justify-center cursor-pointer"
        aria-label="Запустить трек"
      >
        <component
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('play')"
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
        @click="modalStore.openModal('ModalAddTrackToPlaylist')"
        class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
        aria-label="Загрузить трек"
      >
        <component
          class="w-4 h-4 text-(--dark-theme-fifth)"
          :is="getIcon('uploadTrack')"
        ></component>
      </button>

      <div class="relative">
        <button
          class="bg-(--dark-theme-secondary) p-2 w-10 h-10 flex justify-center items-center rounded-full cursor-pointer hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out"
          aria-label="Дополнительные опции для плейлиста"
          @click="isDropDownOpen = !isDropDownOpen"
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
      variant="search"
      placeholder="Поиск трека..."
      v-model="querySearchTrack"
      @update:model-value="handleSearchTrack"
    >
      <template #icon>
        <component :is="getIcon('search')"></component>
      </template>
    </BaseInput>

    <!-- Треки -->

    
    <TrackList />
  </div>
</template>
