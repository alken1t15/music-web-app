<script setup lang="ts">
interface ShowAllMediaCardProps {
  to: string;
}

const { to } = defineProps<ShowAllMediaCardProps>();

import { RouterLink } from "vue-router";
</script>

<template>
  <RouterLink
    :to="to"
    class="flex gap-2 items-center relative after:content-[''] after:absolute after:left-0 after:bottom-0 after:w-0 after:h-[2px] after:bg-white after:transtion-all after:duration-300 hover:after:w-full max-xs:mt-2 max-md:underline font-medium"
  >
    <slot></slot>
  </RouterLink>
</template>
