<script setup lang="ts">
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";

import { useRoute, useRouter } from "vue-router";
import { computed, onMounted, ref, onUnmounted } from "vue";

import { useGetCoverImage } from "../composables/usegetImageCover";
import TrackList from "./TrackList.vue";
import TrackListSkeleton from "./TrackListSkeleton.vue";
import PlaylistItemSkeleton from "./PlaylistItemSkeleton.vue";
import { useLoading } from "../composables/useLoading";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
const { isLoading } = useLoading();

const router = useRouter();
const route = useRoute();
const playlistId = Number(route.params.playlistId);

const handlegetCoverImage = () => {
  if (playlistStore.playlist) {
    getCoverImage(playlistStore.playlist.coverUrl);
  }
};

const querySearch = ref("");

const findTrack = computed(() => {
  return {
    id: playlistId,
    title: querySearch.value,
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

const handleSearchTrack = async () => {
  await playlistStore.findTrackInPlaylist(findTrack.value);
};

const goBack = () => {
  router.back();
};

onMounted(async () => {
  await handleFetchPlaylist();
  handlegetCoverImage();
});

onUnmounted(() => {
  cleanUp();
});
</script>

<template>
  <div class="flex flex-col gap-3 max-md:gap-2">
    <div>
      <button
        @click="goBack"
        class="w-10 h-10 flex items-center justify-center rounded-full text-white bg-black/70 hover:bg-black/100 transition cursor-pointer"
      >
        <i class="fa-solid fa-arrow-left"></i>
      </button>
    </div>

    <!--Skeleton--->
    <PlaylistItemSkeleton v-if="isLoading" />
    <!-- Основной блок -->
    <div
      v-else-if="playlistStore.playlist"
      class="flex flex-col h-full gap-4 min-w-0"
    >
      <div
        class="flex gap-x-6 max-md:gap-x-4 max-md:flex-row max-md:items-start max-sm:flex-col max-sm:items-center max-sm:gap-4"
      >
        <img
          class="w-50 h-50 rounded-sm shadow-lg object-cover flex-shrink-0"
          :src="coverImage ? coverImage : '/favorite.jpg'"
        />

        <div
          class="flex flex-col justify-between flex-1 min-w-0 overflow-hidden max-md:gap-4 max-sm:w-full"
        >
          <h1
            class="font-bold text-6xl truncate max-sm:text-center max-sm:text-4xl"
          >
            {{ playlistStore.playlist.title }}
          </h1>

          <div class="flex justify-between items-end max-sm:hidden">
            <div class="flex gap-x-2 h-full">
              <button
                class="bg-blue-600 text-white px-6 py-2 rounded-lg flex items-center justify-center cursor-pointer"
                @click="modalStore.openModal('ModalEditingPlaylist')"
              >
                <i class="fa-solid fa-pen"></i>
              </button>

              <div>
                <label
                  class="bg-blue-600 w-[180px] h-[40px] inline-flex justify-center items-center rounded-lg cursor-pointer"
                  @click="modalStore.openModal('ModalAddTrackToPlaylist')"
                >
                  Загрузить трек
                </label>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Поиск -->
      <div class="relative">
        <svg
          class="absolute left-3 top-3 text-white group-focus-within:text-white transition"
          xmlns="http://www.w3.org/2000/svg"
          width="20"
          height="20"
          viewBox="0 0 24 24"
        >
          <path
            fill="currentColor"
            fill-rule="evenodd"
            d="M14.385 15.446a6.75 6.75 0 1 1 1.06-1.06l5.156 5.155a.75.75 0 1 1-1.06 1.06zm-7.926-1.562a5.25 5.25 0 1 1 7.43-.005l-.005.005l-.005.004a5.25 5.25 0 0 1-7.42-.004"
            clip-rule="evenodd"
          />
        </svg>

        <input
          type="text"
          class="w-full py-2 pl-10 rounded-md bg-gray-700 border border-gray-600 focus:outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-600 focus:text-white transition"
          placeholder="Поиск трека"
          v-model="querySearch"
          @input="handleSearchTrack"
        />
      </div>

      <!-- Треки -->

      <div v-if="isLoading">
        <TrackListSkeleton />
      </div>

      <div v-else>
        <TrackList />
      </div>
    </div>
  </div>
</template>
