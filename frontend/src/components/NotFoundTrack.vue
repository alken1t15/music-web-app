<script setup lang="ts">
import getIcon from "../utils/getIcon";
import TitleBase from "./TitleBase.vue";
</script>

<template>
  <div class="text-center d-flex justify-center items-center h-full flex-col">
    <div class="bg-(--dark-theme-secondary) inline-flex rounded-full p-4">
      <!-- <i class="fa-solid fa-magnifying-glass text-5xl"></i> -->
      <component :is="getIcon('search')" class="w-10 h-10"></component>
    </div>

    <TitleBase size="h6" class="block mt-2">Не найден подходящий трек</TitleBase>
  </div>
</template>
