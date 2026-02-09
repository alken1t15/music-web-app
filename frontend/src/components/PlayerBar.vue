<script setup lang="ts">
import { usePlayerStore } from "../stores/PlayerStore";
import { useGetCoverImage } from "../composables/usegetImageCover";
import { onMounted, watch, computed, onUnmounted } from "vue"; // Добавил computed

import { formatTime } from "../utils/formatTime";
import RangeInput from "./RangeInput.vue";
import PlayerBarSkeleton from "./PlayerBarSkeleton.vue";

const player = usePlayerStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();

// Добавляем computed для отслеживания загрузки текущего трека
const isCurrentTrackLoading = computed(() => {
  return player.currentTrack
    ? player.isTrackLoading(player.currentTrack.id)
    : false;
});

const handlegetCoverImage = () => {
  if (player.currentTrack) {
    getCoverImage(player.currentTrack.coverUrl);
  }
};

watch(
  () => player.currentTrack,
  () => {
    handlegetCoverImage();
  },
  { deep: true },
);

onMounted(handlegetCoverImage);

onUnmounted(() => {
  cleanUp();
});
</script>

<template>
  <transition name="fade-up" appear mode="out-in">
    <!-- Скелетон при загрузке -->
    <PlayerBarSkeleton v-if="player.currentTrack && isCurrentTrackLoading" />

    <!-- Обычный плейер (когда не грузится) -->
    <section
      v-else-if="player.currentTrack"
      class="playerbar rounded-sm bg-(--dark-theme-color-third) text-white p-4 min-w-0"
      aria-label="Audio player bar"
      @click.stop="player.toggleMobilePlayerBar"
    >
      <div
        class="grid grid-cols-[1fr_3fr_1fr] max-md:flex max-md:flex-row max-md:gap-2"
      >
        <!-- Трек -->
        <figure class="flex items-center gap-3 min-w-0 max-md:flex-1">
          <img
            class="w-12 h-12 rounded object-cover flex-shrink-0"
            :src="coverImage ? coverImage : '/favorite.jpg'"
            :alt="`Cover image for ${player.currentTrack?.title}`"
          />
          <figcaption class="text-sm min-w-0">
            <h4 class="font-medium text-base truncate">
              {{ player.currentTrack?.title }}
            </h4>
          </figcaption>
        </figure>

        <!-- Управление -->
        <div
          class="flex flex-col self-center justify-self-center flex-1 md:min-w-[250px] max-w-xl max-md:flex-0 max-md:w-full"
        >
          <div class="flex items-center justify-center gap-4 mb-2 max-md:mb-0">
            <button class="cursor-pointer" aria-label="Like">
              <i
                class="fa-solid fa-heart text-gray-400 transition-colors duration-300 ease-in hover:text-red-400"
              ></i>
            </button>

            <button
              @click.stop="() => player.prevTrack()"
              class="cursor-pointer max-md:hidden"
              aria-label="Previous track"
            >
              <i class="fa-solid fa-backward"></i>
            </button>

            <button
              @click.stop="player.togglePlayingTrack()"
              @keyup.space="player.togglePlayingTrack()"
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
              @click.stop="() => player.nextTrack()"
              class="cursor-pointer max-md:hidden"
              aria-label="Next track"
            >
              <i class="fa-solid fa-forward"></i>
            </button>

            <button
              @click.stop="player.toggleLooping"
              class="cursor-pointer max-md:hidden"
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
          <div class="flex items-center gap-3 px-2 w-[400px] max-md:hidden">
            <span class="text-xs w-[40px] text-right">{{
              formatTime(player.currentTime)
            }}</span>

            <RangeInput />
            <span class="text-xs w-[40px]">{{
              formatTime(player.duration)
            }}</span>
          </div>
        </div>

        <!-- Громкость -->
        <div class="flex items-center justify-end gap-2 max-md:hidden">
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

          <label class="slider max-w-[120px] w-full max-md:hidden">
            <input
              type="range"
              class="level"
              min="0"
              step="0.01"
              max="1"
              :value="player.volume"
              @input="
                (e) => {
                  player.setVolume(
                    Number((e.target as HTMLInputElement).value),
                  );
                }
              "
            />
          </label>
        </div>
      </div>
    </section>

    <!-- Пустой плейер (когда нет трека) -->
    <section
      v-else
      class="playerbar flex items-center justify-center playerbar rounded-sm bg-(--dark-theme-color-third) text-white p-4 h-22"
      aria-label="Audio player bar"
    >
      <button
        class="bg-white p-1 w-8 h-8 rounded-full text-gray-700 opacity-50"
        title="Выберите трек для прослушивания"
      >
        <i :class="'fa-solid fa-play'"></i>
      </button>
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
  display: -webkit-inline-box;
  display: -ms-inline-flexbox;
  display: inline-flex;
  -webkit-box-align: center;
  -ms-flex-align: center;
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
  -webkit-transition: height var(--level-transition-duration);
  -o-transition: height var(--level-transition-duration);
  transition: height var(--level-transition-duration);
  cursor: inherit;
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
}
</style>
