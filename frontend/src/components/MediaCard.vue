<script setup lang="ts">

import { type Playlist } from "../types/interfaces";

const props = defineProps<{
  item: Playlist;
  covers: Record<number, string>;
}>();

</script>
<template>
  <router-link
    class="flex flex-col gap-2"
    :to="{
      name: 'playlist',
      params: {
        playlistId: item.id,
      },
    }"
  >
    <img
      class="bg-gray-700 aspect-square object-cover rounded-sm hover:scale-105 transition-transform duration-500 ease-in-out"
      :src="covers[item.id]"
    />
    <p class="font-medium text-white break-all truncate">
      {{ item.title }}
    </p>
  </router-link>
</template>
