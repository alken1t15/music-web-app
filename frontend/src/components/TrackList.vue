isFavorite<script setup lang="ts">

import { usePlayerStore } from "../stores/PlayerStore";
import TrackListItem from "./TrackListItem.vue";

defineProps({
  isFavorite: {
    type: Boolean,
  }
})

// глобальный стор
const player = usePlayerStore();

// отображения индекcа текущего трека
const setCurrentActiveTrackIndex = (id: number) => {
  player.currentTrackIndex = id;
};

const handlePlayTrack = (index: number) => {
  if (player.currentTrackIndex === index) {
    player.togglePlayPause();
  } else {
    setCurrentActiveTrackIndex(index);
    player.currentTime = 0;
    player.playTrack(index);
  }
};
</script>

<template>
  <TrackListItem
    v-for="(item, index) in player.playList"
    :key="index"
    :item="item"
    :index="index"
    @selectTrack="handlePlayTrack"
  />
</template>

<style scoped>
.activeTrack {
  background-color: var(--dark-theme-color-fifth);
  color: aliceblue;
}

img.activeImg {
  background: #000;
  opacity: 0.5;
}

.loading-wave {
  width: 30px;
  height: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}

.loading-bar {
  width: 4px;
  height: 10px;
  margin: 0 2px;
  background-color: #fff;
  border-radius: 5px;
  animation: loading-wave-animation 1s ease-in-out infinite;
  animation-play-state: paused;
}

.loading-bar.playing {
  animation-play-state: running;
}

.loading-bar:nth-child(2) {
  animation-delay: 0.1s;
}

.loading-bar:nth-child(3) {
  animation-delay: 0.2s;
}

.loading-bar:nth-child(4) {
  animation-delay: 0.3s;
}

@keyframes loading-wave-animation {
  0% {
    height: 10px;
  }
  50% {
    height: 20px;
  }
  100% {
    height: 10px;
  }
}
</style>
