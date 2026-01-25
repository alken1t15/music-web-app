<script setup lang="ts">
import ModalLayout from "../layouts/ModalLayout.vue";
import { useModalStore } from "../stores/ModalStore";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";

import { ref } from "vue";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useToast } from "../composables/useToast";
import { useFileImage } from "../composables/useFIleImage";
import Toggle from "./Toggle.vue";
import UploadImage from "./UploadImage.vue";

const playlistStore = usePlaylistStore();
const modalStore = useModalStore();

const { success: successMessage,error: errorMessage } = useToast();
const { previewImage, file, OnFileImageChange, resetOnFileImageChange } =
  useFileImage();


const titlePlaylist = ref("");
const isPublicPlaylist = ref(false);

const handleCreatingPlaylist = () => {
  if (!titlePlaylist.value 
  || titlePlaylist.value.trim() === ""
  || !file.value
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

  successMessage(`Плейлист успешно создан ${titlePlaylist.value}, обновите страницу`)
};

</script>

<template>
  <ModalLayout>
    <template #header>
      <h3 class="text-xl font-semibold text-gray-900">Создание плейлиста</h3>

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
      <div class="flex gap-4 items-center">
        
        <UploadImage 
        :is-editing="false"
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
                type="text"
                class="rounded w-full block py-1.5 px-2 ring-1 ring-inset ring-gray-400 focus:text-gray-800"
                placeholder="Название плейлиста"
                v-model="titlePlaylist"
              />
            </template>
          </BaseInputLayout>

          <toggle
            title-toggle="Публичный плейлист"
            v-model="isPublicPlaylist"
          ></toggle>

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
