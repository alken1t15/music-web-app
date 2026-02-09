<script setup lang="ts">
import { RouterView } from "vue-router";

import PlayerBar from "../components/PlayerBar.vue";
import SideBar from "../components/SideBar.vue";
import ModalCreatingPlaylist from "../components/ModalCreatingPlaylist.vue";
import ModalEditingPlaylist from "../components/ModalEditingPlaylist.vue";

import { useModalStore } from "../stores/ModalStore";
import ModalAddTrackToPlaylist from "../components/ModalAddTrackToPlaylist.vue";
import MobilePlayerBar from "../components/MobilePlayerBar.vue";
import { onUnmounted } from "vue";
import { usePlayerStore } from "../stores/PlayerStore";

const modalStore = useModalStore();
const playerStore = usePlayerStore();

onUnmounted(() => {
  playerStore.currentTrack = null;
  playerStore.currentTrackId = null;
  playerStore.pause();
});
</script>

<template>
  <div class="home__inner">
    <SideBar />

    <main
      class="main__content scrollbar-custom shadow-xl py-4 px-4 rounded-sm bg-(--dark-theme-color-third) text-white"
    >
      <router-view></router-view>
    </main>

    <PlayerBar />
    <MobilePlayerBar
      v-if="playerStore.isMobilePlayerBar"
      class="flex md:hidden"
    />
  </div>

  <!-- <Loader v-else /> -->

  <ModalCreatingPlaylist
    v-if="modalStore.activeModal === 'ModalCreatingPlaylist'"
  />
  <ModalEditingPlaylist
    v-if="modalStore.activeModal === 'ModalEditingPlaylist'"
  />
  <!-- <ModalAddingTrack v-if="modalStore.activeModal === 'ModalAddingTrack'" /> -->
  <ModalAddTrackToPlaylist
    v-if="modalStore.activeModal === 'ModalAddTrackToPlaylist'"
  ></ModalAddTrackToPlaylist>
</template>

<style scoped lang="scss">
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

  & {
    @media (max-width: 1023px) {
      grid-template-areas:
        "sidebar content"
        "player player";
    }

    @media (max-width: 767px) {
      grid-template-areas:
        "content content"
        "player player"
        "sidebar sidebar";
    }
  }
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
