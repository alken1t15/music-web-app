<script setup lang="ts">
import TrackListItemSkeleton from './TrackListItemSkeleton.vue';

</script>

<template>
  <TrackListItemSkeleton v-for="n in 6" :key="n"/>
</template>
