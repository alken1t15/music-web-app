import { ref } from "vue";

export const useFileImage = () => {
  const previewImage = ref<string | null>(null);
  const file = ref<File | null>(null);

  const OnFileImageChange = (event: Event) => {
    const target = event.target as HTMLInputElement;

    if (target.files === null) return null;

    const fileImage = target.files[0];

    if (fileImage && fileImage.type.startsWith("image/")) {
      const reader = new FileReader();

      reader.onload = () => {
        previewImage.value = String(reader.result);
      };

      reader.readAsDataURL(fileImage);
    }

    file.value = fileImage;
  };

  const resetOnFileImageChange = () => {
    previewImage.value = null;
    file.value = null;
  };

  return {
    previewImage,
    file,
    OnFileImageChange,
    resetOnFileImageChange,
  };
};
