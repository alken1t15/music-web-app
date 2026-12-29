<script setup lang="ts">
import { watch } from "vue";
import { useLikesStore } from "../stores/LikesStore";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";
import getIcon from "../utils/getIcon";

const { trackId } = defineProps<{ trackId: number }>();
const likes = useLikesStore();
const { error: showError } = useToast();

watch(() => trackId, (id) => {
  void likes.loadStatus(id).catch(() => {});
}, { immediate: true });

const toggle = async () => {
  const id = trackId;
  try {
    if (!(id in likes.liked)) await likes.loadStatus(id);
    if (id === trackId) await likes.toggle(id);
  } catch (error) {
    showError(getErrorMessage(error).message);
  }
};
</script>

<template>
  <button type="button" :disabled="likes.pending[trackId]"
    :aria-pressed="likes.liked[trackId] ?? false"
    :aria-label="likes.liked[trackId] ? 'Снять лайк' : 'Поставить лайк'"
    :class="likes.liked[trackId] ? 'text-red-400' : 'text-(--dark-theme-forth)'"
    class="cursor-pointer rounded p-1 hover:text-red-400 disabled:opacity-60" @click.stop="toggle">
    <component :is="getIcon('heart')" class="size-5" />
  </button>
</template>
