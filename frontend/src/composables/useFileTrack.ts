import { ref } from "vue";

export const useFileTrack = () => {
  const file = ref<File | null>(null);
  const fileUrl = ref<string | null>(null);

  const createUrl = (file: Blob) => {
    if (fileUrl.value) {
      URL.revokeObjectURL(fileUrl.value);
    }
    fileUrl.value = URL.createObjectURL(file);
  };

  const onChangeFile = (event: Event) => {
    event.preventDefault();

    const target = event.target as HTMLInputElement;

    if (target.files === null) return null;

    const newFile = target.files[0];
    if (newFile) {
      file.value = newFile;
      createUrl(newFile);
    }
  };

  const removeFile = () => {
    if (fileUrl.value) {
      URL.revokeObjectURL(fileUrl.value);
      fileUrl.value = null;
    }
    file.value = null;
  };


  return{
    file,
    fileUrl,
    createUrl,
    onChangeFile,
    removeFile
  }
};
