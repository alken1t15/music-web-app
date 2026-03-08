<script setup lang="ts">
import getIcon from "../utils/getIcon";
</script>

<template>
  <div class="flex justify-center items-center flex-col gap-2 ">
    <component
      :is="getIcon('search')"
      class="w-16 h-16 text-(--dark-theme-forth) bg-(--dark-theme-secondary) rounded-full p-2"
    ></component>
    <p class="text-(--dark-theme-fifth) text-center">
      Треки не найдены
    </p>
  </div>
</template>
