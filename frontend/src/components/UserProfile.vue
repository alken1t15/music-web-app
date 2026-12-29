<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import { DEFAULT_AVATAR } from "../constants/mediaImages";
import { useGetCoverImage } from "../composables/usegetImageCover";
import { onUnmounted, watch } from "vue";
import { useRoute } from "vue-router";
import { useUserStore } from "../stores/UserStore";
import { useLoadingStore } from "../stores/LoadingStore";

import TitleBase from "./TitleBase.vue";
import getIcon from "../utils/getIcon";
import DropDownUserProfile from "./DropDownUserProfile.vue";
import { useClickOutside } from "../composables/useClickOutside";
import { ref } from "vue";
import { useDropDown } from "../composables/useDropDown";
import MediaCardList from "./MediaCardList.vue";
import SectionMediaCardList from "./SectionMediaCardList.vue";

const userStore = useUserStore();
const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();
watch(() => userStore.currentUser?.img, (filename) => {
  if (filename) void getCoverImage(filename);
  else cleanUp();
}, { immediate: true });
onUnmounted(cleanUp);
const loadingStore = useLoadingStore();
const { isDropDownOpen, toggleDropDown, closeDropDown } = useDropDown();

const userDropdownRef = ref<HTMLElement | null>(null);

useClickOutside(userDropdownRef, closeDropDown);
</script>

<template>
  <div
    class="bg-(--dark-theme-sixth) mx-[-1em] mt-[-1em] flex items-center gap-x-3 px-4 py-8 rounded-t-2xl mb-10"
  >
    <div>
      <MediaImage
        class="rounded-full bg-gray-300 w-50 h-50 aspect-square object-cover"
              :src="coverImage" :fallback="DEFAULT_AVATAR"
        alt="Аватар профиля"
      />
    </div>
    <div class="flex flex-col gap-y-4">
      <div>
        <p class="text-(--dark-theme-forth) text-sm mb-1">Профиль</p>

        <TitleBase size="h2">{{ userStore.currentUser?.name }}</TitleBase>
      </div>

      <div class="relative" ref="userDropdownRef">
        <button
          @click="toggleDropDown"
          class="bg-(--dark-theme-primary-bg) p-2 rounded-full cursor-pointer"
        >
          <component class="w-4 h-4" :is="getIcon('dots')"></component>
        </button>

        <DropDownUserProfile v-model:open="isDropDownOpen" />
      </div>
    </div>
  </div>

  <div class="flex flex-col gap-y-10">
    <div>
      <SectionMediaCardList
        v-if="!loadingStore.isLoading"
        title="Плейлисты"
        to="/collection/playlists"
      />
      <MediaCardList
        v-if="userStore.currentUser?.playlists.length"
        :items="userStore.currentUser?.playlists"
        is-showing
      />
    </div>
  </div>
</template>
