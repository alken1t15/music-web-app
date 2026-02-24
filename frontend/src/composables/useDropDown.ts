import { ref } from "vue";

export const useDropDown = () => {
  const isDropDownOpen = ref(false);

  const toggleDropDown = () => {
    isDropDownOpen.value = !isDropDownOpen.value;
  };
  const openDropDown = () => {
    isDropDownOpen.value = true;
  };

  const closeDropDown = () => {
    isDropDownOpen.value = false;
  };

  return {
    isDropDownOpen,
    openDropDown,
    closeDropDown,
    toggleDropDown,
  };
};
