<script setup lang="ts">
import DropDownLayout from "../layouts/DropDownLayout.vue";
import getIcon from "../utils/getIcon";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useRoute } from "vue-router";
import DropDownItemLayout from "../layouts/DropDownItemLayout.vue";
import { usePlayerStore } from "../stores/PlayerStore";

const playlistStore = usePlaylistStore();
const playerStore = usePlayerStore();
const route = useRoute();

const playlistId = Number(route.params.playlistId);
const open = defineModel<boolean>("open");

const handleRemovePlaylist = () => {
  playlistStore.deletePlaylist(playlistId);
  playerStore.clearTrack();
};
</script>

<template>
  <DropDownLayout :is-visible="open as boolean" position="bottom" size="sm">
    <template #base>
      <DropDownItemLayout @click="handleRemovePlaylist">
        <component
          class="w-4 h-4 text-(--dark-theme-forth)"
          :is="getIcon('delete')"
        ></component>
        <span>Удалить</span>
      </DropDownItemLayout>
    </template>
  </DropDownLayout>
</template>

<style scoped></style>
