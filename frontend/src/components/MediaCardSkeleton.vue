<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
</script>

<template>
  <div class="flex flex-col gap-2">
    <AnimatedPlaceholder
    width="100%"
    height="100%" 
    border-radius="0.25rem" />
    <AnimatedPlaceholder width="100%" border-radius="0.25rem" />
  </div>
</template>
