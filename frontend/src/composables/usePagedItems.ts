import { onUnmounted, ref, shallowRef } from "vue";
import type { Page } from "../services/musicApi";

export const usePagedItems = <T>(fetchPage: (page: number, signal: AbortSignal) => Promise<Page<T>>, message: string) => {
  const items = shallowRef<T[]>([]);
  const pending = ref(false);
  const hasNext = ref(false);
  const error = ref("");
  let current: AbortController | undefined;
  let page = 0;

  const reset = () => {
    current?.abort();
    current = undefined;
    items.value = [];
    hasNext.value = false;
    error.value = "";
    pending.value = false;
    page = 0;
  };

  const load = async (first = false) => {
    if (first) reset();
    if (pending.value) return;
    const request = new AbortController();
    current = request;
    pending.value = true;
    error.value = "";
    try {
      const result = await fetchPage(page, request.signal);
      if (request !== current) return;
      items.value = [...items.value, ...result.items];
      hasNext.value = result.hasNext;
      page++;
    } catch {
      if (request === current) error.value = message;
    } finally {
      if (request === current) pending.value = false;
    }
  };

  onUnmounted(reset);
  return { items, pending, hasNext, error, load, reset };
};
