<script setup lang="ts">
import { usePlayerStore } from "../stores/PlayerStore";
import TrackListItem from "./TrackListItem.vue";
import NotFoundTrack from "./NotFoundTrack.vue";

const player = usePlayerStore();
</script>

<template>
  <ul>
    <TrackListItem
      v-for="(track) in player.PLAYLIST_TRACKS"
      :key="track.id"
      :track="track"
    />
  </ul>
</template>
