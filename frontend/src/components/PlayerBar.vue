<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import { usePlayerStore } from "../stores/PlayerStore";
import { useGetCoverImage } from "../composables/usegetImageCover";
import TitleBase from "./TitleBase.vue";
import { onMounted, watch, computed, onUnmounted } from "vue"; // Добавил computed

import { formatTime } from "../utils/formatTime";
import RangeInput from "./RangeInput.vue";
import PlayerBarSkeleton from "./PlayerBarSkeleton.vue";
import LikeTrackButton from "./LikeTrackButton.vue";
import getIcon from "../utils/getIcon";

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
      class="playerbar rounded-2xl bg-(--dark-theme-primary-bg) p-4 min-w-0"
      aria-label="Audio player bar"
      @click.stop="player.toggleMobilePlayerBar"
    >
      <div
        class="grid grid-cols-[minmax(0,3fr)_minmax(0,4fr)_minmax(0,3fr)] gap-3 max-md:flex max-md:flex-row max-md:gap-2"
      >
        <!-- Трек -->
        <figure class="flex items-center gap-3 min-w-0 max-md:flex-1">
          <div class="shrink-0">
            <MediaImage
              class="w-15 h-15 rounded object-cover"
              :src="coverImage"
              :alt="`Cover image for ${player.currentTrack?.title}`"
            />
          </div>
          <figcaption class="text-sm min-w-0 flex-1">
<TitleBase size="h5" class="truncate">
              {{ player.currentTrack?.title }}
            </TitleBase>
            <p
              class="text-sm font-medium text-(--dark-theme-forth) hover:text-(--dark-theme-fifth) cursor-pointer transition-colors duration-200 ease-in-out"
            >
              Author
            </p>
          </figcaption>
        </figure>

        <!-- Управление -->
        <div
          class="min-w-0 flex flex-col self-center justify-self-center max-md:flex-0 max-md:w-full gap-2 text-(--dark-theme-forth) w-full"
        >
          <div class="flex items-center justify-center gap-4 max-md:mb-0">
            <button
              @click.stop="() => player.prevTrack()"
              class="cursor-pointer hover:text-(--dark-theme-fifth) transition-colors duration-300 ease-in-out max-md:hidden"
              aria-label="Previous track"
            >
              <component class="w-4 h-4" :is="getIcon('prevTrack')"></component>
            </button>

            <button
              @click.stop="player.togglePlayingTrack()"
              @keyup.space="player.togglePlayingTrack()"
              class="w-10 h-10 rounded-full bg-(--dark-theme-primary-opposite) text-(--dark-theme-fifth) flex items-center justify-center cursor-pointer"
              :aria-label="player.isPlaying ? 'pause' : 'play'"
            >
              <component
                class="w-4 h-4"
                :is="getIcon(player.isPlaying ? 'pause' : 'play')"
              ></component>
            </button>

            <button
              @click.stop="() => player.nextTrack()"
              class="cursor-pointer max-md:hidden hover:text-(--dark-theme-fifth) transition-colors duration-300 ease-in-out"
              aria-label="Next track"
            >
              <component class="w-4 h-4" :is="getIcon('nextTrack')"></component>
            </button>

            <button
              @click.stop="player.toggleLooping"
              class="grid size-7 cursor-pointer place-items-center max-md:hidden"
              aria-label="Toggle loop"
            >
              <component
                :is="getIcon('repeat')"
                :class="[
                  'w-5 h-5 transition-all duration-400 ease-in-out text-(--dark-theme-forth)',
                  player.isLooping
                    ? 'text-(--dark-theme-primary-opposite)'
                    : '',
                ]"
              ></component>
            </button>
            <LikeTrackButton class="max-md:hidden" :track-id="player.currentTrack.id" />
          </div>

          <!-- Прогресс -->
          <div class="flex items-center gap-3 px-2 max-md:hidden w-full">
            <span
              class="text-sm w-[40px] text-right text-(--dark-theme-fifth)"
              >{{ formatTime(player.currentTime) }}</span
            >

            <RangeInput />
            <span class="text-sm w-[40px] text-(--dark-theme-fifth)">{{
              formatTime(player.duration)
            }}</span>
          </div>
        </div>

        <!-- Громкость -->
        <div class="min-w-0 flex items-center justify-end gap-2 max-md:hidden">
          <button
            class="cursor-pointer"
            @click="player.toggleMuted()"
            aria-label="Toggle mute"
          >
            <component
              :is="
                getIcon(
                  player.volume <= 0 && player.isMuted ? 'mute' : 'volume',
                )
              "
              class="w-5 h-5 text-(--dark-theme-forth)"
            ></component>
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
      class="playerbar flex items-center justify-center playerbar rounded-2xl bg-(--dark-theme-primary-bg) text-white p-4 h-22"
      aria-label="Audio player bar"
    >
      <button
        class="bg-(--dark-theme-forth) p-1 w-9.5 h-9.5 rounded-full flex items-center justify-center text-white"
        title="Выберите трек для прослушивания "
      >
        <component class="w-4 h-4 text-white" :is="getIcon('play')"></component>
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
  --level-color: var(--dark-theme-fifth);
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
  background: var(--dark-theme-secondary);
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
