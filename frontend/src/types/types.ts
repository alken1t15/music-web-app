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
