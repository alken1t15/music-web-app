<script setup lang="ts">
import { computed } from "vue";
import ErrorMessage from "./ErrorMessage.vue";

interface BaseInput {
  type?: string;
  label?: string;
  placeholder?: string;
  modelValue?: string | number;
  onInput?: (event: Event) => void;
  error?: string;
  min?: string | number;
  max?: string | number;
  variant?: "default" | "form" | "search" | "modal";
}

defineOptions({ inheritAttrs: false });

const props = withDefaults(defineProps<BaseInput>(), {
  type: "text",
  label: "",
  placeholder: "",
  variant: "default",
  modelValue: "",
});

const inputClasses = computed(() => {
  const base =
    "w-full rounded-lg bg-(--dark-theme-secondary) focus:outline-none focus:ring-2 focus:ring-(--dark-theme-primary-opposite) transition duration-300 ease-in-out p-2";

  const variant = {
    form: "",
    search: "pl-10",
    modal: "bg-(--dark-theme-third)",
  };

  return [
    base,
    variant[props.variant],
    props.error ? "focus:ring-red-500" : "",
  ];
});

// const emit = defineEmits(["update:modelValue"]);
const emit = defineEmits<{
  (e: "update:modelValue", value: string): void;
  (e: "focus", event: FocusEvent): void;
}>();

const onChangeInputValue = (event: Event) => {
  const target = event.target;

  if (target instanceof HTMLInputElement) {
    emit("update:modelValue", target.value);
  }
};
</script>

<template>
  <div class="flex flex-col gap-1">
    <label v-if="label" class="text-left text-sm inline-block mb-1">{{
      label
    }}</label>
    <div class="relative">
      <div class="absolute left-3 top-1/2 -translate-y-1/2">
        <slot name="icon"></slot>
      </div>
      <input
        :type="type"
        :placeholder="placeholder"
        :value="modelValue"
        :class="inputClasses"
        @input="onChangeInputValue"
        :min="min"
        :max="max"
        v-bind="$attrs"
      />
    </div>
    <ErrorMessage v-if="props.error" :error="props.error" />
  </div>
</template>
