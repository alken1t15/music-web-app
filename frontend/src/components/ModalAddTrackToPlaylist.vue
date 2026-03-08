<script setup>
import ModalLayout from "../layouts/ModalLayout.vue";
import ButtonBaseLayout from "./ButtonBase.vue";
import TitleBase from "./TitleBase.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import { ref, computed, watch } from "vue";
import { usePlaylistStore } from "../stores/PlaylistStore";
import { useFileImage } from "../composables/useFIleImage";
import { useToast } from "../composables/useToast";
import { useModalStore } from "../stores/ModalStore";
import { useFileTrack } from "../composables/useFileTrack";
import { truncateText, truncateFileName } from "../utils/truncateText";
import { useRoute } from "vue-router";
import UploadImage from "./UploadImage.vue";
import getIcon from "../utils/getIcon";
import BaseInput from "./BaseInput.vue";

const modalStore = useModalStore();

const {
  previewImage,
  file: fileImage,
  OnFileImageChange,
  resetOnFileImageChange,
} = useFileImage();

const {
  file: fileTrack,
  fileUrl,
  onChangeFile: onChangeFileTrack,
  removeFile,
} = useFileTrack();
const { success: successMessage, error: errorMessage } = useToast();

const fileInputTrackRef = (ref < HTMLInputElement) | (null > null);
const fileInputImageRef = (ref < HTMLInputElement) | (null > null);

const titleTrack = ref("");

const route = useRoute();
const playlistId = Number(route.params.playlistId);

const playlistStore = usePlaylistStore();

const handleAddTrackToPlaylist = () => {
  if (
    !fileImage.value ||
    !fileTrack.value ||
    !titleTrack.value ||
    titleTrack.value.trim() === ""
  ) {
    errorMessage("Не все поля были заполнены");
  }

  const formData = new FormData();

  formData.append("id", playlistId);
  formData.append("title", fileTrack.value.name);
  if (fileTrack.value) {
    formData.append("audio", fileTrack.value);
  }
  if (fileImage.value) {
    formData.append("image", fileImage.value);
  } else {
    formData.append("image", "favorite.jpg");
  }

  playlistStore.addTrackToPlaylist(formData);
};
</script>

<template>
  <ModalLayout>
    <template #header>
      <TitleBase size="h5">Загрузка трека в плейлист</TitleBase>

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
      <div class="flex gap-4">
        <UploadImage
          :is-editing="false"
          :preview-image="previewImage"
          @reset-preview="resetOnFileImageChange"
          @upload="OnFileImageChange"
        />

        <div class="flex-1 flex flex-col gap-2">
          <BaseInputLayout>
            <template #label>
              <label>Трек </label>
            </template>
            <template #input>
              <input
                v-if="!fileTrack"
                type="file"
                id="fileInputTrackRef"
                ref="fileInputTrackRef"
                class="hidden"
                accept="audio/mpeg, .mp3, .mp4"
                @change="onChangeFileTrack"
              />

              <label
                v-if="!fileTrack"
                for="fileInputTrackRef"
                class="bg-(--dark-theme-primary) text-white w-[150px] p-1 cursor-pointer rounded-lg text-center"
                >Выбрать файл</label
              >

              <div
                v-if="fileTrack"
                class="relative border-1 py-1.5 px-2 bg-(--dark-theme-secondary) rounded-lg"
              >
                <p class="text-sm">
                  {{ truncateFileName(fileTrack.name, 25) }}
                </p>
                <button
                  type="button"
                  @click="removeFile"
                  class="cursor-pointer absolute top-1/2 translate-y-[-50%] right-3 text-(--dark-theme-fifth) rounded-full w-6 h-6 flex items-center justify-center"
                  aria-label="Закрыть окно"
                >
                  <!-- <i class="fa-solid fa-xmark fa-lg"></i> -->
                  <component class="w-4 h-4" :is="getIcon('cross')"></component>
                </button>
              </div>
            </template>
          </BaseInputLayout>

          <!-- <BaseInputLayout>
            <template #label>
              <label> Название Трека </label>
            </template>
            <template #input>
              <input
                v-if="fileTrack"
                type="text"
                class="rounded w-full block py-1.5 px-2 ring-1 ring-inset ring-gray-400"
                placeholder="Название Трека"
                v-model="titleTrack"
              />
            </template>
          </BaseInputLayout> -->
        </div>
      </div>
    </template>

    <template #footer>
      <div class="flex justify-end">
        <ButtonBaseLayout
          class="w-[250px] h-[40px]"
          @click="handleAddTrackToPlaylist"
          type="button"
          aria-label="Создать плейлист"
        >
          Загрузить трек в плейлист
        </ButtonBaseLayout>
      </div>
    </template>
  </ModalLayout>
</template>
