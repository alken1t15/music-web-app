<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
</script>

<template>
  <div class="flex flex-col gap-2">
    <AnimatedPlaceholder width="40px" height="40px" border-radius="50%" />

    <div class="flex gap-2">
      <AnimatedPlaceholder width="200px" height="200px" border-radius="10px" />

      <div class="flex flex-col gap-2 flex-1">
        <AnimatedPlaceholder width="100%" height="40px" border-radius="10px" />
        <AnimatedPlaceholder width="100%" height="40px" border-radius="10px" />
      </div>
    </div>
  </div>
</template>
