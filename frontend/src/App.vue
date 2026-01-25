<script setup lang="ts">
import { RouterView } from "vue-router";
import { useUserStore } from "./stores/UserStore";
import { onMounted } from "vue";
import { useLoading } from "./composables/useLoading";

const userStore = useUserStore();

const { isLoading } = useLoading();

const handleFetchCurrentUser = async () => {
  await userStore.fetchCurrentUser();
};

onMounted(handleFetchCurrentUser);
</script>

<template>
  <div v-if="isLoading">Загрузка данных пользователя ...</div>
  <router-view v-else></router-view>
</template>
