<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import ButtonBase from "./ButtonBase.vue";
import TrackListItem from "./TrackListItem.vue";
import { downloadHistory, getHistory, getHistoryStats, type HistoryStats } from "../services/musicApi";
import { usePagedItems } from "../composables/usePagedItems";
import getErrorMessage from "../utils/getErrorMessage";

const history = usePagedItems(getHistory, "Не удалось загрузить историю.");
const { items, pending, hasNext, error, load } = history;
const days = ref(30);
const stats = ref<HistoryStats | null>(null);
const statsError = ref("");
const today = new Date();
const to = ref(today.toISOString().slice(0, 10));
const from = ref(new Date(today.getTime() - 29 * 86_400_000).toISOString().slice(0, 10));
const exporting = ref(false);
const exportError = ref("");

onMounted(() => void load(true));
watch(days, async (period, _, onCleanup) => {
  const request = new AbortController();
  onCleanup(() => request.abort());
  stats.value = null;
  statsError.value = "";
  try {
    const result = await getHistoryStats(period, request.signal);
    if (!request.signal.aborted) stats.value = result;
  } catch {
    if (!request.signal.aborted) statsError.value = "Не удалось загрузить статистику.";
  }
}, { immediate: true });

const download = async () => {
  if (exporting.value || !from.value || !to.value || from.value > to.value) return;
  exporting.value = true;
  exportError.value = "";
  try {
    await downloadHistory(from.value, to.value);
  } catch (cause) {
    exportError.value = getErrorMessage(cause).message;
  } finally {
    exporting.value = false;
  }
};
const formatDate = new Intl.DateTimeFormat("ru-RU", { dateStyle: "medium", timeStyle: "short" });
</script>

<template>
  <section class="grid gap-5">
    <h1 class="text-3xl font-semibold">История прослушиваний</h1>
    <div class="grid gap-3 rounded-xl bg-(--dark-theme-secondary) p-4">
      <label class="flex flex-wrap items-center gap-2">Статистика за
        <select v-model.number="days" class="rounded border border-gray-500 bg-neutral-800 p-1">
          <option :value="7">7 дней</option><option :value="30">30 дней</option><option :value="90">90 дней</option>
        </select>
      </label>
      <p v-if="statsError" role="alert">{{ statsError }}</p>
      <p v-else-if="!stats" role="status">Загружаем статистику…</p>
      <div v-else class="grid gap-4 sm:grid-cols-2">
        <div v-for="section in [{ title: 'Топ треков', rows: stats.tracks }, { title: 'Топ артистов', rows: stats.artists }]" :key="section.title">
          <h2 class="font-semibold">{{ section.title }}</h2>
          <p v-if="!section.rows.length" class="text-sm">Пока нет данных.</p>
          <ol v-else class="grid gap-1">
            <li v-for="row in section.rows" :key="row.id" class="flex justify-between gap-2 text-sm">
              <span>{{ row.name }}</span><span>{{ row.plays }}</span>
            </li>
          </ol>
        </div>
      </div>
    </div>
    <form class="flex flex-wrap items-end gap-3" @submit.prevent="download">
      <label class="grid gap-1">С <input v-model="from" required type="date" class="rounded border border-gray-500 px-2 py-1" /></label>
      <label class="grid gap-1">По <input v-model="to" required :min="from" type="date" class="rounded border border-gray-500 px-2 py-1" /></label>
      <ButtonBase type="submit" :disabled="exporting || !from || !to || from > to">{{ exporting ? "Готовим файл…" : "Скачать CSV" }}</ButtonBase>
      <p v-if="exportError" role="alert">{{ exportError }}</p>
    </form>
    <h2 class="text-xl font-semibold">Недавние треки</h2>
    <ul v-if="items.length" class="grid gap-1">
      <li v-for="entry in items" :key="`${entry.track.id}:${entry.playedAt}`" class="min-w-0">
        <TrackListItem :track="entry.track">
          <template #actions><time class="text-xs" :datetime="entry.playedAt">{{ formatDate.format(new Date(entry.playedAt)) }}</time></template>
        </TrackListItem>
      </li>
    </ul>
    <p v-if="pending" role="status">Загружаем историю…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="!items.length">Здесь появятся прослушанные треки.</p>
    <ButtonBase v-if="hasNext || error" type="button" :disabled="pending" class="justify-self-start" @click="load()">
      {{ error ? "Повторить" : "Загрузить ещё" }}
    </ButtonBase>
  </section>
</template>
