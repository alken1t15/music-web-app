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
    console.log("isAxiosError: ", error);

    if (!error.response) {
      return {
        status: 0,
        message: error.message || "Ошибка сети",
      };
    }

    const { data, status } = error.response as {
      data: BackendDataErrorResponse;
      status: number;
    };

    if (status === 400 && Array.isArray(data.violations)) {
      return {
        message: `${data.violations[0].fieldName} ${data.violations[0].message}`,
        status: 400,
        violations: mapViolations(data.violations),
      };
    } else if (status === 401) {
      return {
        message: data.error ?? "",
        status,
      };
    } else if (status === 403) {
      return {
        message: data.error ?? "",
        status,
      };
    } else if (status === 404) {
      return {
        message: data.error ?? "Not Found",
        status,
      };
    } else if (status === 409) {
      return {
        message: (error.response?.data as string) ?? "Conflict",
        status,
      };
    }

    return {
      message: data.error ?? "Ошибка сервера",
      status,
    };

    // data.violations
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
