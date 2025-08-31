<script setup lang="ts">
import BtnCreatingPlaylist from "../components/BtnCreatingPlaylist.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";
import TrackList from "../components/TrackList.vue";
import { RouterLink } from "vue-router";

import { ref } from "vue";
import { useUserStore } from "../stores/UserStore";

// const playlists = [
//   {
//     id: 1,
//     coverUrl: "https://i.pinimg.com/736x/fe/21/c7/fe21c73bea5d81b74e398dea38e7265c.jpg",
//     title: "Избранное",
//     isPublic: false,
//     playlistTracks: null,
//     createdAt: "08-23-2025",
//   },
// ]

const userStore = useUserStore();
</script>
<template>
  <div>
    <TitleBaseLayout class="mb-4">Мои плейлисты</TitleBaseLayout>
    <div v-if="userStore.currentUser" class="flex gap-4 flex-wrap">
      <BtnCreatingPlaylist />
      <div v-for="pl in userStore.currentUser.playlists">
        <router-link
          :to="{
            name: 'playlist',
            params: {
              playlistId: pl.id,
            },
          }"
        >
          <div
            class="bg-gray-700 w-48 h-48 object-cover rounded-sm hover:scale-105 transtion-transform duration-500 ease-in-out"
          ></div>
          <p class="font-medium mt-2 text-white text-lg">{{ pl.title }}</p>
        </router-link>
      </div>
    </div>

    <div v-else>Загрузка коллекции треков...</div>
    <div class="grid">
      <!-- <TrackList /> -->
    </div>
  </div>
</template>
