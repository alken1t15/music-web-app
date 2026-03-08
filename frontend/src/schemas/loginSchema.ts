import * as yup from "yup";

const loginSchema = yup.object({
  email: yup
    .string()
    .trim()
    .required("Поле email обязательно")
    .email("Некорректный email"),
  password: yup.string().required("Поле password обязательно"),
});

export default loginSchema;
