<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import { type Playlist } from "../types/interfaces";

const props = defineProps<{
  item: Playlist;
  covers: Record<number, string>;
}>();
</script>
<template>
  <router-link
    class="flex flex-col gap-2"
    :to="item.favorites ? '/collection/likes' : {
      name: 'playlist',
      params: {
        playlistId: item.id,
      },
    }"
  >
    <div>
      <MediaImage
        class="bg-gray-700 aspect-square object-cover rounded-lg hover:scale-105 transition-transform duration-600 ease-in-out"
        :src="covers[item.id]"
      />
    </div>
    <p class="font-medium break-all truncate">
      {{ item.title }}
    </p>
  </router-link>
</template>
