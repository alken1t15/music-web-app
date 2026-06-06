<script setup lang="ts">
import { useUserStore } from "../stores/UserStore";
import { useAuth } from "../composables/useAuth";
import { watch, onUnmounted, ref } from "vue";
import { useRouter } from "vue-router";

const isMobileSideBarUserMenu = ref(false);

const { clearToken, isAuthenticated } = useAuth();
const router = useRouter();

watch(isAuthenticated, (newValuue) => {
  if (!newValuue) {
    router.push("/auth/login");
  }
});

onUnmounted(() => {
  isMobileSideBarUserMenu.value = false;
});

const handleLogout = () => {
  clearToken();
};
</script>
<template>
  <transition name="slide-up">
    <div
      v-if="isMobileSideBarUserMenu"
      class="fixed inset-0 bg-(--dark-theme-color-secondary) text-white p-4 z-999"
    >
      <div class="flex justify-end">
        <i class="fa-solid fa-xmark fa-3x cursor-pointer"></i>
      </div>

      <nav class="cursor-pointer">
        <ul class="text-xl flex flex-col gap-2">
          <li @click="handleLogout">Выйти из аккаунта</li>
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
