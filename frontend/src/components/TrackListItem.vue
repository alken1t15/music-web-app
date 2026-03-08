<script setup lang="ts">
import { computed, onMounted, onUnmounted } from "vue";
import { type Track } from "../types/interfaces";
import { usePlayerStore } from "../stores/PlayerStore";
import { useGetCoverImage } from "../composables/usegetImageCover";

import getIcon from "../utils/getIcon";

const player = usePlayerStore();

const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();

const { track } = defineProps<{
  track: Track;
}>();

const formattedTime = computed(() => {
  const _minutes = Math.floor(track.durationSec / 60);
  const _seconds = track.durationSec % 60;

  return `${_minutes}:${_seconds.toString().padStart(2, "0")}`;
});

const handlePlayTrack = () => {
  if (player.currentTrackId === track.id) {
    player.togglePlayingTrack();
    return;
  }

  player.playTrack(track);
};

const handleGetImageCover = () => {
  getCoverImage(track.coverUrl);
};

onMounted(handleGetImageCover);

onUnmounted(() => {
  cleanUp();
});
</script>

<template>
  <div
    @click="handlePlayTrack"
    class="flex justify-between items-center rounded-lg py-2.5 px-3 transition-colors duration-600 easy-in-out cursor-pointer hover:bg-(--dark-theme-secondary) hover:text-gray-200 playlist__item min-w-0"
  >
    <figure class="flex gap-x-4 items-center min-w-0 overflow-hidden">
      <div class="w-10 h-10 flex justify-center items-center flex-shrink-0">
        <div v-if="player.currentTrackId === track.id">
          <div
            class="player-circle"
            v-if="player.isPlaying"
            :class="{
              playing: player.isPlaying,
            }"
          ></div>

          <button
            class="bg-(--dark-theme-secondary) p-2.5 rounded-full flex justify-center items-center"
            v-else
          >
            <component
              class="text-(--dark-theme-fifth) w-5 h-5"
              :is="getIcon('play')"
            ></component>
          </button>
        </div>

        <div v-else>
          <button>
            <component
              class="text-(--dark-theme-fifth) w-5 h-5"
              :is="getIcon('play')"
            ></component>
          </button>
        </div>
      </div>

      <div>
        <img
          class="w-10 h-10 rounded object-cover flex-shrink-0"
          :src="coverImage ? coverImage : '/favorite.jpg'"
          alt="cover"
        />
      </div>

      <figcaption class="text-sm min-w-0 flex-1 overflow-hidden">
        <p class="font-bold truncate">{{ track.title }}</p>
        <p class="text-sm font-medium text-(--dark-theme-forth)">Author</p>
      </figcaption>
    </figure>

    <div
      class="flex justify-between items-center gap-x-4 flex-shrink-0 max-md:hidden"
    >
      <component
        :is="getIcon('heart')"
        class="w-5 h-5 text-(--dark-theme-forth) transition-colors duration-300 ease-in hover:text-red-400"
      ></component>

      <p>{{ formattedTime }}</p>
    </div>

    <div class="md:hidden ml-2">
      <i class="fa-solid fa-ellipsis"></i>
    </div>
  </div>
</template>

<style scoped>
.activeTrack {
  background-color: var(--dark-theme-sixth);
  color: aliceblue;
}

img.activeImg {
  background: #000;
  opacity: 0.5;
}

.player-circle {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--dark-theme-primary-opposite);
  transition: transform 3s ease;
}

/* Пульс при активном треке */

.player-circle.playing {
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }

  50% {
    transform: scale(1);
    opacity: 1;
  }

  100% {
    transform: scale(0.8);
    opacity: 1;
  }
}
</style>
