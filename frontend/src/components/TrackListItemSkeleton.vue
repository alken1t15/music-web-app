<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
</script>

<template>
  <div
    class="flex justify-between items-center rounded-sm p-4 duration-300 easy-in cursor-pointerhover:text-gray-200 playlist__item "
  >
    <figure class="flex gap-x-4 items-center">
      <AnimatedPlaceholder width="40px" height="40px" border-radius="0" />

      <AnimatedPlaceholder width="40px" height="40px" border-radius="0" />

      <figcaption class="text-sm">
        <!-- <p class="font-medium"></p> -->
        <AnimatedPlaceholder width="70px" height="20px" border-radius="4px" />
      </figcaption>
    </figure>

    <div class="flex justify-between items-center gap-x-8 min-w-[75px]">

      <AnimatedPlaceholder width="38px" height="24px" border-radius="4px"/>
      <AnimatedPlaceholder width="24px" height="24px" border-radius="4px"/>
      <AnimatedPlaceholder width="24px" height="24px" border-radius="4px"/>
    </div>
  </div>
</template>

<style scoped></style>
