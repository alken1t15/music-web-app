<template>
  <div class="flex justify-between items-center">
    <TitleBase size="h3">Плейлисты</TitleBase>
  </div>

  <MediaCardList
    v-if="userStore.currentUser"
    :items="userStore.currentUser.playlists"
  />
</template>
<script setup lang="ts">
import TitleBase from "./TitleBase.vue";
import { useUserStore } from "../stores/UserStore";
import MediaCardList from "./MediaCardList.vue";

const userStore = useUserStore();
</script>
