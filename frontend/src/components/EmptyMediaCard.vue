<script setup lang="ts">
import getIcon from "../utils/getIcon";
</script>

<template>
  <div class="flex justify-center items-center flex-col ">
    <component
      :is="getIcon('about')"
      class="w-16 h-16 text-(--dark-theme-forth)"
    ></component>
    <p class="text-(--dark-theme-fifth) text-center">
      В плейлисте пусто <br />загрузите свои треки
    </p>
  </div>
</template>
