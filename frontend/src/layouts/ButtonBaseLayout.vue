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
    class="bg-(--dark-theme-primary-opposite) transition-colors duration-400 easy-out text-white p-2 rounded-lg cursor-pointer font-medium text-center"
  >
    <slot></slot>
  </button>
</template>
