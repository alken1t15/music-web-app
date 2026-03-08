<script setup lang="ts">
import TitleBase from "./TitleBase.vue";
import { useModalStore } from "../stores/ModalStore";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useRoute } from "vue-router";

import ModalLayout from "../layouts/ModalLayout.vue";
import ButtonBaseLayout from "./ButtonBase.vue";
// import Toggle from "./Toggle.vue";
import { ref, onMounted, computed, onUnmounted } from "vue";
import { useFileImage } from "../composables/useFIleImage";
import UploadImage from "./UploadImage.vue";
import { useGetCoverImage } from "../composables/usegetImageCover";
import BaseInput from "./BaseInput.vue";

import BaseBtnCross from "./BaseBtnCross.vue";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();

const route = useRoute();

const {
  previewImage,
  file: fileImage,
  OnFileImageChange,
  resetOnFileImageChange,
} = useFileImage();

const { coverImage, getCoverImage, cleanUp } = useGetCoverImage();

const playlistId = Number(route.params.playlistId);

const handlegetCoverImage = () => {
  if (playlistStore.playlist) {
    getCoverImage(playlistStore.playlist?.coverUrl);
  }
};

const isPublicPlaylist = ref(false);
const titlePlaylist = ref(playlistStore.playlist?.title);

const editedTitle = computed(() => {
  return titlePlaylist.value !== playlistStore.playlist?.title; // false так как значение не изменилось
});

console.log("editedTitle.value: ", editedTitle.value);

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

onMounted(handlegetCoverImage);

onUnmounted(() => {
  cleanUp();
});
</script>

<template>
  <ModalLayout>
    <template #header>
      <TitleBase size="h5">Редактирование плейлиста</TitleBase>

      <BaseBtnCross
        @click="modalStore.closeModal()"
        size="md"
        aria-label="Закрыть модальное окно"
      />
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
          <BaseInput
            variant="modal"
            label="Название плейлиста"
            type="text"
            placeholder="Название плейлиста"
            v-model="titlePlaylist"
          />
        </div>
      </div>
    </template>

    <template #footer>
      <div class="flex justify-end">
        

        <ButtonBaseLayout
          :disabled="!editedTitle && !fileImage"
          class="disabled:opacity-50 disabled:cursor-not-allowed inline-flex"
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
