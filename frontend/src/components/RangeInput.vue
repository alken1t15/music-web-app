<script setup lang="ts">
import type { RangeInputProps } from "../types/types";
const props = defineProps<RangeInputProps>();

const emit = defineEmits<{
  (e: "update:modelValue", value: number): void;
}>();

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement;

  emit("update:modelValue", Number(target.value));

  props.onInput?.(event); // вызов функции из пропса, если есть
};
</script>

<template>
  <label for="" class="slider">
    <input
      type="range"
      class="level"
      min="0"
      :step="props.step"
      :max="props.max"
      :value="props.modelValue"
      @input="handleInput"
      
    />
  </label>
</template>

<style lang="scss">
label {
  width: 100%;
}

.slider {
  /* slider */
  --slider-width: 100%;
  --slider-height: 6px;
  --slider-bg: rgb(82, 82, 82);
  --slider-border-radius: 999px;
  /* level */
  --level-color: #fff;
  --level-transition-duration: 0.1s;

  cursor: pointer;
  display: flex;
  align-items: center;
}

.slider .level {
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  width: var(--slider-width);
  height: var(--slider-height);
  background: var(--slider-bg);
  overflow: hidden;
  border-radius: var(--slider-border-radius);

  cursor: inherit;

  transition: height 250ms ease-out;
}

.slider .level::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 0;
  height: 0;
  -webkit-box-shadow: -200px 0 0 200px var(--level-color);
  box-shadow: -200px 0 0 200px var(--level-color);
}

.slider:hover .level {
  height: calc(var(--slider-height) * 2);
  transition: all 0.3 ease;
}
</style>
