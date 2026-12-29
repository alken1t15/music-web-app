<script setup lang="ts">
import MediaImage from "./MediaImage.vue";
import getIcon from '../utils/getIcon';


defineProps<{
  isEditing?: boolean,
  coverTrack?: string,
  previewImage: string | null
}>();

const emit = defineEmits<{
  (e: 'reset-preview'): void;
  (e: 'upload', event: Event): void;
}>();

</script>

<template>
  <div
    class="relative group w-32 aspect-square rounded-sm overflow-hidden"
  >
    <div
      class="flex justify-center items-center h-full  rounded-lg border-2 border-(--dark-theme-forth)"
      v-if="!previewImage && !isEditing"
    >
      <component :is="getIcon('picture')" class="w-8 h-8"></component>
    </div>


    <MediaImage
      v-if="!previewImage && isEditing"
      class="w-32 h-32 rounded-lg object-cover"
      :src="coverTrack"
    />

    <img
      v-if="previewImage"
      :src="previewImage"
      class="w-full h-full object-cover aspect-square rounded-sm z-50"
    />

    

    <button v-if="previewImage" @click="emit('reset-preview')" class="absolute top-0 right-0 bg-(--dark-theme-third) opacity-100 rounded-full p-1 cursor-pointer z-51  ">
       <component :is="getIcon('cross')" class="w-4 h-4"></component>
    </button>
    

    <label for="fileInput">
      <div
        v-if="!previewImage"
        class="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-600 cursor-pointer"
      >
        <button
          class="p-2 rounded-full bg-(--dark-theme-forth) pointer-events-none flex justify-center items-center w-12 h-12"
        >
          <component :is="getIcon('upload')" class="w-8 h-8 text-(--dark-theme-fifth)"></component>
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
