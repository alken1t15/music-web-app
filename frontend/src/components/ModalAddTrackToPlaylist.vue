<script setup lang="ts">
import { onBeforeUnmount, ref } from "vue";
import { useRoute } from "vue-router";
import ModalLayout from "../layouts/ModalLayout.vue";
import ButtonBaseLayout from "./ButtonBase.vue";
import TitleBase from "./TitleBase.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import { usePlaylistStore, type DuplicateUpload } from "../stores/PlaylistStore";
import { useFileImage } from "../composables/useFIleImage";
import { useToast } from "../composables/useToast";
import { useModalStore } from "../stores/ModalStore";
import { useFileTrack } from "../composables/useFileTrack";
import { truncateFileName } from "../utils/truncateText";
import UploadImage from "./UploadImage.vue";
import getIcon from "../utils/getIcon";

const modalStore = useModalStore();
const playlistStore = usePlaylistStore();
const route = useRoute();
const { error: showError } = useToast();
const { previewImage, file: fileImage, OnFileImageChange, resetOnFileImageChange } = useFileImage();
const { file: fileTrack, onChangeFile: onChangeFileTrack, removeFile } = useFileTrack();

const titleTrack = ref("");
const pending = ref(false);
const duplicate = ref<(DuplicateUpload & { playlistId: number }) | null>(null);

onBeforeUnmount(removeFile);

const changeTrack = (event: Event) => {
  onChangeFileTrack(event);
  titleTrack.value = fileTrack.value?.name.replace(/\.mp3$/i, "").slice(0, 255) ?? "";
  duplicate.value = null;
};

const clearTrack = () => {
  removeFile();
  titleTrack.value = "";
  duplicate.value = null;
};

const handleAddTrackToPlaylist = async () => {
  if (pending.value) return;

  const audio = fileTrack.value;
  const title = titleTrack.value.trim();
  const playlistId = Number(route.params.playlistId);
  if (!audio || !/\.mp3$/i.test(audio.name) || !title) {
    showError("Выберите MP3 и укажите название трека");
    return;
  }

  const formData = new FormData();
  formData.append("id", String(playlistId));
  formData.append("title", title);
  formData.append("audio", audio);
  if (fileImage.value) formData.append("image", fileImage.value);

  pending.value = true;
  try {
    const result = await playlistStore.addTrackToPlaylist(formData);
    duplicate.value = result ? { ...result, playlistId } : null;
  } finally {
    pending.value = false;
  }
};

const useExistingUpload = async () => {
  const existing = duplicate.value;
  if (!existing || existing.alreadyInPlaylist || pending.value) return;

  pending.value = true;
  try {
    await playlistStore.addExistingTrack(existing.playlistId, existing.trackId);
  } finally {
    pending.value = false;
  }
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
      <fieldset :disabled="pending" class="flex gap-4">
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
                class="hidden"
                accept="audio/mpeg,.mp3"
                @change="changeTrack"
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
                  @click="clearTrack"
                  class="cursor-pointer absolute top-1/2 translate-y-[-50%] right-3 text-(--dark-theme-fifth) rounded-full w-6 h-6 flex items-center justify-center"
                  aria-label="Закрыть окно"
                >
                  <!-- <i class="fa-solid fa-xmark fa-lg"></i> -->
                  <component class="w-4 h-4" :is="getIcon('cross')"></component>
                </button>
              </div>
            </template>
          </BaseInputLayout>

          <div v-if="fileTrack" class="flex flex-col gap-1">
            <label for="upload-track-title">Название трека</label>
            <input
              id="upload-track-title"
              v-model="titleTrack"
              type="text"
              maxlength="255"
              class="rounded-lg border border-(--dark-theme-forth) px-2 py-1.5"
            />
          </div>
        </div>
      </fieldset>

      <div v-if="duplicate" class="mt-4 rounded-lg border border-(--dark-theme-forth) p-3" role="status">
        {{ duplicate.alreadyInPlaylist ? "Этот трек уже есть в плейлисте." : "Этот трек уже загружен. Можно добавить его в плейлист." }}
      </div>
    </template>

    <template #footer>
      <div class="flex justify-end">
        <ButtonBaseLayout
          v-if="duplicate && !duplicate.alreadyInPlaylist"
          :disabled="pending"
          @click="useExistingUpload"
          type="button"
        >
          {{ pending ? "Добавляем…" : "Добавить существующий трек" }}
        </ButtonBaseLayout>
        <ButtonBaseLayout
          v-else-if="!duplicate"
          :disabled="pending || !fileTrack || !titleTrack.trim()"
          @click="handleAddTrackToPlaylist"
          type="button"
        >
          {{ pending ? "Загружаем…" : "Загрузить трек" }}
        </ButtonBaseLayout>
      </div>
    </template>
  </ModalLayout>
</template>
