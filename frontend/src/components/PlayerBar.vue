<script setup lang="ts">
import { usePlayerStore } from "../stores/PlayerStore";
const player = usePlayerStore();

const formatTime = (seconds: number | null): string => {
  if (seconds === null || isNaN(seconds)) return "00:00";

  const minutes = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);

  return `${String(minutes).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
};

const onSeek = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const time = parseFloat(target.value);

  player.audio.currentTime = time;
};

const toggleSeek = (isSeeking: boolean) => {
  player.isSeeking = isSeeking;

  if (!player.audio) return;

  if (isSeeking) {
    player.wasPlayingBefore = player.isPlaying;
    player.pause();
    player.audio.muted = true;
  } else {
    player.audio.muted = false;

    if (player.wasPlayingBefore) {
      player.play();
    } else {
      player.pause();
    }
  }
};
</script>

<template>
  <transition name="fade-up" appear mode="out-in">
    <section
      v-if="player.currentTrack"
      class="playerbar rounded-sm bg-(--dark-theme-color-third) text-white p-4"
      aria-label="Audio player bar"
    >
      <div
        class="flex flex-wrap justify-between items-center gap-4 mx-auto h-auto"
      >
        <!-- Трек -->
        <figure class="flex items-center gap-3 min-w-[200px]">
          <img
            class="w-12 h-12 rounded object-cover"
            :src="player.currentTrack.poster"
            :alt="`Cover image for ${player.currentTrack.title}`"
          />
          <figcaption class="text-sm">
            <h4 class="font-medium text-base">{{ player.currentTrack.title }}</h4>
            <p class="text-sm text-(--dark-theme-color-gray)">{{ player.currentTrack.author }}</p>
          </figcaption>
        </figure>

        <!-- Управление -->
        <div class="flex flex-col items-center flex-1 min-w-[250px] max-w-xl">
          <div class="flex items-center justify-center gap-4 mb-2">
            <button class="cursor-pointer" aria-label="Like">
              <i
                class="fa-solid fa-heart transition-colors duration-300 ease-in hover:text-red-400"
              ></i>
            </button>

            <button
              @click="player.prevTrack"
              class="cursor-pointer"
              aria-label="Previous track"
            >
              <i class="fa-solid fa-backward"></i>
            </button>

            <button
              @click="player.togglePlayPause()"
              @keyup.space="player.togglePlayPause()"
              class="w-8 h-8 rounded-full bg-white text-black flex items-center justify-center shadow cursor-pointer"
              :aria-label="player.isPlaying ? 'Pause' : 'Play'"
            >
              <i
                :class="
                  player.isPlaying ? 'fa-solid fa-pause' : 'fa-solid fa-play'
                "
              ></i>
            </button>

            <button
              @click="player.nextTrack"
              class="cursor-pointer"
              aria-label="Next track"
            >
              <i class="fa-solid fa-forward"></i>
            </button>

            <button
              @click="player.toggleLooping"
              class="cursor-pointer"
              aria-label="Toggle loop"
            >
              <i
                :class="[
                  'fa-solid fa-repeat transition-all duration-200 ease-in-out',
                  player.isLooping
                    ? 'bg-white text-black p-1 rounded-full'
                    : 'text-white',
                ]"
              ></i>
            </button>
          </div>

          <!-- Прогресс -->
          <div class="flex items-center gap-3 px-2 w-[400px]">
            <span class="text-xs w-[40px] text-right">{{
              formatTime(player.currentTime)
            }}</span>

  
            <label class="slider">
              <input
                type="range"
                class="level"
                min="0"
                step="1"
                :max="player.duration"
                :value="player.currentTime"
                @input="onSeek"
                @mousedown="() => toggleSeek(true)"
                @mouseup="() => toggleSeek(false)"
              />
            </label>

            <span class="text-xs w-[40px]">{{
              formatTime(player.duration)
            }}</span>
          </div>
        </div>

        <!-- Громкость -->
        <div class="flex items-center gap-2 min-w-[150px]">
          <button
            class="cursor-pointer"
            @click="player.toggleMuted()"
            aria-label="Toggle mute"
          >
            <i
              :class="
                player.volume <= 0 && player.isMuted
                  ? 'fa-solid fa-volume-xmark'
                  : 'fa-solid fa-volume-high'
              "
            ></i>
          </button>

        
          <label class="slider">
            <input
              type="range"
              class="level"
              min="0"
              step="0.01"
              max="1"
              :value="player.volume"
              @input="(e) => {
                player.setVolume(Number((e.target as HTMLInputElement).value))
              }"
            />
          </label>
        </div>
      </div>
    </section>

    <section
      v-else
      class="playerbar flex items-center justify-center playerbar rounded-sm bg-(--dark-theme-color-third) text-white p-4 h-22"
      aria-label="Audio player bar"
    >
      <h1 class="font-medium text-center">Выберите трек для прослушивания</h1>
    </section>
  </transition>
</template>

<style scoped lang="scss">
.player-bar-controls {
  grid-template-columns: auto 1fr;
  column-gap: 1rem;
}

.fade-up-enter-active,
.fade-up-leave-active {
  transition: all 0.4s ease;
}
.fade-up-enter-from {
  opacity: 0;
  transform: translateY(100%);
}
.fade-up-enter-to {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-from {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-to {
  opacity: 0;
  transform: translateY(100%);
}

label {
  width: 100%;
}

.slider {
  /* slider */
  --slider-width: 100%;
  --slider-height: 6px;
  --slider-bg: rgb(82, 82, 82);
  --slider-border-radius: 999px;
  /* level */
  --level-color: #fff;
  --level-transition-duration: 0.1s;

  cursor: pointer;
  display: flex;
  align-items: center;
}

.slider .level {
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  width: var(--slider-width);
  height: var(--slider-height);
  background: var(--slider-bg);
  overflow: hidden;
  border-radius: var(--slider-border-radius);

  cursor: inherit;

  transition: height 250ms ease-out;
}

.slider .level::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 0;
  height: 0;
  -webkit-box-shadow: -200px 0 0 200px var(--level-color);
  box-shadow: -200px 0 0 200px var(--level-color);
}

.slider:hover .level {
  height: calc(var(--slider-height) * 2);
  transition: all 0.3 ease;
}
</style>
