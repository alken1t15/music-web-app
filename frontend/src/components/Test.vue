<script setup lang="ts">
import { onMounted, onUnmounted } from "vue";
import getErrorMessage from "../utils/getErrorMessage";
import { useAuth } from "../composables/useAuth";
import { getFile } from "../utils/getFile";
import { ref } from "vue";

const { token } = useAuth();
const imageUrl = ref("");
const fileUrl = ref<string | null>(null);

onMounted(async () => {
  try {
    const blob = await getFile(`adele.jpg`);
    if (blob) {
      fileUrl.value = URL.createObjectURL(blob);
    }
  } catch (error: unknown) {
    const errorMessage = getErrorMessage(error);
    console.log(errorMessage);
  }
});

onUnmounted(() => {
  if (fileUrl.value) {
    console.log("URL.revokeObjectURL called");
    URL.revokeObjectURL(fileUrl.value);
    fileUrl.value = null;
  }
});
</script>

<template>
  <div>Test component1</div>
  <img v-if="fileUrl" :src="fileUrl" />
</template>
