<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useLikesStore } from "../stores/LikesStore";
import type { Track } from "../types/interfaces";
import TrackList from "./TrackList.vue";
import ButtonBase from "./ButtonBase.vue";

const likes = useLikesStore();
const tracks = ref<Track[]>([]);
const page = ref(0);
const hasNext = ref(false);
const pending = ref(false);
const error = ref("");
const requestedPage = ref(0);
const visible = computed(() => tracks.value.filter(track => likes.liked[track.id] !== false));

const load = async (next: number) => {
  if (pending.value) return;
  requestedPage.value = next;
  pending.value = true;
  error.value = "";
  try {
    const result = await likes.loadPage(next);
    tracks.value = next === 0 ? [] : tracks.value;
    const known = new Set(tracks.value.map(track => track.id));
    tracks.value.push(...result.items.map(({ track }) => track).filter(track => !known.has(track.id)));
    page.value = next;
    hasNext.value = result.hasNext;
  } catch {
    error.value = "Не удалось загрузить понравившиеся треки";
  } finally {
    pending.value = false;
  }
};

watch(() => tracks.value.some(track => likes.liked[track.id] === false), (removed) => {
  if (removed && !pending.value) void load(0);
});

onMounted(() => void load(0));
</script>

<template>
  <section class="grid gap-4">
    <h1 class="text-3xl font-semibold">Понравившиеся</h1>
    <p v-if="pending && !visible.length" role="status">Загружаем треки…</p>
    <p v-if="error" role="alert">{{ error }}</p>
    <p v-if="!pending && !error && !visible.length">Здесь появятся треки, которым вы поставите лайк.</p>
    <TrackList v-if="visible.length" :tracks="visible" />
    <ButtonBase v-if="hasNext || error" type="button" :disabled="pending" class="justify-self-start"
      @click="load(error ? requestedPage : page + 1)">
      {{ error ? "Повторить" : "Загрузить ещё" }}
    </ButtonBase>
  </section>
</template>
