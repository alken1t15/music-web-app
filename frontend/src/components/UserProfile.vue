<script setup lang="ts">
import { onMounted } from "vue";
import { useRoute } from "vue-router";
import { useUserStore } from "../stores/UserStore";
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";

const route = useRoute();
const userStore = useUserStore();
const userId = route.params.userId;

const handleFetchUser = async () => {
  await userStore.fetchUser(userId);
};

onMounted(handleFetchUser);
</script>

<template>
  <TitleBaseLayout class="text-2xl mb-4">User info:</TitleBaseLayout>
  <div class="text-white flex gap-6" v-if="userStore.currentUser">
    <img
      class="w-48 h-48 rounded-full"
      src="https://i.pinimg.com/736x/65/de/18/65de18452fed859f7c271a6b8c6ea454.jpg"
      alt="user avatar"
    />
    <div class="text-xl">
      <p class="font-medium">{{ userStore.currentUser.name }}</p>
    </div>
  </div>
  <p v-else>
    На данный момент отсутствуют данные пользователя c id :
    {{ userId }}
  </p>
  <button
    @click="userStore.logOut()"
    class="bg-red-900 rounded-sm p-2 mt-4 text-white cursor-pointer"
    type="button"
  >
    Выйти из аккаунта
  </button>
</template>
