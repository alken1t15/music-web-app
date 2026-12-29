<script setup lang="ts">
import { onUnmounted, ref } from "vue";
import ModalLayout from "../layouts/ModalLayout.vue";
import ButtonBase from "./ButtonBase.vue";
import type { Track } from "../types/interfaces";
import { usePlaylistStore } from "../stores/PlaylistStore";
import getErrorMessage from "../utils/getErrorMessage";

const { track } = defineProps<{ track: Track }>();
const emit = defineEmits<{ close: []; saved: [track: Track] }>();
const store = usePlaylistStore();
const title = ref(track.title);
const cover = ref<File | null>(null);
const preview = ref("");
const pending = ref(false);
const error = ref("");

const clearPreview = () => {
  if (preview.value) URL.revokeObjectURL(preview.value);
  preview.value = "";
};

const chooseCover = (event: Event) => {
  clearPreview();
  cover.value = (event.target as HTMLInputElement).files?.[0] ?? null;
  if (cover.value) preview.value = URL.createObjectURL(cover.value);
};

onUnmounted(clearPreview);

const save = async () => {
  const nextTitle = title.value.trim();
  if (pending.value || !nextTitle) return;
  const form = new FormData();
  if (nextTitle !== track.title) form.append("title", nextTitle);
  if (cover.value) form.append("cover", cover.value);
  if (!form.has("title") && !form.has("cover")) return;

  pending.value = true;
  error.value = "";
  try {
    emit("saved", await store.updateUpload(track.id, form));
  } catch (cause) {
    error.value = getErrorMessage(cause).message;
  } finally {
    pending.value = false;
  }
};
</script>

<template>
  <ModalLayout>
    <template #header><h2>Редактировать трек</h2></template>
    <template #body>
      <label class="block">
        Название
        <input v-model="title" maxlength="255" class="mt-1 block w-full rounded border px-2 py-1" />
      </label>
      <label class="block">
        Новая обложка
        <input type="file" accept="image/png,image/jpeg,.png,.jpg,.jpeg" class="mt-1 block" @change="chooseCover" />
      </label>
      <img v-if="preview" :src="preview" alt="Предпросмотр обложки" class="size-24 rounded object-cover" />
      <p v-if="error" role="alert" class="text-red-300">{{ error }}</p>
    </template>
    <template #footer>
      <div class="flex justify-end gap-2">
        <ButtonBase type="button" :disabled="pending" @click="emit('close')">Отмена</ButtonBase>
        <ButtonBase type="button"
          :disabled="pending || !title.trim() || (title.trim() === track.title && !cover)" @click="save">
          {{ pending ? "Сохраняем…" : "Сохранить" }}
        </ButtonBase>
      </div>
    </template>
  </ModalLayout>
</template>
