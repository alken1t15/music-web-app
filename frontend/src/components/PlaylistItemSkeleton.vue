<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
import TrackListItemSkeleton from "./TrackListItemSkeleton.vue";
</script>

<template>
  <div class="flex gap-2">
    <AnimatedPlaceholder class="flex-shrink-0" width="200px" height="200px" border-radius="0.5rem" />

    <AnimatedPlaceholder
      class="flex self-end"
      width="100%"
      height="30px"
      border-radius="5px"
    />
  </div>
  <div class="flex gap-2 mt-6">
    <AnimatedPlaceholder
      v-for="i in 4"
      :key="i"
      width="40px"
      height="40px"
      border-radius="50%"
    />
  </div>

  <AnimatedPlaceholder class="mt-5" width="100%" height="40px" border-radius="0.5rem" />

  <TrackListItemSkeleton v-for="i in 2" :key="i"/>
</template>
