<script setup lang="ts">
import { usePlayerStore } from '../stores/PlayerStore';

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
    } else {
      playerStore.pause();
    }
  }
};

</script>

<template>
  <label class="slider w-full">
    <input
      type="range"
      class="level"
      min="0"
      step="1"
      :max="playerStore.duration"
      :value="playerStore.currentTime"
      @input="onSeek"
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
    #fff var(--progress),
    /* от начала */ #ababab var(--progress) /* дальше (не проиграно)*/
  );
  cursor: pointer;
  transition: background 0.2s ease;
}

/* thumb — кружочек */
.level::-webkit-slider-thumb {
  appearance: none;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #fff;
  border: 2px solid #000;
  cursor: pointer;
  margin-top: 0px; /* выравнивание по центру трека */
  transition: transform 0.15s ease;
}

.level::-webkit-slider-thumb:hover {
  transform: scale(1.2);
}

.level::-moz-range-thumb {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #fff;
  border: 2px solid var(--dark-theme-color-gray);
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
