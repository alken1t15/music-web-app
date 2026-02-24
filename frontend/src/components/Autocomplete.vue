<script setup lang="ts">
import { ref, computed, watch } from "vue";
import getIcon from "../utils/getIcon";
import ErrorMessage from "./ErrorMessage.vue";

interface Country {
  name: string;
}

interface Props {
  source: Country[];
  error?: string;
  modelValue: string;
  label?: string;
}

const props = withDefaults(defineProps<Props>(), {
  source: () => [],
});

const emit = defineEmits<{
  (e: "update:modelValue", value: string): void;
}>();

const search = ref("");
const isOpen = ref(false);

const toggleSelect = () => {
  isOpen.value = !isOpen.value;
};

const handleInput = (event: Event) => {
  const target = event.target;

  if (target instanceof HTMLInputElement) {
    isOpen.value = true;
    search.value = target.value;
    emit("update:modelValue", target.value);
  }
};

const searchResult = computed(() => {
  if (search.value === "" && isOpen.value) {
    return props.source;
  }

  if (search.value === "") {
    return [];
  }

  return props.source.filter((item) => {
    return item.name.toLowerCase().includes(search.value.toLowerCase());
  });
});

const setSelected = (item: string) => {
  isOpen.value = false;
  search.value = item;
  emit("update:modelValue", item);
};

const clearSearch = () => {
  isOpen.value = false;
  search.value = "";
  emit("update:modelValue", "");
};
</script>

<template>
  <div class="w-full relative z-3">
    <p class="text-sm mb-2">{{ props.label }}</p>
    <input
      type="text"
      class="w-full bg-(--dark-theme-secondary) rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-(--dark-theme-primary-opposite) transition duration-300 ease-in-out"
      placeholder="Выберите страну"
      :value="modelValue"
      @input="handleInput"
      @click="toggleSelect"
    />

    <component
      :is="getIcon('cross')"
      class="w-4 h-4 text-(--dark-theme-fifth) absolute right-4  bottom-1 -translate-y-1/2 cursor-pointer "
      @click="clearSearch"
      v-if="search"
    ></component>

    <transition name="fade">
      <ul
        class="max-h-30 overflow-y-auto absolute w-full bg-(--dark-theme-secondary) mt-2 scrollbar-custom"
        v-show="searchResult.length && isOpen"
      >
        <li
          class="p-2 hover:bg-(--dark-theme-third) cursor-pointer transtion-colors duration-600 ease-in-out"
          v-for="result in searchResult"
          :key="result.name"
          @click="setSelected(result.name)"
        >
          {{ result.name }}
        </li>
      </ul>
    </transition>
  </div>
  <error-message v-if="props.error" :error="props.error" />
</template>
