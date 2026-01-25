<script setup lang="ts">
import { usePlayerStore } from "../stores/PlayerStore";
import TrackListItem from "./TrackListItem.vue";
import NotFoundTrack from "./NotFoundTrack.vue";

const player = usePlayerStore();


</script>

<template>
  <div v-if="player.PLAYLIST_TRACKS.length === 0"><NotFoundTrack /></div>

  <TrackListItem
    v-else
    v-for="(track, index) in player.PLAYLIST_TRACKS"
    :key="track.id"
    :item="track"
    :index="index"
  />
</template>
