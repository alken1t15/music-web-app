import * as yup from "yup";
import countries from "../data/countries.json";

const registerSchema = yup.object({
  email: yup
    .string()
    .trim()
    .required("Поле email обязательно")
    .email("Некорректный email"),
  password: yup
    .string()
    .required("Поле пароль обязательно")
    .min(6, "Минимум 6 символа")
    .matches(/[A-Z]/, "Пароль должен содержать хотя бы одну заглавную букву")
    .matches(/\d/, "Пароль должен содержать хотя бы одну цифру"),
  username: yup.string().trim().required("Поле имя обязательно"),
  birthdate: yup
    .date()
    .typeError("Некорректная дата")
    .min(new Date(1900, 0, 1), "Дата должна быть не раньше 1900 года")
    .required("Поле день рождения обязательно"),
  country: yup
    .string()
    .oneOf(
      countries.map((c) => c.name),
      "Выберите корректную страну из списка",
    )
    .required("Выберите страну из списка"),
});

export default registerSchema;
