<script setup lang="ts">
import { useUserStore } from "../stores/UserStore";

const userStore = useUserStore();

const logOutUser = () => {
  userStore.logOut();
  userStore.toggleUserFullMenu();
};

</script>
<template>
  <transition name="slide-up">
    <div
      v-if="userStore.isUserFullMenu"
      class="fixed inset-0 bg-(--dark-theme-color-secondary) text-white p-4 z-999"
    >
      <div class="flex justify-end">
        <i
          @click="userStore.toggleUserFullMenu"
          class="fa-solid fa-xmark fa-3x cursor-pointer"
        ></i>
      </div>

      <nav class="cursor-pointer">
        <ul class="text-xl flex flex-col gap-2">
          <li @click="logOutUser">Выйти из аккаунта</li>
        </ul>
      </nav>
    </div>
  </transition>
</template>

<style scoped>
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(100%);
}
</style>
