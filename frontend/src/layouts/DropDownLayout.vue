<script setup lang="ts">
import type { PropType } from "vue";

const props = defineProps({
  isVisible: Boolean,
  position: {
    type: String as PropType<
      | "top"
      | "bottom"
      | "left"
      | "right"
      | "topRight"
      | "bottomRight"
    >,
    default: "bottom",
  },
});

const positionClasses: Record<string, string> = {
  top: "bottom-full mb-2",
  bottom: "top-full mt-2",
  left: "right-full top-0 mr-2",
  right: "left-full top-0 ml-2",
  topRight: "bottom-full right-0 mb-2",
  bottomRight: "top-full right-0 mt-4",
};
</script>

<template>
  
  <div
    id="dropdown"
    class="absolute z-1000 divide-y divide-gray-100 rounded-lg shadow-sm w-60 bg-gray-700 cursor-pointer"
    :class="positionClasses[props.position]"
    v-if="props.isVisible"
  >
    <slot name="top-content"></slot>
    <ul
      class="text-sm text-gray-700 dark:text-gray-200 flex flex-col"
      aria-labelledby="dropdownDefaultButton"
    >
      <slot name="base"></slot>
    </ul>
    <slot name="bottom-content"></slot>
  </div>
</template>
