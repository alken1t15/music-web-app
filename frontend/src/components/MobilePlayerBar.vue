<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import { usePlayerStore } from "../stores/PlayerStore";
import { onMounted, onUnmounted, watch } from "vue";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useRoute } from "vue-router";
import { formatTime } from "../utils/formatTime";
import { truncateText } from "../utils/truncateText";
import LikeTrackButton from "./LikeTrackButton.vue";
import RangeInput from "./RangeInput.vue";
import { useGetCoverImage } from "../composables/usegetImageCover";

const playerStore = usePlayerStore();
const playlistStore = usePlaylistStore();

const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();

const handlegetCoverImage = () => {
  if (playerStore.currentTrack) {
    getCoverImage(playerStore.currentTrack.coverUrl);
  }
};

const route = useRoute();
const playlistId = Number(route.params.playlistId);

const handleFetchPlaylist = () => {
  playlistStore.fetchPlaylist(playlistId);
};

watch(
  () => playerStore.currentTrack,
  () => {
    handlegetCoverImage();
  },
  { deep: true },
);

onMounted(() => {
  handleFetchPlaylist;
  handlegetCoverImage;
});

onUnmounted(() => {
  cleanUp();
});
</script>
<template>
  <transition name="slide-up">
    <div
      v-if="playerStore.isMobilePlayerBar"
      class="fixed inset-0 bg-(--dark-theme-color-secondary) text-white flex flex-col items-center p-4"
    >
      <div class="w-full relative">
        <button
          class="absolute top-0 left-0 cursor-pointer"
          @click="playerStore.toggleMobilePlayerBar"
        >
          <i class="fa-solid fa-arrow-down"></i>
        </button>
      </div>

      <MediaImage
        :src="coverImage"
        class="w-64 h-64 rounded-2xl my-10 object-cover"
      />

      <p class="text-lg font-semibold text-center w-64">
        {{ truncateText(playerStore.currentTrack!.title, 20) }}
      </p>

      <!-- Прогресс -->
      <div class="flex items-center gap-3 px-2 w-64 justify-center">
        <RangeInput />
      </div>

      <!--Время прогресса бара-->
      <div class="flex justify-between w-64 mt-2">
        <span class="inline-flex text-xs w-[40px] text-right">{{
          formatTime(playerStore.currentTime)
        }}</span>

        <span class="inline-flex text-xs w-[40px]">{{
          formatTime(playerStore.duration)
        }}</span>
      </div>

      <div class="flex justify-center gap-6 mt-6">
        <button
          @click="() => playerStore.prevTrack()"
          class="cursor-pointer"
          aria-label="Previous track"
        >
          <i class="fa-solid fa-backward"></i>
        </button>

        <button
          @click="playerStore.togglePlayingTrack()"
          @keyup.space="playerStore.togglePlayingTrack()"
          class="w-8 h-8 rounded-full bg-white text-black flex items-center justify-center shadow cursor-pointer"
          :aria-label="playerStore.isPlaying ? 'Pause' : 'Play'"
        >
          <i
            :class="
              playerStore.isPlaying ? 'fa-solid fa-pause' : 'fa-solid fa-play'
            "
          ></i>
        </button>

        <button
          @click="() => playerStore.nextTrack()"
          class="cursor-pointer"
          aria-label="Next track"
        >
          <i class="fa-solid fa-forward"></i>
        </button>

        <button
          @click="playerStore.toggleLooping"
          class="grid size-7 cursor-pointer place-items-center"
          aria-label="Toggle loop"
        >
          <i
            :class="[
              'fa-solid fa-repeat transition-all duration-200 ease-in-out',
              playerStore.isLooping
                ? 'bg-white text-black p-1 rounded-full'
                : 'text-white',
            ]"
          ></i>
        </button>
        <LikeTrackButton v-if="playerStore.currentTrack" :track-id="playerStore.currentTrack.id" />
      </div>
    </div>
  </transition>
</template>

<style scoped>
/*Анимации для плавности*/
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.5s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  transform: translateY(100%);
  opacity: 0;
}
</style>
