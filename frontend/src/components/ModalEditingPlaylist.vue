<script setup lang="ts">
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useRoute } from "vue-router";

import ModalLayout from "../layouts/ModalLayout.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import Toggle from "./Toggle.vue";
import { ref, onMounted, computed, onUnmounted } from "vue";
import { useFileImage } from "../composables/useFIleImage";
import UploadImage from "./UploadImage.vue";
import { useGetCoverImage } from "../composables/usegetImageCover";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();

const route = useRoute();

const {
  previewImage,
  file: fileImage,
  OnFileImageChange,
  resetOnFileImageChange,
} = useFileImage();

const {coverImage, getCoverImage, cleanUp} = useGetCoverImage();

const playlistId = Number(route.params.playlistId);

const handlegetCoverImage = () => {
  if(playlistStore.playlist){
    getCoverImage(playlistStore.playlist?.coverUrl)
  }
}

const isPublicPlaylist = ref(false);
const titlePlaylist = ref(playlistStore.playlist?.title);


const handleRemovePlaylist = () => {
  playlistStore.deletePlaylist(playlistId);
};

const editedTitle = computed(() => {
  return titlePlaylist.value !== playlistStore.playlist?.title;
});

const handleEditingPlaylist = () => {
  const formData = new FormData();

  if (formData) {
    formData.append("id", String(playlistId));
    formData.append("title", String(titlePlaylist.value));
    formData.append("isPublic", String(isPublicPlaylist.value));
    if (fileImage.value) {
      formData.append("image", fileImage.value);
    }

    playlistStore.editingPlaylist(formData);
  }
};

onMounted(
  handlegetCoverImage
);

onUnmounted(() => {
  cleanUp();
})

</script>

<template>
  <ModalLayout>
    <template #header>
      <h3 class="text-xl font-semibold text-gray-900">
        Редактирование плейлиста
      </h3>

      <button
        type="button"
        @click="modalStore.closeModal()"
        class="cursor-pointer"
        aria-label="Закрыть окно"
      >
        <i class="fa-solid fa-xmark fa-lg"></i>
      </button>
    </template>

    <template #body>
      <div class="flex gap-4 items-start">
        <UploadImage
          :is-editing="true"
          :cover-track="coverImage!"
          :preview-image="previewImage"
          @reset-preview="resetOnFileImageChange"
          @upload="OnFileImageChange"
        />

        <div class="flex-1 flex flex-col gap-2">
          <BaseInputLayout>
            <template #label>
              <label> Название плейлиста </label>
            </template>
            <template #input>
              <input
                v-model="titlePlaylist"
                type="text"
                class="rounded w-full block py-1.5 px-2 ring-1 ring-inset ring-gray-400 focus:text-gray-800"
                placeholder="Название плейлиста"
                maxlength="20"
              />
            </template>
          </BaseInputLayout>

          <Toggle
            title-toggle="Публичный плейлист"
            v-model="isPublicPlaylist"
          />
        </div>
      </div>
    </template>

    <template #footer>
      <div class="flex justify-between">
        <ButtonBaseLayout
          class="w-[150px] bg-red-900 hover:bg-red-800"
          type="button"
          aria-label="Удалить плейлист"
          @click="handleRemovePlaylist"
        >
          Удалить плейлист
        </ButtonBaseLayout>

        <ButtonBaseLayout
          :disabled="!editedTitle"
          class="w-[150px]  disabled:opacity-70"
          type="button"
          aria-label="Редактировать плейлист"
          @click="handleEditingPlaylist"
        >
          Редактировать
        </ButtonBaseLayout>

      </div>
    </template>
  </ModalLayout>
</template>
