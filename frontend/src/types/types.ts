
export type RangeInputProps = {
  onInput?: (e: Event) => void;
  max?: string | number;
  step?: string;
  modelValue: number;
  classCustom?: string;
};

export type ValidationViolation = {
  fieldName: string;
  message: string;
};

export type ValidationErrorResponse = {
  violations: ValidationViolation[];
};

export type ButtonBaseType = "button" | "submit" | "reset";

export type ModalType =
  | "ModalCreatingPlaylist"
  | "ModalEditingPlaylist"
  | "ModalAddingTrack"
  | "ModalAddTrackToPlaylist";

export type ApiErrorResponse = {
  status: number;
  data: unknown;
};

type ErrorResponse = {
  response: ApiErrorResponse;
};

export const isApiErrorResponse = (error: unknown): error is ErrorResponse => {
  return typeof error === "object" && error !== null && "response" in error;
};

