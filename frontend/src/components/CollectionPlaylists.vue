<script setup lang="ts">
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";
import { RouterLink } from "vue-router";
import { useUserStore } from "../stores/UserStore";
import MediaCardList from "./MediaCardList.vue";
import MediaCardListSkeleton from "./MediaCardSkeleton.vue";
import { useLoading } from "../composables/useLoading";

const userStore = useUserStore();
const {isLoading} = useLoading();


</script>
<template>
  <div>
    <div class="flex justify-between mb-4 max-xs:flex-col">
      <TitleBaseLayout>Мои плейлисты</TitleBaseLayout>
      <RouterLink
        to="/collection/playlists"
        class="flex gap-2 items-center relative after:content-[''] after:absolute after:left-0 after:bottom-0 after:w-0 after:h-[2px] after:bg-white after:transtion-all after:duration-300 hover:after:w-full max-xs:mt-2 max-md:underline"
        >Показать все
      </RouterLink>
    </div>

   
    
    <MediaCardList
      v-if="userStore.currentUser && !isLoading"
      :items="userStore.currentUser.playlists"
      :limit="8"
      class="flex-1"
    />
  </div>
</template>
