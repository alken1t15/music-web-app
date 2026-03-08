<template>
  <MediaCollectionListLayout>
    <BtnCreatingPlaylist v-if="!isShowing" />
    <MediaCard
      v-for="pl in visibleItems"
      :key="pl.id"
      :item="pl"
      :covers="posters"
    ></MediaCard>
  </MediaCollectionListLayout>
</template>

<script setup lang="ts">
import { type Playlist } from "../types/interfaces";
import MediaCollectionListLayout from "../layouts/MediaCollectionListLayout.vue";
import MediaCard from "./MediaCard.vue";
import { usePosters } from "../composables/useSetPoster";
import { computed, onMounted, onUnmounted, watch } from "vue";
import BtnCreatingPlaylist from "./BtnCreatingPlaylist.vue";

interface MediaCardListProps {
  items: Playlist[];
  limit?: number;
  isShowing?: boolean;
}

const props = withDefaults(defineProps<MediaCardListProps>(), {
  limit: 8,
  isShowing: false,
});

const { posters, loadPosters, cleanUp } = usePosters();

const visibleItems = computed(() => {
  if (!props.items) return [];
  if (!props.limit) return props.items;

  return props.items.slice(0, props.limit);
});

onMounted(async () => await loadPosters(props.items));
watch(() => props.items, loadPosters);

onUnmounted(() => cleanUp());
</script>
