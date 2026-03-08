<script setup lang="ts">
import ModalLayout from "../layouts/ModalLayout.vue";
import TitleBase from "./TitleBase.vue";
import { useModalStore } from "../stores/ModalStore";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "./ButtonBase.vue";

import { ref } from "vue";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useToast } from "../composables/useToast";
import { useFileImage } from "../composables/useFIleImage";
// import Toggle from "./Toggle.vue";
import UploadImage from "./UploadImage.vue";

import BaseBtnCross from "./BaseBtnCross.vue";
import BaseInput from "./BaseInput.vue";

const playlistStore = usePlaylistStore();
const modalStore = useModalStore();

const { success: successMessage, error: errorMessage } = useToast();
const { previewImage, file, OnFileImageChange, resetOnFileImageChange } =
  useFileImage();

const titlePlaylist = ref("");
const isPublicPlaylist = ref(false);

const handleCreatingPlaylist = () => {
  if (
    !titlePlaylist.value ||
    titlePlaylist.value.trim() === "" ||
    !file.value
  ) {
    errorMessage("Не все поля были заполнены");
    return;
  }

  const formData = new FormData();

  formData.append("title", titlePlaylist.value);
  formData.append("isPublic", String(isPublicPlaylist.value));
  if (file.value) {
    formData.append("image", file.value);
  }

  playlistStore.createPlaylist(formData);
  resetOnFileImageChange();

  successMessage(`Плейлист успешно создан ${titlePlaylist.value}`);
};
</script>

<template>
  <ModalLayout>
    <template #header>
      <TitleBase size="h5">Создание плейлиста</TitleBase>

      <BaseBtnCross
        aria-label="Закрыть модальное окно"
        @click="modalStore.closeModal()"
        size="md"
      />
    </template>
    <template #body>
      <div class="flex gap-4">
        <UploadImage
          :is-editing="false"
          :preview-image="previewImage"
          @reset-preview="resetOnFileImageChange"
          @upload="OnFileImageChange"
        />

        <div class="flex-1 flex flex-col gap-2">
          <BaseInput
            label="Название плейлиста"
            placeholder="Название плейлиста"
            v-model="titlePlaylist"
            variant="modal"
          />

          <!-- <toggle
            title-toggle="Публичный плейлист"
            v-model="isPublicPlaylist"
          ></toggle> -->
        </div>
      </div>
    </template>
    <template #footer>
      <div class="flex justify-end">
        <ButtonBaseLayout
          @click="handleCreatingPlaylist"
          type="button"
          aria-label="Создать плейлист"
        >
          Создать
        </ButtonBaseLayout>
      </div>
    </template>
  </ModalLayout>
</template>
