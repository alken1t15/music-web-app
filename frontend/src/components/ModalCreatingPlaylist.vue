<script setup lang="ts">
import ModalLayout from "../layouts/ModalLayout.vue";
import { useModalStore } from "../stores/ModalStore";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import { ref } from "vue";
import { usePlaylistStore } from "../stores/PlaylistStore";

const playlistStore = usePlaylistStore();
const modalStore = useModalStore();

const fileInput = ref<HTMLInputElement | null>(null);
const previewImage = ref<string | null>(null);

const onFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files === null) return null;

  const file = target.files[0];

  if (file && file.type.startsWith("image/")) {
    const reader = new FileReader();
    reader.onload = () => {
      previewImage.value = reader.result as string;
    };
    reader.readAsDataURL(file);
  }
};

const resetOnFileChange = () => {
  previewImage.value = null;
  if (fileInput.value) {
    console.log(fileInput.value.value);
    fileInput.value.value = "";
  }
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
        <div>
          <div>
            <div
              class="relative group w-32 aspect-square rounded-sm overflow-hidden"
            >
              <!-- Превью изображения -->
              <div
                class="flex justify-center items-center h-full border-3 rounded-lg"
                v-if="!previewImage"
              >
                <i class="fa-solid fa-image text-4xl"></i>
              </div>

              <img
                v-if="previewImage"
                :src="previewImage"
                class="w-full h-full object-cover aspect-square rounded-sm z-50"
              />

              <!-- Кнопка закрытия — ВНЕ label! -->
              <i
                v-if="previewImage"
                @click="resetOnFileChange"
                class="fa-solid fa-xmark absolute top-0 right-0 bg-(--dark-theme-color-fifth) text-white rounded-sm p-1 z-51 cursor-pointer"
              ></i>

              <!-- Зона загрузки (label) -->
              <label for="file-upload">
                <div
                  v-if="!previewImage"
                  class="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-500 cursor-pointer"
                >
                  <button
                    class="bg-white p-2 rounded-full w-[60px] aspect-square pointer-events-none"
                  >
                    <i class="fa-solid fa-upload text-gray-800"></i>
                  </button>
                </div>
              </label>

              <input
                id="file-upload"
                ref="fileInput"
                class="hidden"
                type="file"
                accept="image/*"
                @change="onFileChange"
              />
            </div>
          </div>
        </div>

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
                v-model="playlistStore.titlePlaylist"
              />
            </template>
          </BaseInputLayout>

          <BaseInputLayout>
            <template #label>
              <label> Описание плейлиста </label>
            </template>
            <template #input>
              <input
                type="text"
                class="rounded w-full block py-1.5 px-2 ring-1 ring-inset ring-gray-400 focus:text-gray-800"
                placeholder="Описание плейлиста"
              />
            </template>
          </BaseInputLayout>
        </div>
      </div>
    </template>
    <template #footer>
      <div class="flex justify-end">
        <!-- <ButtonBaseLayout
         
        type="button" aria-label="Создать плейлист">
          Создать
        </ButtonBaseLayout> -->
        <button
        class="cursor-pointer bg-blue-600 hover:bg-blue-700 text-white p-2 rounded-sm w-[120px]" 
        aria-label="Создать плейлист" @click="playlistStore.createPlaylist()">Создать</button>
      </div>
    </template>
  </ModalLayout>
</template>
