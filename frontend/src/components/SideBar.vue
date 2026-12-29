<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import { DEFAULT_AVATAR } from "../constants/mediaImages";
import { useGetCoverImage } from "../composables/usegetImageCover";
import { onUnmounted, watch } from "vue";
import { RouterLink } from "vue-router";
import MobileUserMenu from "./MobileUserMenu.vue";
import DropDownSideBar from "./DropDownSideBar.vue";
import { usePlayerStore } from "../stores/PlayerStore";
import { useUserStore } from "../stores/UserStore";
import { ref } from "vue";
import getIcon from "../utils/getIcon";
import { useDropDown } from "../composables/useDropDown";
import { useClickOutside } from "../composables/useClickOutside";

const playerStore = usePlayerStore();
const userStore = useUserStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
watch(() => userStore.currentUser?.img, (filename) => {
  if (filename) void getCoverImage(filename);
  else cleanUp();
}, { immediate: true });
onUnmounted(cleanUp);
const { isDropDownOpen, toggleDropDown } = useDropDown();

const navItems = [
  {
    name: "Главная",
    to: "/",
    icon: "home",
  },
  {
    name: "Коллекция",
    to: "/collection",
    icon: "collection",
  },
  { name: "Поиск", to: "/search", icon: "search" },
  { name: "Мои загрузки", to: "/collection/uploads", icon: "upload" },
  { name: "История", to: "/history", icon: "about" },
];

const sidebarDropDownRef = ref<HTMLElement | null>(null);

useClickOutside(sidebarDropDownRef, () => {
  isDropDownOpen.value = false;
});
</script>

<template>
  <aside class="sidebar h-full flex flex-col max-md:w-full max-md:flex-row max-md:items-center max-md:gap-2 max-md:p-2">
    <RouterLink to="/">
      <div class="mt-7.5 flex justify-center items-center max-md:mt-0">
        <svg
          width="48px"
          height="48px"
          viewBox="0 0 1024 1024"
          class="icon max-md:size-8"
          version="1.1"
          xmlns="http://www.w3.org/2000/svg"
        >
          <path
            d="M512 524.8m-396.8 0a396.8 396.8 0 1 0 793.6 0 396.8 396.8 0 1 0-793.6 0Z"
            fill="#f3f3f3"
          />
          <path
            d="M512 934.4C286.72 934.4 102.4 750.08 102.4 524.8S286.72 115.2 512 115.2s409.6 184.32 409.6 409.6-184.32 409.6-409.6 409.6z m0-793.6c-211.2 0-384 172.8-384 384s172.8 384 384 384 384-172.8 384-384-172.8-384-384-384z"
            fill="#231C1C"
          />
          <path
            d="M512 524.8m-142.08 0a142.08 142.08 0 1 0 284.16 0 142.08 142.08 0 1 0-284.16 0Z"
            fill="#221711"
          />
          <path
            d="M512 679.68c-85.76 0-154.88-69.12-154.88-154.88S426.24 369.92 512 369.92 666.88 439.04 666.88 524.8 597.76 679.68 512 679.68z m0-284.16c-71.68 0-129.28 57.6-129.28 129.28S440.32 654.08 512 654.08 641.28 596.48 641.28 524.8 583.68 395.52 512 395.52z"
            fill="#231C1C"
          />
          <path
            d="M512 524.8m-64 0a64 64 0 1 0 128 0 64 64 0 1 0-128 0Z"
            fill="#231C1C"
          />
          <path
            d="M512 601.6c-42.24 0-76.8-34.56-76.8-76.8s34.56-76.8 76.8-76.8 76.8 34.56 76.8 76.8-34.56 76.8-76.8 76.8z m0-128c-28.16 0-51.2 23.04-51.2 51.2s23.04 51.2 51.2 51.2 51.2-23.04 51.2-51.2-23.04-51.2-51.2-51.2zM512 764.16c-7.68 0-12.8-5.12-12.8-12.8s5.12-12.8 12.8-12.8c117.76 0 213.76-96 213.76-213.76 0-7.68 5.12-12.8 12.8-12.8s12.8 5.12 12.8 12.8c0 131.84-107.52 239.36-239.36 239.36z"
            fill="#231C1C"
          />
          <path
            d="M285.44 537.6c-7.68 0-12.8-5.12-12.8-12.8 0-131.84 107.52-239.36 239.36-239.36 7.68 0 12.8 5.12 12.8 12.8s-5.12 12.8-12.8 12.8c-117.76 0-213.76 96-213.76 213.76 0 7.68-5.12 12.8-12.8 12.8z"
            fill="#231C1C"
          />
          <path
            d="M217.6 537.6c-7.68 0-12.8-5.12-12.8-12.8 0-168.96 138.24-307.2 307.2-307.2 7.68 0 12.8 5.12 12.8 12.8s-5.12 12.8-12.8 12.8c-154.88 0-281.6 126.72-281.6 281.6 0 7.68-5.12 12.8-12.8 12.8z"
            fill="#231C1C"
          />
          <path
            d="M512 832c-7.68 0-12.8-5.12-12.8-12.8s5.12-12.8 12.8-12.8c154.88 0 281.6-126.72 281.6-281.6 0-7.68 5.12-12.8 12.8-12.8s12.8 5.12 12.8 12.8c0 168.96-138.24 307.2-307.2 307.2z"
            fill="#231C1C"
          />
        </svg>
      </div>
    </RouterLink>

    <div class="flex min-w-0 flex-1 flex-col max-md:flex-row max-md:items-center">
      <nav class="mt-4 min-w-0 flex-1 max-md:mt-0 max-md:overflow-x-auto">
        <ul class="flex flex-col gap-y-3 max-md:w-max max-md:flex-row max-md:gap-1">
          <li class="px-5 py-1 max-md:px-2" v-for="item in navItems">
            <RouterLink
              :to="item.to"
              class="flex gap-2 items-center text-[var(--dark-theme-third)] hover:text-white transition-colors duration-300"
              exact-active-class="text-white"
            >
              <component :is="getIcon(item.icon)" class="w-6 h-6"></component>
              <span>{{ item.name }}</span>
            </RouterLink>
          </li>
        </ul>
      </nav>

      <div class="relative" ref="sidebarDropDownRef">
        <div
          class="inline-flex gap-2 cursor-pointer items-center"
          @click="toggleDropDown"
        >
          <div>
            <MediaImage
              class="w-10 h-10 rounded-full bg-gray-300 object-cover"
              :src="coverImage" :fallback="DEFAULT_AVATAR"
            />
          </div>

          <p class="max-md:hidden">{{ userStore.currentUser?.name }}</p>
        </div>

        <div class="max-md:hidden">
          <DropDownSideBar v-model:open="isDropDownOpen" />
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

// .icon{
//   color: #646464;
// }

// .icon:hover{
//   color: #f3f3f3;
// }
</style>
