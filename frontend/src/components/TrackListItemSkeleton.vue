<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
</script>

<template>
  <div
    class="flex justify-between items-center rounded-sm p-4 duration-300 easy-in cursor-pointerhover:text-gray-200 playlist__item"
  >
    <figure class="flex gap-x-4 items-center">
      <AnimatedPlaceholder width="20px" height="20px" border-radius="0.5rem" />

      <AnimatedPlaceholder width="40px" height="40px" border-radius="0.25rem" />

      <figcaption class="text-sm flex flex-col gap-1.5">
        <AnimatedPlaceholder width="95px" height="20px" border-radius="8px" />
        <AnimatedPlaceholder width="60px" height="14px" border-radius="8px" />
      </figcaption>
    </figure>

    <div class="flex justify-between items-center gap-x-8 min-w-[75px]">
      
      <AnimatedPlaceholder width="24px" height="24px" border-radius="4px" />
      <AnimatedPlaceholder width="60px" height="24px" border-radius="4px" />
    </div>
  </div>
</template>

<style scoped></style>
