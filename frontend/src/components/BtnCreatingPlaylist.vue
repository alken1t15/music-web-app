<script setup>
import { useModalStore } from "../stores/ModalStore";

const modalStore = useModalStore();
</script>

<template>

  <div class="flex flex-col gap-2">
    <div
    title="Создание плейлиста"
    @click="modalStore.openModal('ModalCreatingPlaylist')"
    class="bg-(--dark-theme-playlist-color) hover:bg-blue-600 transition-colors duration-400 easy-out cursor-pointer flex justify-center items-center text-2xl aspect-square"
  >
    <i class="fa-regular fa-plus"></i>
  </div>
  <p class="font-medium text-white">Новый плейлист</p>
  </div>
  
</template>

<style scoped></style>
