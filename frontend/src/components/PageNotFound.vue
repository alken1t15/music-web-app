<script setup>
import { useRouter } from "vue-router";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";

const router = useRouter();

const redirectToHome = () => {
  router.push({ path: "/" });
};

</script>
<template>
  <div class="flex justify-center items-center flex-col h-full gap-4">
    <img src="/logo-white.svg" alt="logo" class="w-24 h-24" />
    <TitleBaseLayout class="text-4xl font-medium">Страница не найдена</TitleBaseLayout>
    <ButtonBaseLayout @click="redirectToHome" class="bg-(--dark-theme-color-fifth) min-w-sm">Домашняя страница</ButtonBaseLayout>
  </div>
</template>
