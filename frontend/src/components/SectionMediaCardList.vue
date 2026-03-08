<script setup lang="ts">
import TitleBase from "./TitleBase.vue";
import ShowAllMediaCard from "./ShowAllMediaCard.vue";

interface SectionMediaCardListProps {
  title: string;
  to: string;
  textLink?: string;
}

const props = withDefaults(defineProps<SectionMediaCardListProps>(), {
  textLink: "Показать все",
});
</script>

<template>
  <div class="mb-4 flex justify-between">
    <TitleBase size="h3">{{ props.title }}</TitleBase>
    <ShowAllMediaCard v-if="props.textLink" :to="props.to">{{
      textLink
    }}</ShowAllMediaCard>
  </div>
</template>
