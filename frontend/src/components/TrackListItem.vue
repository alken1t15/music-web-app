<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { type Track } from "../types/interfaces";
import { usePlayerStore } from "../stores/PlayerStore";
import { useModalStore } from "../stores/ModalStore";

import DropDownLayout from "../layouts/DropDownLayout.vue";
import { useGetCoverImage } from "../composables/usegetImageCover";
import { useLoading } from "../composables/useLoading";

const player = usePlayerStore();
const modalStore = useModalStore();
const { coverImage, getCoverImage } = useGetCoverImage();
const { startLoading, stopLoading } = useLoading();

const props = defineProps<{
  item: Track;
  index: number;
}>();

const { durationSec, title, coverUrl, id } = props.item;

const isHoveredIndex = ref<number | null>(null);

const isOpenDropDown = ref(false);
const isSubDropDown = ref(false);

const toggleDropDown = () => {
  isOpenDropDown.value = !isOpenDropDown.value;
  isSubDropDown.value = false;
};

const toggleSubDropDown = () => {
  isSubDropDown.value = !isSubDropDown.value;
};

const handleOpenModal = () => {
  modalStore.openModal("ModalCreatingPlaylist");
  isOpenDropDown.value = false;
  isSubDropDown.value = false;
};

const formattedTime = computed(() => {
  const _minutes = Math.floor(durationSec / 60);
  const _seconds = durationSec % 60;

  return `${_minutes}:${_seconds.toString().padStart(2, "0")}`;
});

const handlePlayTrack = async () => {
  if (player.currentTrackId === id) {
    player.togglePlayingTrack();
  }
  try {
    startLoading();
    await player.playTrack(props.item);
  } finally {
    stopLoading();
  }
};

const handleGetImageCover = () => {
  getCoverImage(coverUrl);
};

onMounted(handleGetImageCover);
</script>

<template>
  <div
    @mouseenter="isHoveredIndex = index"
    @mouseleave="isHoveredIndex = null"
    @click="handlePlayTrack"
    class="flex justify-between items-center rounded-sm p-4 duration-300 easy-in cursor-pointer hover:bg-(--dark-theme-color-secondary) hover:text-gray-200 playlist__item min-w-0"
    :class="{
      activeTrack: id === player.currentTrackId,
    }"
  >
    <figure class="flex gap-x-4 items-center min-w-0 overflow-hidden">
      <div class="w-10 h-10 flex justify-center items-center flex-shrink-0">
        <div v-if="player.currentTrackId === id">
          <div class="loading-wave">
            <div
              v-if="player.isPlaying"
              v-for="elem in 4"
              :key="elem"
              class="loading-bar"
              :class="{
                playing: player.isPlaying,
              }"
            ></div>

            <div v-else>
              <i class="fa-solid fa-play"></i>
            </div>
          </div>
        </div>

        <div v-else>
          <i class="fa-solid fa-play"></i>
        </div>
      </div>

      <img
        class="w-10 h-10 rounded object-cover flex-shrink-0"
        :src="coverImage ? coverImage : '/favorite.jpg'"
        alt="cover"
      />

      <figcaption class="text-sm min-w-0 flex-1 overflow-hidden">
        <p class="font-medium truncate">{{ title }}</p>
      </figcaption>
    </figure>

    <div
      class="flex justify-between items-center gap-x-8 min-w-[75px] ml-2 flex-shrink-0 max-md:hidden"
    >
      <div>
        <p>{{ formattedTime }}</p>
      </div>

      <div>
        <i
          class="fa-solid fa-heart fa-lg transition-colors duration-300 ease-in text-gray-400 hover:text-red-400"
        ></i>
      </div>

      <div @click.stop="toggleDropDown" class="relative w-6 text-center">
        <i class="fa-solid fa-ellipsis-vertical"></i>

        <div class="text-left">
          <DropDownLayout
            v-if="isOpenDropDown"
            :is-visible="isOpenDropDown"
            position="topRight"
          >
            <template #base>
              <li
                class="block px-4 py-2 duration-600 ease-in-out hover:bg-gray-600 hover:text-white hover:rounded-lg relative cursor-pointer"
              >
                <button
                  @click.stop="toggleSubDropDown"
                  class="flex items-center justify-between w-full"
                >
                  Добавить в плейлист
                  <svg
                    class="w-2.5 h-2.5 ms-3 transition-transform"
                    :class="{
                      '-rotate-90': !isSubDropDown,
                      'rotate-90': isSubDropDown,
                    }"
                    viewBox="0 0 6 10"
                  >
                    <path
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      d="M1 9l4-4-4-4"
                    />
                  </svg>
                </button>

                <DropDownLayout
                  v-if="isSubDropDown"
                  :isVisible="isSubDropDown"
                  position="left"
                >
                  <template #base>
                    <ul>
                      <li
                        class="px-4 py-2 hover:bg-gray-600 hover:rounded-lg"
                        @click.stop="handleOpenModal"
                      >
                        <i class="fa-solid fa-plus mr-2"></i>
                        <span>Создать новый плейлист</span>
                      </li>
                    </ul>
                  </template>
                </DropDownLayout>
              </li>
            </template>
          </DropDownLayout>
        </div>
      </div>
    </div>

    <div class="md:hidden ml-2">
      <i class="fa-solid fa-ellipsis"></i>
    </div>
  </div>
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
  width: 20px;
  height: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 99;
}

.loading-bar {
  width: 4px;
  height: 10px;
  margin: 0 2px;
  background-color: #fff;
  border-radius: 5px;
  animation: loading-wave-animation 1s ease-in-out infinite;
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
