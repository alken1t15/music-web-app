<script setup lang="ts">
import { RouterView } from "vue-router";

import PlayerBar from "../components/PlayerBar.vue";
import SideBar from "../components/SideBar.vue";
import Loader from "../components/Loader.vue";
import ModalCreatingPlaylist from "../components/ModalCreatingPlaylist.vue";

import { useModalStore } from "../stores/ModalStore";
import { useLoadingStore } from "../stores/LoadingStore";
import ModalEditingPlaylist from "../components/ModalEditingPlaylist.vue";

const modalStore = useModalStore();
const loadingStore = useLoadingStore();


</script>

<template>
  <div v-if="!loadingStore.isLoading" class="home__inner">
    <SideBar />

    <main
      class="main__content scrollbar-custom shadow-xl py-4 pl-4 pr-4 rounded-sm bg-(--dark-theme-color-third) text-(--dark-theme-color-gray)"
    >
      <router-view></router-view>
    </main>

    <PlayerBar />
  </div>
  <Loader v-else />
  <ModalCreatingPlaylist
    v-if="modalStore.activeModal === 'ModalCreatingPlaylist'"
  />
  <ModalEditingPlaylist v-if="modalStore.activeModal === 'ModalEditingPlaylist'"/>
</template>

<style lang="scss">
.home__inner {
  display: grid;
  grid-template-columns: auto 1fr;
  grid-template-rows: 1fr auto;
  grid-template-areas:
    "sidebar content"
    "sidebar player";
  gap: 10px;

  padding-inline-start: 0.75rem;
  padding-inline-end: 0.75rem;
  padding-block-start: 0.75rem;
  padding-block-end: 0.75rem;
  color: #fff;

  height: 100vh;
}

.sidebar {
  grid-area: sidebar;
}

.main__content {
  grid-area: content;
  overflow-y: auto;
  overflow-x: hidden;
}

.playerbar {
  grid-area: player;
}

.player-bar-controls {
  grid-template-columns: auto 1fr;
  column-gap: 1rem;
}

.fade-up-enter-active,
.fade-up-leave-active {
  transition: all 0.4s ease;
}
.fade-up-enter-from {
  opacity: 0;
  transform: translateY(100%);
}
.fade-up-enter-to {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-from {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-to {
  opacity: 0;
  transform: translateY(100%);
}

.scrollbar-custom {
  scrollbar-width: thin;
  scrollbar-color: #333 var(--dark-theme-color-third);
}
</style>
