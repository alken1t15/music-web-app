<script setup lang="ts">
import { type ButtonBaseType } from "../types/types";

const props = defineProps<{
  type: ButtonBaseType;
  disabled?: boolean;
}>();
</script>

<template>
  <button
    v-bind="$attrs"
    :type="props.type ?? 'button'"
    :disabled="props.disabled ?? false"
    class="bg-(--dark-theme-color-fifth) transition-colors duration-400 easy-out hover:bg-blue-600 text-white p-2 rounded-lg w-[120px] cursor-pointer font-medium"
  >
    <slot></slot>
  </button>
</template>
