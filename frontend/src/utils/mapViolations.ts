import type { ValidationViolation } from "../types/types";

export const mapViolations = (violations: ValidationViolation[]) => {
  
  const errors: Record<string, string> = {};

  violations.forEach((v) => {
    errors[v.fieldName] = v.message;
  });

  return errors;
};
