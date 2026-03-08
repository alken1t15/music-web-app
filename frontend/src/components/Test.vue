<script setup>
import DropDownLayout from "../layouts/DropDownLayout.vue";
import TitleBase from "./TitleBase.vue";
import getIcon from "../utils/getIcon";
import { useDropDown } from "../composables/useDropDown";
import { useClickOutside } from "../composables/useClickOutside";
import { ref } from "vue";

const {isDropDownOpen, toggleDropDown} = useDropDown();
const testRef = ref<HTMLElement | null>(null);

useClickOutside(testRef, () => {
  isDropDownOpen.value = false;
});
</script>

<template>
  <div
    class="group relative p-2 hover:bg-(--dark-theme-secondary) flex items-center justify-between rounded-lg cursor-pointer transition-colors duration-300"
  >
    <!-- ЛЕВАЯ ЧАСТЬ -->
    <div class="flex gap-3 items-center">
      <img
        class="w-10 h-10 rounded object-cover"
        src="https://ir.ozone.ru/s3/multimedia-b/6891568931.jpg"
      />

      <div>
        <TitleBase size="h4">Blank Space</TitleBase>
        <p class="text-sm text-(--dark-theme-forth)">Taylor Swift</p>
      </div>
    </div>

    <!-- ПРАВАЯ ЧАСТЬ -->
    <div class="flex justify-between items-center gap-4">
      <!-- ВРЕМЯ -->
      <p
        class="text-(--dark-theme-forth) text-sm transition-opacity duration-200 group-hover:opacity-0"
      >
        03:14
      </p>

      <!-- DOTS -->
      <div class="relative" ref="testRef">
        <button @click.stop="toggleDropDown" class="">
          <component
            :is="getIcon('dots')"
            class="w-4 h-4 opacity-0 transition-opacity duration-900 ease-in-out group-hover:opacity-100"
          ></component>
        </button>

        <DropDownLayout :is-visible="isDropDownOpen" position="bottomRight">
          <template #base>
            <DropDownItemLayout>1</DropDownItemLayout>
            <DropDownItemLayout>2</DropDownItemLayout>
          </template>
        </DropDownLayout>
      </div>
    </div>
  </div>
</template>
