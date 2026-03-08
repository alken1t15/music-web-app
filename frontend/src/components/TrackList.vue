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
    <TrackListItem v-for="track in tracks" :key="track.id" :track="track" />
  </ul>
</template>
