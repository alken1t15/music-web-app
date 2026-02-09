<script setup lang="ts">
// import type { PropType } from "vue";

interface DropDownLayoutProps {
  isVisible: boolean;
  position: "top" | "bottom" | "left" | "right" | "topRight" | "bottomRight";
}

const { position = "bottom" } = defineProps<DropDownLayoutProps>();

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
    class="absolute z-1 divide-gray-100 rounded-lg shadow-sm w-60 bg-gray-700 cursor-pointer"
    :class="positionClasses[position]"
    v-if="isVisible"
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
