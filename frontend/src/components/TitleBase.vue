<script setup lang="ts">
import { computed } from "vue";
import { TITLE_STYLES, type TitleSize } from "@/constants/title";

interface TitleBaseProps {
  size?: TitleSize;
}

const props = withDefaults(defineProps<TitleBaseProps>(), {
  size: "h6",
});

const titleClasses = computed(() => {
  const style = TITLE_STYLES[props.size];
  return `${style.size} ${style.weight}`;
});
</script>

<template>
  <component
    :is="props.size"
    class="leading-none m-0 text-[--dark-theme-fifth]"
    :class="titleClasses"
  >
    <slot></slot>
  </component>
</template>
