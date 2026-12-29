<script setup lang="ts">
import { onMounted, ref } from "vue";
import ModalLayout from "../layouts/ModalLayout.vue";
import ButtonBase from "./ButtonBase.vue";
import api from "../services/apiInstance";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";
import type { Playlist, Track, User } from "../types/interfaces";

const { track } = defineProps<{ track: Track }>();
const emit = defineEmits<{ close: [] }>();
const playlists = ref<Playlist[]>([]);
const { success } = useToast();
const selected = ref<number | "">("");
const loading = ref(true);
const pending = ref(false);
const error = ref("");

onMounted(async () => {
  try {
    const { data } = await api.get<User>("/user/me");
    playlists.value = (data.playlists ?? []).filter(playlist => !playlist.favorites);
  } catch (cause) {
    error.value = getErrorMessage(cause).message;
  } finally {
    loading.value = false;
  }
});

const add = async () => {
  if (!selected.value || pending.value) return;
  pending.value = true;
  error.value = "";
  try {
    await api.post("/playlist/tracks/add", { idPlayList: selected.value, musicId: track.id });
    success("Трек добавлен в плейлист");
    emit("close");
  } catch (cause) {
    error.value = getErrorMessage(cause).message;
  } finally {
    pending.value = false;
  }
};
</script>

<template>
  <ModalLayout>
    <template #header><h2>Добавить трек в плейлист</h2></template>
    <template #body>
      <p class="break-words">{{ track.title }}</p>
      <p v-if="loading" role="status">Загружаем плейлисты…</p>
      <label v-else-if="playlists.length" class="block">
        Плейлист
        <select v-model="selected" class="mt-2 block w-full rounded-md border border-gray-500 bg-neutral-800 px-3 py-2">
          <option disabled value="">Выберите плейлист</option>
          <option v-for="item in playlists" :key="item.id" :value="item.id">{{ item.title }}</option>
        </select>
      </label>
      <p v-else-if="!error">Создайте плейлист в коллекции, чтобы добавить в него трек.</p>
      <p v-if="error" role="alert" class="text-red-300">{{ error }}</p>
    </template>
    <template #footer>
      <div class="flex justify-end gap-2">
        <ButtonBase type="button" :disabled="pending" @click="emit('close')">Закрыть</ButtonBase>
        <ButtonBase type="button" :disabled="pending || !selected" @click="add">{{ pending ? "Добавляем…" : "Добавить" }}</ButtonBase>
      </div>
    </template>
  </ModalLayout>
</template>
