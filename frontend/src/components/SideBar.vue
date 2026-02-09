<script setup lang="ts">
import { RouterLink } from "vue-router";
import MobileUserMenu from "./MobileUserMenu.vue";
import DropDownSideBar from "./DropDownSideBar.vue";
import { usePlayerStore } from "../stores/PlayerStore";
import { ref } from "vue";

const playerStore = usePlayerStore();
const isOpenDropDown = ref(false);

const toggleDropDown = () => {
  isOpenDropDown.value = !isOpenDropDown.value;
};
</script>

<template>
  <aside
    class="w-24 py-4 bg-(--dark-theme-color-third) text-(--dark-theme-color-gray) sidebar max-md:w-full max-md:p-2"
  >
    <div
      class="flex flex-col items-center justify-center h-full max-md:flex-row max-md:gap-6"
    >
      <!-- Лого и верхние ссылки -->
      <div class="flex flex-col flex-1 gap-6 max-md:flex-0 max-md:flex-row">
        <RouterLink
          to="/"
          class="cursor-pointer transition-colors duration-300 ease-in text-gray-400 self-center flex justify-center items-center sm:w-10 sm:h-10 md:w-8 md:h-8"
          exact-active-class="text-white"
          title="Домашняя страница"
        >
          <i class="fa-solid fa-house-chimney-window fa-lg"></i>
        </RouterLink>

        <RouterLink
          to="/collection"
          class="cursor-pointer transition-colors duration-300 ease-in text-gray-400 self-center w-8 h-8 flex justify-center items-center sm:w-10 sm:h-10"
          exact-active-class="text-white"
          title="Коллекция треков"
        >
          <i class="fa-solid fa-music fa-lg"></i>
        </RouterLink>
      </div>

      <div class="relative">
        <div
          class="rounded-full w-8 h-8 transition-transform duration-500 ease-in-out flex justify-center items-center hover:scale-120 hover:text-white"
          :class="[
            isOpenDropDown ? ' text-white' : ''
          ]"
          @click="toggleDropDown"
        >
          <i class="fa-solid fa-user fa-lg"></i>
        </div>

        <div class="max-md:hidden">
          <DropDownSideBar v-model:open="isOpenDropDown" />
        </div>

        <MobileUserMenu class="md:hidden" />
      </div>
    </div>
  </aside>
</template>

<style scoped lang="scss">
.dropDown-active-link {
  background: #fff;
  color: #111;
  &:hover {
    background: #fff;
    color: #111;
  }
}

.fade-up-enter-active,
.fade-up-leave-active {
  transition: all 2s ease;
}
.fade-up-enter-from {
  opacity: 0;
  transform: translateY(100%);
}
.fade-up-enter-to {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-from {
  opacity: 1;
  transform: translateY(0);
}
.fade-up-leave-to {
  opacity: 0;
  transform: translateY(100%);
}
</style>
