import { isAxiosError } from "axios";

type Violation = {
  fieldName: string;
  message: string;
};

type BackendDataErrorResponse = {
  error?: string;
  violations?: Violation[];
};

type ResponseApiError = {
  message: string;
  status: number;
  violations?: Record<string, string>;
};

const mapViolations = (violations: Violation[]): Record<string, string> => {
  return violations.reduce((acc, v): Record<string, string> => {
    acc[v.fieldName] = v.message;
    return acc;
  }, {});
};

const getErrorMessage = (error: unknown): ResponseApiError => {
  if (isAxiosError(error)) {
    if (!error.response) {
      return {
        status: 0,
        message: error.message || "Ошибка сети",
      };
    }

    const { data, status } = error.response as {
      data: BackendDataErrorResponse | string | null;
      status: number;
    };

    const body = typeof data === "object" ? data : null;
    if (Array.isArray(body?.violations) && body.violations.length > 0) {
      return {
        message: body.violations[0].message,
        status,
        violations: mapViolations(body.violations),
      };
    }

    return {
      message: (typeof data === "string" ? data : body?.error) || "Ошибка запроса",
      status,
    };
  } else if (error instanceof Error) {
    return {
      message: error.message,
      status: 0,
    };
  } else if (error && typeof error === "object" && "message" in error) {
    return {
      message: String((error as { message: unknown }).message),
      status: 0,
    };
  } else if (typeof error === "string") {
    return {
      message: error,
      status: 0,
    };
  }

  return {
    message: "Произошла непредвиденная ошибка",
    status: 0,
  };
};

export default getErrorMessage;
