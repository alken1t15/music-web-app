<script setup lang="ts">
import { RouterLink } from "vue-router";
import DropDownLayout from "../layouts/DropDownLayout.vue";
import { ref } from "vue";
import { useUserStore } from "../stores/UserStore";

const isOpenDropDown = ref(false);

const userStore = useUserStore();
</script>

<template>
  <aside
    class="w-24 py-4 bg-(--dark-theme-color-third) text-(--dark-theme-color-gray) sidebar"
  >
    <div class="flex flex-col items-center justify-center h-full">
      <!-- Лого и верхние ссылки -->
      <div class="flex flex-col flex-1 gap-6">
        <router-link to="/" class="cursor-pointer" title="Домашняя страница">
          <img src="/logo-white.svg" alt="logo" class="w-8 h-8" />
        </router-link>

        <router-link
          to="/collection"
          class="cursor-pointer transition-colors duration-300 ease-in hover:text-(--bg-light-theme) self-center w-8 h-8 flex justify-center items-center"
          active-class="text-(--bg-light-theme)"
          title="Коллекция треков"
        >
          <i class="fa-solid fa-music fa-lg"></i>
        </router-link>

        <router-link
          to="/upload-track"
          class="cursor-pointer transition-colors duration-300 ease-in hover:text-(--bg-light-theme) self-center w-8 h-8 flex justify-center items-center"
          active-class="text-(--bg-light-theme)"
          title="Загрузка треков"
        >
          <i class="fa-solid fa-arrow-up-from-bracket fa-lg"></i>
        </router-link>
      </div>

      <div class="relative">
        <img
          width="40px"
          height="40px"
          class="rounded-full transition-transform duration-500 ease-in-out hover:scale-110 cursor-pointer"
          src="https://i.pinimg.com/736x/65/de/18/65de18452fed859f7c271a6b8c6ea454.jpg"
          @click.stop="isOpenDropDown = !isOpenDropDown"
        />

        <div @mouseleave="isOpenDropDown = false">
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
      </div>
    </div>
  </aside>
</template>
