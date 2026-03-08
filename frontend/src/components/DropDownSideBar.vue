<script setup lang="ts">
import DropDownLayout from "../layouts/DropDownLayout.vue";
import { watch } from "vue";
import { useAuth } from "../composables/useAuth";
import { useUserStore } from "../stores/UserStore";
import { useRouter } from "vue-router";
import getIcon from "../utils/getIcon";
import DropDownItemLayout from "../layouts/DropDownItemLayout.vue";


const open = defineModel<boolean>("open");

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
  <DropDownLayout  :is-visible="open as boolean" position="top">
    <template #base>
      <DropDownItemLayout>
        <router-link
          :to="{
            name: 'user',
            params: {
              userId: userStore.currentUser?.id,
            },
          }"
          class="flex gap-2 w-full items-center"
          active-class="
                  dropDown-active-link"
        >
          <component class="w-4 h-4" :is="getIcon('user')"></component>
          Профиль</router-link
        >
      </DropDownItemLayout>
    </template>
    <template #bottom-content>
      <DropDownItemLayout @click="handleLogout">
        <component class="w-4 h-4" :is="getIcon('exit')"></component>
        <span>Выйти из аккаунта</span>
      </DropDownItemLayout>
    </template>
  </DropDownLayout>
</template>

<style></style>
