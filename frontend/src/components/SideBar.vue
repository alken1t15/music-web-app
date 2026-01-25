<script setup lang="ts">
import { RouterLink } from "vue-router";
import DropDownLayout from "../layouts/DropDownLayout.vue";
import MobileUserMenu from "./MobileUserMenu.vue";
import { ref } from "vue";
import { useUserStore } from "../stores/UserStore";

const isOpenDropDown = ref(false);

const userStore = useUserStore();

const istoggleDropDown = () => {
  isOpenDropDown.value = !isOpenDropDown.value;
}
const openFullUserMenu = () => {
  userStore.toggleUserFullMenu();
}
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
          class="rounded-full w-8 h-8 transition-transform duration-500 ease-in-out flex justify-center items-center hover:scale-110"
          @click="
          istoggleDropDown();
          openFullUserMenu()"
        >
          <i class="fa-solid fa-user"></i>
        </div>

        <div @mouseleave="isOpenDropDown = false"
        class="max-md:hidden">
          <DropDownLayout :is-visible="isOpenDropDown" position="top">
            <template #top-content>
              <div class="text-right px-4 py-2">
                <i
                  class="fa-solid fa-xmark text-xl text-white"
                  @click.stop="isOpenDropDown = false"
                ></i>
              </div>
            </template>
            <template #base>
              <li>
                <router-link
                  :to="{
                    name: 'user',
                    params: {
                      userId: userStore.currentUser?.id,
                    },
                  }"
                  class="block px-4 py-2 duration-600 ease-in-out hover:bg-gray-600 hover:text-white"
                  active-class="
                  dropDown-active-link"
                  >Profile</router-link
                >
              </li>
            </template>
            <template #bottom-content>
              <button
                type="button"
                class="block px-4 py-2 text-sm duration-600 ease-in-out hover:bg-red-800 text-white rounded-lg rounded-t-none w-full text-left cursor-pointer"
                @click="userStore.logOut()"
              >
                Выйти из аккаунта
              </button>
            </template>
          </DropDownLayout>
        </div>

        <MobileUserMenu class="md:hidden"/>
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
</style>
