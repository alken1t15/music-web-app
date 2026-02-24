<script setup lang="ts">
const emit = defineEmits<{
  (e: "click"): void;
}>();

const handleClick = () => {
  emit('click');
}
</script>

<template>
  <li>
    <button
      class="w-full flex items-center p-2 hover:bg-(--dark-theme-third) transition-colors duration-600 ease-in-out rounded-sm gap-2 cursor-pointer"
      @click="handleClick"
    >
      <slot />
    </button>
  </li>
</template>
