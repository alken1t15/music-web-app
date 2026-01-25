<script setup lang="ts">
import { ref } from "vue";


defineProps<{
  isEditing?: boolean,
  coverTrack?: string,
  previewImage: string | null
}>();

const emit = defineEmits<{
  (e: 'reset-preview'): void;
  (e: 'upload', event: Event): void;
}>();

const fileInput = ref(null);
</script>

<template>
  <div
    class="relative group w-32 aspect-square rounded-sm overflow-hidden"
  >
    <div
      class="flex justify-center items-center h-full border-3 rounded-lg"
      v-if="!previewImage && !isEditing"
    >
      <i class="fa-solid fa-image text-4xl"></i>
    </div>


      <img
        class="flex justify-center items-center  rounded-lg object-cover w-32 h-32"
        v-if="!previewImage && isEditing"
        :src="coverTrack">
    </img>

    <img
      v-if="previewImage"
      :src="previewImage"
      class="w-full h-full object-cover aspect-square rounded-sm z-50"
    />

    <i
      v-if="previewImage"
      @click="emit('reset-preview')"
      class="fa-solid fa-xmark absolute top-0 right-0 bg-(--dark-theme-color-fifth) text-white rounded-sm p-1 z-51 cursor-pointer"
    ></i>

    <label for="fileInput">
      <div
        v-if="!previewImage"
        class="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-500 cursor-pointer"
      >
        <button
          class="bg-white p-2 rounded-full w-[60px] aspect-square pointer-events-none"
        >
          <i class="fa-solid fa-upload text-gray-800"></i>
        </button>
      </div>
    </label>
    <input
      id="fileInput"
      ref="fileInput"
      accept="image/*"
      class="hidden"
      type="file"
      @change="emit('upload', $event)"
    />
  </div>
</template>
