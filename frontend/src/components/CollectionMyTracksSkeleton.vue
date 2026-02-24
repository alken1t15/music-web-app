<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
import CollectionTitlesSkeleton from "./CollectionTitlesSkeleton.vue";
</script>

<template>
<CollectionTitlesSkeleton />
  <div class="flex gap-4">
      
    <animated-placeholder width="195px" height="195px" border-radius="8px" />

    <div class="flex flex-col gap-3">
      <animated-placeholder
        v-for="i in 4"
        width="400px"
        height="30px"
        border-radius="8px"
      />
    </div>
  </div>

  <div class="flex flex-col gap-2">
    <animated-placeholder width="90px" height="22px" border-radius="0.5rem" />
    <animated-placeholder width="105px" height="22px" border-radius="0.5rem" />
  </div>
</template>
