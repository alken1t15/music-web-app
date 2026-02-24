<script setup lang="ts">
import { VueDatePicker } from "@vuepic/vue-datepicker";
import { computed } from "vue";
import { formatDate } from "../utils/formatDate";
import getIcon from "../utils/getIcon";

interface DatePickerProps {
  birthdate: string;
}

const props = withDefaults(defineProps<DatePickerProps>(), {
  birthdate: "",
});

const emit = defineEmits<{
  "update:birthdate": [value: string];
}>();

const localBirthdate = computed({
  get: () => (props.birthdate ? new Date(props.birthdate) : null),
  set: (value) => emit("update:birthdate", formatDate(value)),
});

const currentDate = new Date().toISOString().split("T")[0];
</script>

<template>
  <div class="relative">
    <p class="text-sm mb-2">Дата рождения</p>
    <VueDatePicker
      dark
      v-model="localBirthdate"
      placeholder="Месяц/День/Год"
      :text-input="{ maskFormat: 'MM/DD/YYYY' }"
      :max-date="currentDate"
      auto-apply
      :time-config="{
        enableTimePicker: false,
      }"
    >
      <template #clear-icon>
        <component
          :is="getIcon('cross')"
          class="w-4 h-4 text-(--dark-theme-fifth) absolute right-4 top-0 -translate-y-1/2 cursor-pointer"
        ></component>
      </template>
    </VueDatePicker>
  </div>
</template>

<style scoped>
:deep(.dp__input_wrap) {
  border-radius: 8px;
  transition: all 0.3s ease-in-out;
}

:deep(.dp__input_wrap.dp__input_focus) {
  box-shadow: 0 0 0 2px var(--dark-theme-primary-opposite);
}

:deep(.dp__input_wrap),
:deep(.dp__input_wrap:hover) {
  border: none;
}

:deep(.dp__input) {
  width: 100%;

  color: white;
  background-color: #3c3c3c;
  padding: 8px 30px 8px 50px;
  border-radius: 8px;
}

:deep(.dp__input:hover:not(.dp__input_focus)) {
  border-color: transparent;
}

:deep(.dp__input::placeholder) {
  color: #b5b5b5;
}

/* popup*/
:deep(.dp__theme_dark) {
  --dp-primary-color: #1db954;
  --dp-background-color: #323232;
  --dp-text-color: white;
  /* --dp-border-radius: 8px; */
}

:deep(.dp__input:focus) {
  outline: none;
  border-color: var(--dark-theme-primary-opposite);
  border-width: 2px;
}

:deep(.dp__icon) {
  color: #b5b5b5; /* цвет иконки */
  width: 1.5rem;
  height: 1.5rem;
}
</style>
