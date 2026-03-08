<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
import CollectionTitlesSkeleton from "./CollectionTitlesSkeleton.vue";
</script>

<template>
  <CollectionTitlesSkeleton />

  <animated-placeholder width="195px" height="195px" border-radius="8px" />

  <div class="flex flex-col gap-2">
    <animated-placeholder width="90px" height="22px" border-radius="0.5rem" />
    <animated-placeholder width="105px" height="22px" border-radius="0.5rem" />
  </div>
</template>
