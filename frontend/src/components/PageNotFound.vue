<script setup>
import { useRouter } from "vue-router";
import ButtonBaseLayout from "./ButtonBase.vue";
import TitleBase from "./TitleBase.vue";

const router = useRouter();

const redirectToHome = () => {
  router.push({ path: "/" });
};
</script>
<template>
  <div class="flex justify-center items-center flex-col h-full gap-4">
    <img src="/logo-white.svg" alt="logo" class="w-24 h-24" />

    <TitleBase size="h2">Страница не найдена</TitleBase>
    <ButtonBaseLayout
      @click="redirectToHome"
      class="bg-(--dark-theme-color-fifth)"
      >Домашняя страница</ButtonBaseLayout
    >
  </div>
</template>
