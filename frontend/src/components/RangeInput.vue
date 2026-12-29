<script setup lang="ts">
import { usePlayerStore } from "../stores/PlayerStore";

const playerStore = usePlayerStore();

const onSeek = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const time = parseFloat(target.value);

  playerStore.audio.currentTime = time;
};

const toggleSeek = (isSeeking: boolean) => {
  playerStore.isSeeking = isSeeking;

  if (!playerStore.audio) return;

  if (isSeeking) {
    playerStore.wasPlayingBefore = playerStore.isPlaying;
    playerStore.pause();
    playerStore.audio.muted = true;
  } else {
    playerStore.audio.muted = false;

    if (playerStore.wasPlayingBefore) {
      playerStore.play();
      playerStore.saveSeekPosition();
    } else {
      playerStore.pause();
    }
  }
};
</script>

<template>
  <label class="slider">
    <input
      type="range"
      class="level w-full"
      min="0"
      step="1"
      :max="playerStore.duration"
      :value="playerStore.currentTime"
      @input="onSeek"
      @change="playerStore.saveSeekPosition()"
      @mousedown="() => toggleSeek(true)"
      @mouseup="() => toggleSeek(false)"
      :style="{
        '--progress': `${
          (playerStore.currentTime / playerStore.duration) * 100
        }%`,
      }"
    />
  </label>
</template>

<style scoped lang="scss">
.level {
  appearance: none;
  width: 100%;
  height: 6px;
  border-radius: 10px;
  background: linear-gradient(
    to right,
    #f3f3f3 var(--progress),
    /* от начала */ #3c3c3c var(--progress) /* дальше (не проиграно)*/
  );
  cursor: pointer;
  transition: background 0.2s ease;
}

/* thumb — кружочек */
.level::-webkit-slider-thumb {
  appearance: none;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--dark-theme-forth);

  cursor: pointer;
  margin-top: 0px; /* выравнивание по центру трека */
  transition: transform 0.15s ease;
}

.level::-webkit-slider-thumb:hover {
  transform: scale(1.2);
}

.level::-moz-range-thumb {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--dark-theme-forth);
  cursor: pointer;
}

/* при фокусе клавишами */
.level:focus-visible {
  outline: none;
}

.level:focus-visible::-webkit-slider-thumb {
  box-shadow: 0 0 0 4px rgba(197, 111, 255, 0.3);
}
</style>
