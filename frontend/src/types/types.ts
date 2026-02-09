
export type RangeInputProps = {
  onInput?: (e: Event) => void;
  max?: string | number;
  step?: string;
  modelValue: number;
  classCustom?: string;
};



export type ButtonBaseType = "button" | "submit" | "reset";

export type ModalType =
  | "ModalCreatingPlaylist"
  | "ModalEditingPlaylist"
  | "ModalAddingTrack"
  | "ModalAddTrackToPlaylist";



