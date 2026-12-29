import { isAxiosError } from "axios";

type Violation = {
  fieldName: string;
  message: string;
};

type BackendDataErrorResponse = {
  error?: string;
  message?: string;
  violations?: Violation[];
};

type ResponseApiError = {
  message: string;
  status: number;
  violations?: Record<string, string>;
};

const messagesByStatus: Record<number, string> = {
  400: "Проверьте введённые данные.",
  401: "Сеанс завершён. Войдите снова.",
  403: "У вас нет доступа к этому действию.",
  404: "Запрошенные данные не найдены или недоступны.",
  409: "Возник конфликт изменений. Обновите страницу и попробуйте снова.",
  413: "Файл слишком большой.",
  415: "Этот формат файла не поддерживается.",
  422: "Проверьте введённые данные.",
  429: "Слишком много запросов. Попробуйте позже.",
};

const localizedMessage = (value: unknown) =>
  typeof value === "string" && /[а-яё]/i.test(value) ? value.trim() : "";

const getErrorMessage = (error: unknown): ResponseApiError => {
  if (isAxiosError<BackendDataErrorResponse | string | null>(error)) {
    if (!error.response) {
      return {
        status: 0,
        message: error.code === "ECONNABORTED" || error.code === "ETIMEDOUT"
          ? "Сервер не ответил вовремя. Попробуйте ещё раз."
          : "Не удалось связаться с сервером. Проверьте подключение к интернету.",
      };
    }

    const { data, status } = error.response;
    const body = typeof data === "object" ? data : null;
    if (Array.isArray(body?.violations) && body.violations.length) {
      const entries = body.violations.map(({ fieldName, message }) => [
        fieldName, localizedMessage(message) || "Проверьте это поле.",
      ] as const);
      return { message: entries[0][1], status, violations: Object.fromEntries(entries) };
    }

    return {
      message: localizedMessage(typeof data === "string" ? data : body?.message)
        || localizedMessage(body?.error)
        || messagesByStatus[status]
        || (status >= 500 ? "Ошибка сервера. Попробуйте позже." : "Не удалось выполнить запрос."),
      status,
    };
  }

  const detail = error && typeof error === "object" && "message" in error ? error.message : error;
  return { message: localizedMessage(detail) || "Произошла непредвиденная ошибка.", status: 0 };
};

export default getErrorMessage;
