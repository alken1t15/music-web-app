<script setup lang="ts">
import { Transition } from "vue";

interface DropDownLayoutProps {
  isVisible: boolean;
  size?: "sm" | "md";
  position: "top" | "bottom" | "left" | "right" | "topRight" | "bottomRight";
}

const props = withDefaults(defineProps<DropDownLayoutProps>(), {
  position: "bottom",
  isVisible: false,
  size: "md",
});

const positionClasses: Record<string, string> = {
  top: "bottom-full mb-2",
  bottom: "top-full mt-2",
  left: "right-full top-0 mr-2",
  right: "left-full top-0 ml-2",
  topRight: "bottom-full right-0 mb-2",
  bottomRight: "top-full right-0 mt-4",
};

const sizeMap = {
  sm: {
    width: "w-40 p-1 text-sm",
  },
  md: {
    width: "w-60 p-2 text-sm",
  },
  lg: {
    width: "w-80 p-3 text-base",
  },
};

defineOptions({
  inheritAttrs: false
})
</script>

<template>
  <Transition name="fade">
    <div
      id="dropdown"
      class="absolute z-1 rounded-lg bg-(--dark-theme-secondary) cursor-pointer min-w-0"
      :class="[sizeMap[props.size].width, positionClasses[position]]"
      v-if="isVisible"
      v-bind="$attrs"
    >
      <slot name="top-content"></slot>
      <ul class="flex flex-col min-w-0" aria-labelledby="dropdownDefaultButton">
        <slot name="base"></slot>
      </ul>
      <slot name="bottom-content"></slot>
    </div>
  </Transition>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
