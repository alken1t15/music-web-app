import { onBeforeUnmount, onMounted, watch, type Ref } from "vue";

export const useClickOutside = (
  el_target_ref: Ref<HTMLElement | null>,
  callback_fn: () => void,
) => {
  let listener = (e: Event) => {
    const el = el_target_ref.value;

    if (!el) return;

    if (e.target instanceof Node && !el.contains(e.target)) {
      callback_fn();
    }
  };

  onMounted(() => {
    document.addEventListener("pointerdown", listener);
  });

  onBeforeUnmount(() => {
    document.removeEventListener("pointerdown", listener);
  });
};
