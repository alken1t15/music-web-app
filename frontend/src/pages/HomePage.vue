<script setup lang="ts">
import { RouterView } from "vue-router";

import PlayerBar from "../components/PlayerBar.vue";
import SideBar from "../components/SideBar.vue";
import ModalCreatingPlaylist from "../components/ModalCreatingPlaylist.vue";
import ModalEditingPlaylist from "../components/ModalEditingPlaylist.vue";

import { useModalStore } from "../stores/ModalStore";
import ModalAddTrackToPlaylist from "../components/ModalAddTrackToPlaylist.vue";
import MobilePlayerBar from "../components/MobilePlayerBar.vue";
import { onMounted, onUnmounted } from "vue";
import { usePlayerStore } from "../stores/PlayerStore";

const modalStore = useModalStore();
const playerStore = usePlayerStore();

onMounted(() => {
  window.addEventListener("pagehide", playerStore.rememberReloadPosition);
  void playerStore.restorePlayback();
});

onUnmounted(() => {
  window.removeEventListener("pagehide", playerStore.rememberReloadPosition);
  playerStore.clearTrack();
});
</script>

<template>
  <div class="home__inner">
    <SideBar />

    <main
      class="main__content scrollbar-custom shadow-xl py-4 px-4 rounded-2xl bg-(--dark-theme-primary-bg) text-white"
    >
      <router-view></router-view>
    </main>

    <PlayerBar />
    <MobilePlayerBar
      v-if="playerStore.isMobilePlayerBar"
      class="flex md:hidden"
    />
  </div>

  <ModalCreatingPlaylist
    v-if="modalStore.activeModal === 'ModalCreatingPlaylist'"
  />
  <ModalEditingPlaylist
    v-if="modalStore.activeModal === 'ModalEditingPlaylist'"
  />

  <ModalAddTrackToPlaylist
    v-if="modalStore.activeModal === 'ModalAddTrackToPlaylist'"
  ></ModalAddTrackToPlaylist>
</template>

<style scoped lang="scss">
.home__inner {
  display: grid;
  grid-template-columns: 1fr 9fr;
  grid-template-rows: 9fr 1fr;
  grid-template-areas:
    "sidebar content"
    "sidebar player";
  gap: 10px;

  padding-inline-start: 0.75rem;
  padding-inline-end: 0.75rem;
  padding-block-start: 0.75rem;
  padding-block-end: 0.75rem;

  height: 100vh;

  & {
    @media (max-width: 1023px) {
      grid-template-areas:
        "sidebar content"
        "player player";
    }

    @media (max-width: 767px) {
      grid-template-rows: minmax(0, 1fr) auto auto;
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


</style>
