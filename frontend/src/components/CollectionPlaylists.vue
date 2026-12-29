<script setup lang="ts">
import { onMounted } from "vue";
import { useUserStore } from "../stores/UserStore";
import MediaCardList from "./MediaCardList.vue";
import CollectionSkeleton from "./CollectionSkeleton.vue";
import { useLoadingStore } from "../stores/LoadingStore";
import SectionMediaCardList from "./SectionMediaCardList.vue";

const userStore = useUserStore();
const loadingStore = useLoadingStore();

onMounted(() => { void userStore.fetchCurrentUser(); });
</script>
<template>
  <div>
    <CollectionSkeleton v-if="loadingStore.isLoading" />

    <div class="flex flex-col gap-y-10">
      <div>
        <SectionMediaCardList
          v-if="!loadingStore.isLoading"
          title="Плейлисты"
          to="/collection/playlists"
        />
        <MediaCardList
          v-if="userStore.currentUser?.playlists?.length"
          :items="userStore.currentUser.playlists"
          :limit="8"
          class="flex-1"
        />
      </div>
    </div>
  </div>
</template>
