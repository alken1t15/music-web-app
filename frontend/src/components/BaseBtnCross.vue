<script setup lang="ts">
import getIcon from "../utils/getIcon";
import { computed, useAttrs } from "vue";

defineOptions({
  inheritAttrs: false,
});

interface Props {
  size?: string;
  disabled?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  size: "md",
  disabled: false,
});

const sizeClasses = computed(() => {
  switch (props.size) {
    case "sm":
      return "w-6 h-6";
    case "lg":
      return "w-12 h-12";
    default:
      return "w-8 h-8";
  }
});

const iconSize = computed(() => {
  switch (props.size) {
    case "sm":
      return "w-3 h-3";
    case "lg":
      return "w-6 h-6";
    default:
      return "w-4 h-4";
  }
});

const emit = defineEmits<{
  (e: "click", event: MouseEvent): void;
}>();

const attrs = useAttrs();
</script>

<template>
  <button
    type="button"
    :class="[
      'cursor-pointer rounded-full p-2 flex items-center justify-center transition-colors duration-300 ease-in-out',
      'text-(--dark-theme-forth)',
      'hover:bg-(--dark-theme-third) hover:opacity-100  hover:text-(--dark-theme-fifth)',
      sizeClasses,
    ]"
    v-bind="attrs"
    :disabled="disabled"
    @click="emit('click', $event)"
  >
    <component :is="getIcon('cross')" :class="iconSize"></component>
  </button>
</template>
