<script setup>
import { useModalStore } from "../stores/ModalStore";

const modalStore = useModalStore();
</script>

<template>
  <div class="flex flex-col gap-2">
    <div
      title="Создание плейлиста"
      @click="modalStore.openModal('ModalCreatingPlaylist')"
      class="bg-(--dark-theme-sixth) hover:bg-(--dark-theme-third) transition-colors duration-600 easy-out cursor-pointer flex justify-center items-center text-2xl aspect-square rounded-lg"
    >
      <i class="fa-regular fa-plus"></i>
    </div>
    <p class="font-medium text-sm text-white">Cоздать плейлист</p>
  </div>
</template>

<style scoped></style>
