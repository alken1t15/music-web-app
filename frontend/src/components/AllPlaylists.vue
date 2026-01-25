<template>
  <div class="flex justify-between items-center">
    <TitleBaseLayout class="mb-4">Плейлисты</TitleBaseLayout>
  </div>

  <MediaCardList
    v-if="userStore.currentUser"
    :items="userStore.currentUser.playlists"
  />
</template>
<script setup lang="ts">
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";
import { useUserStore } from "../stores/UserStore";
import MediaCardList from "./MediaCardList.vue";

const userStore = useUserStore();
</script>
