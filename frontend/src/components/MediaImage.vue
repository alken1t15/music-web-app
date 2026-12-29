<script setup lang="ts">
import { ref, watch } from "vue";
import { DEFAULT_COVER } from "../constants/mediaImages";

const { src, fallback = DEFAULT_COVER, alt = "" } = defineProps<{
  src?: string | null;
  fallback?: string;
  alt?: string;
}>();
const failed = ref(false);
watch(() => src, () => { failed.value = false; });
</script>

<template>
  <img :src="src && !failed ? src : fallback" :alt="alt" @error="failed = true" />
</template>
