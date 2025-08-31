<script setup lang="ts">
import TrackList from "./TrackList.vue";
import { usePlayerStore } from "../stores/PlayerStore";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useRoute } from "vue-router";
import { onMounted } from "vue";

const playerStore = usePlayerStore();
const modalStore = useModalStore();
const playlistStore = usePlaylistStore();

const route = useRoute();
const playlistId = Number(route.params.playlistId as String);

onMounted(() => playlistStore.fetchPlaylist(playlistId));

console.log(playlistStore.playList);
</script>

<template>
  <div>
    <router-link to="/collection">
      <button
        class="w-10 h-10 flex items-center justify-center rounded-full text-white bg-black/70 hover:bg-black/100 transition cursor-pointer"
      >
        <i class="fa-solid fa-arrow-left"></i>
      </button>
    </router-link>

    <!-- Основной блок -->
    <div v-if="playlistStore.playList" class="flex h-full gap-x-6 mt-6">
      <div class="flex-1">
        <div class="flex gap-x-6">
          <img
            class="w-40 md:w-48 lg:w-56 h-40 md:h-48 lg:h-56 rounded-sm shadow-lg object-cover"
            src="https://i.pinimg.com/736x/fe/21/c7/fe21c73bea5d81b74e398dea38e7265c.jpg"
          />

          <div class="flex flex-col justify-between flex-1">
            <div>
              <h1 class="font-bold text-8xl">{{ playlistStore.playList.title }}</h1>
              <p class="text-gray-300 mt-4 font-medium text-lg">
                Описание плейлиста
              </p>
            </div>

            <div class="flex gap-x-2">
              <ButtonBaseLayout type="button">
                <i class="fa-solid fa-play mr-2"></i>
                Слушать
              </ButtonBaseLayout>

              <button
                class="bg-black/50 hover:bg-black/100 text-white px-6 py-2 rounded-lg flex items-center justify-center cursor-pointer"
                @click="modalStore.openModal('ModalEditingPlaylist')"
              >
                <i class="fa-solid fa-pen"></i>
              </button>
            </div>
          </div>
        </div>

        <!-- Поиск -->
        <div class="relative mt-6">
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
          />
        </div>

        <!-- Треки -->
        <div class="mt-6">
          <TrackList />
        </div>
      </div>
    </div>
  </div>
</template>


