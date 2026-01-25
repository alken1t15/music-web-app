<script setup lang="ts">
import { useRoute } from "vue-router";
import { useUserStore } from "../stores/UserStore";
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";


const route = useRoute();
const userStore = useUserStore();




const userId = Number(route.params.userId);




console.log(userStore.currentUser);
</script>

<template>
  <TitleBaseLayout class="text-2xl mb-4">User info:</TitleBaseLayout>
  <div class="text-white flex gap-6" v-if="userStore.currentUser">
    <div class="text-xl">
      <p class="">Имя пользователя: <b>{{ userStore.currentUser.name }}</b></p>
    </div>
  </div>
  <p v-else>
    На данный момент отсутствуют данные пользователя c id :
    {{ userId }}
  </p>
</template>
