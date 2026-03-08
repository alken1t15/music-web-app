<script setup lang="ts">
interface ErrorMessageProps {
  error: string;
}

const props = withDefaults(defineProps<ErrorMessageProps>(), {
  error: "",
});
</script>

<template>
  <p class="text-sm text-red-600 mt-1">{{ props.error }}</p>
</template>
