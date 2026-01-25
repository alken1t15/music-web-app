<script setup lang="ts">
defineProps<{
  height?: string
  width?: string
  borderRadius?: string
}>();
</script>

<template>
  <div class="placeholder">
    &nbsp;
  </div>
</template>

<style scoped>
@keyframes loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.placeholder {
  height: v-bind(height);
  width: v-bind(width);
  border-radius: v-bind(borderRadius);

  background: linear-gradient(
    90deg,
    #3a3a3a 25%,
    #4a4a4a 50%,
    #3a3a3a 75%
  );
  background-size: 200% 100%;
  animation: loading 1.5s infinite;
  display: inline-block;
  vertical-align: middle;
}
</style>
