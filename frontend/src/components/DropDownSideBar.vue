<script setup lang="ts">
import DropDownLayout from "../layouts/DropDownLayout.vue";
import { ref, watch } from "vue";
import { useAuth } from "../composables/useAuth";
import { useUserStore } from "../stores/UserStore";
import { useRouter } from "vue-router";

const open = defineModel<boolean>("open");

const closeDropDown = () => {
  open.value = false;
};
const router = useRouter();

const { clearToken, isAuthenticated } = useAuth();
const userStore = useUserStore();

watch(isAuthenticated, (newValuue) => {
  if (!newValuue) {
    router.push("/auth/login");
  }
});

const handleLogout = () => {
  clearToken();
};
</script>

<template>
  <Transition name="fade">
    <DropDownLayout v-if="open" :is-visible="true" position="top">
      <template #top-content>
        <div class="p-2 flex justify-end">
          <div
            class="hover:text-red-600 hover:bg-gray-900 rounded-full w-8 h-8 p-1 flex justify-center items-center trasnition-colors duration-900 ease-in-out hover:rotate-180"
          >
            <i
              class="fa-solid fa-xmark text-xl text-white"
              @click.stop="closeDropDown"
            ></i>
          </div>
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
            class="block px-4 py-2 transition-colors duration-600 ease-in-out hover:bg-gray-600 hover:text-white"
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
          @click="handleLogout"
        >
          Выйти из аккаунта
        </button>
      </template>
    </DropDownLayout>
  </Transition>
</template>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
