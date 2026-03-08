import { computed } from "vue";
import { useRoute } from "vue-router";
export const usePlaylistId = () => {
  const route = useRoute();

  const playlistId = computed(() => {
    return route.params.playlistId;
  });

  return { playlistId };
 
};
