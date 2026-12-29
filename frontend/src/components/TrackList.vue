<script setup lang="ts">
import TrackListItem from "./TrackListItem.vue";
import { type Track } from "../types/interfaces";

interface TrackListProps {
  tracks: Track[];
}

const { tracks } = defineProps<TrackListProps>();
</script>

<template>
  <ul>
    <li v-for="(track, index) in tracks" :key="`${track.id}:${index}`">
      <TrackListItem :track="track">
        <template #actions><slot name="actions" :track="track" :index="index" /></template>
      </TrackListItem>
    </li>
  </ul>
</template>
