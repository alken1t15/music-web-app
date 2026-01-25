<script setup lang="ts">
import { ref, onBeforeUnmount } from "vue";
import TitleBaseLayout from "../layouts/TitleBaseLayout.vue";
import { useUploadFileStore } from "../stores/UploadFileStore";

const isDragging = ref(false);
const file = ref<File | null>(null);
const fileUrl = ref<string | null>(null);
const fileInput = ref(null);

const uploadFileStore = useUploadFileStore();

const createUrl = (f: Blob) => {
  if (fileUrl.value) {
    URL.revokeObjectURL(fileUrl.value);
  }
  fileUrl.value = URL.createObjectURL(f);
};

const onChange = (e: Event) => {
  e.preventDefault();

  const target = e.target as HTMLInputElement;

  if (target.files === null) return null;

  const newFile = target.files[0];
  if (newFile) {
    file.value = newFile;
    createUrl(newFile);
  }
};

const dragover = (e: Event) => {
  e.preventDefault();
  isDragging.value = true;
};

const dragleave = () => {
  isDragging.value = false;
};

const drop = (e: DragEvent) => {
  if (e.dataTransfer === null) return;

  e.preventDefault();
  const droppedFile = e.dataTransfer.files[0];
  if (droppedFile) {
    file.value = droppedFile;
    createUrl(droppedFile);
    console.log(file.value);
  }
  isDragging.value = false;
};

const removeFile = () => {
  
  if (fileUrl.value) {
    URL.revokeObjectURL(fileUrl.value);
    fileUrl.value = null;
  }

  if (fileInput.value) {
    fileInput.value = null; // сброс input
  }

  file.value = null;
};

// при уничтожении компонента очищаем память
onBeforeUnmount(() => {
  if (fileUrl.value) {
    URL.revokeObjectURL(fileUrl.value);
  }
});

const handlefileUploading = () => {
  if (!file.value) return;
  uploadFileStore.fileUploading(file.value);
  console.log(file.value);
  removeFile();
};
</script>

<template>
  <TitleBaseLayout>Загрузка трека локально на ПК</TitleBaseLayout>
  <div
    class="dropzone-container"
    @dragover="dragover"
    @dragleave="dragleave"
    @drop="drop"
  >
    <input
      type="file"
      name="file"
      id="fileInput"
      class="hidden-input"
      @change="onChange"
      ref="fileInput"
      accept="audio/mpeg, .mp3, .mp4"
    />

    <label for="fileInput" class="file-label">
      <div v-if="isDragging">Отпустите, чтобы переместить файл сюда.</div>
      <div v-else>
        Перетащите файл сюда
        <div class="dropzone-container-choice">
          <hr />
          <span>или</span>
          <hr />
        </div>

        <div class="dropzone-container-filebtn">Выбрать файл</div>
      </div>
    </label>
  </div>

  <!-- Превью -->
  <div class="preview-container mt-4" v-if="file">
    <div class="preview-card">
      <i class="fa-solid fa-music"></i>

      <p>{{ file.name }} - {{ Math.round(file.size / 1000) + "kb" }}</p>

      <button
        class="preview-container-btnClose"
        type="button"
        @click="removeFile"
        title="Remove file"
        aria-label="Закрыть preload трек"
      >
        <i class="fa-solid fa-xmark"></i>
      </button>
    </div>
  </div>

  <button
    v-if="file"
    class="bg-blue-600 rounded-sm text-white hover:bg-blue-700 p-2 mt-4 gap cursor-pointer"
    type="submit"
    @click="handlefileUploading"
  >
    <i class="fa-solid fa-upload fa-lg mr-2"></i>
    Загрузить трек
  </button>
</template>

<style scoped lang="scss">
.dropzone-container {
  margin-top: 1em;
  padding: 4rem;
  background: var(--dark-theme-playlist-color);
  border: 3px dashed;
  border-color: #9e9e9e;
  text-align: center;
  color: #fff;
  & span {
    display: inline-block;
  }

  &-filebtn {
    background-color: var(--dark-color-for-bg-white);
    color: #fff;
    padding: 0.5em;
    border-radius: 0.25rem;
    font-size: 20px;
    display: inline-block;
  }

  &-choice {
    display: flex;
    align-items: center;
    justify-content: center;
    & hr {
      width: 75px;
    }
    & span {
      margin: 0 10px;
    }
  }
}

.hidden-input {
  opacity: 0;
  overflow: hidden;
  position: absolute;
  width: 1px;
  height: 1px;
}

.file-label {
  font-size: 25px;
  display: block;
  cursor: pointer;
}

.preview-container {
  display: flex;
  margin-top: 1rem;
  position: relative;
  color: #fff;

  &-btnClose {
    position: absolute;
    right: -10px;
    top: -10px;
    background-color: #fff;
    color: #000;
    border-radius: 50%;
    width: 24px;
    height: 24px;
    cursor: pointer;
  }
}

.preview-card {
  display: flex;
  align-items: center;
  border: 2px solid #a2a2a2;
  padding: 10px;
  width: 100%;
  border-radius: 0.25rem;
  gap: 10px;

  & p {
    font-size: 20px;
  }
}

.preview-img {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  border: 1px solid #a2a2a2;
  background-color: #a2a2a2;
  object-fit: cover;
}
</style>
