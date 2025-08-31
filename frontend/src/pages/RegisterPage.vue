<script setup lang="ts">
import { RouterLink } from "vue-router";

import AuthLayout from "../layouts/AuthLayout.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import { useRouter } from "vue-router";
import { useRegisterStore } from "../stores/RegisterStore";
import { countries } from "../data/countries";
import * as yup from "yup";
import { useForm, useField } from "vee-validate";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";

const router = useRouter();
const registerStore = useRegisterStore();

const currentDate = new Date().toISOString().split("T")[0];

const schema = yup.object({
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
    .max(
      new Date(Date.now() - 13 * 365 * 24 * 60 * 60 * 1000),
      "Вам должно быть не менее 13 лет"
    )
    .required("Поле день рождения обязательно"),
  country: yup
    .string()
    .oneOf(countries, "Выберите корректную страну из списка")
    .required("Выберите страну из списка"),
});

const { handleSubmit, meta } = useForm({
  validationSchema: schema,
});

// Поля
const { value: email, errorMessage: emailError } = useField("email");
const { value: password, errorMessage: passwordError } = useField("password");
const { value: username, errorMessage: usernameError } = useField("username");
const { value: birthdate, errorMessage: birthdateError } =
  useField("birthdate");
const { value: country, errorMessage: countryError } = useField(
  "country",
  undefined,
  {
    initialValue: "",
  }
);

const onSubmit = handleSubmit(async (values) => {
  registerStore.userEmail = values.email;
  registerStore.userPassword = values.password;
  registerStore.username = values.username;
  registerStore.birthdate = values.birthdate;
  registerStore.country = values.country;

  const success = await registerStore.registerUser();

  if (success) {
    router.push("/auth/login");
  }
});
</script>

<template>
  <AuthLayout>
    <form @submit.prevent="onSubmit">
      <h2 class="text-center text-2xl font-semibold text-white mb-4">
        Создание аккаунта
      </h2>

      <div class="flex flex-col gap-2">
        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1">
              Имя пользователя:
            </label>
          </template>
          <template #input>
            <input
              type="text"
              class="w-full px-3 py-2 rounded-md bg-gray-700 border border-gray-600 focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500"
              placeholder="Имя пользователя"
              v-model="username"
            />
            <span class="error-message">{{ usernameError }}</span>
          </template>
        </BaseInputLayout>

        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1"> Email: </label>
          </template>
          <template #input>
            <input
              type="email"
              class="w-full px-3 py-2 rounded-md bg-gray-700 border border-gray-600 focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500"
              placeholder="Email"
              v-model="email"
            />
            <span class="error-message">{{ emailError }}</span>
          </template>
        </BaseInputLayout>

        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1"> Пароль: </label>
          </template>
          <template #input>
            <input
              type="password"
              class="w-full px-3 py-2 rounded-md bg-gray-700 border border-gray-600 focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500"
              placeholder="Пароль"
              v-model="password"
            />
            <span class="error-message">{{ passwordError }}</span>
          </template>
        </BaseInputLayout>

        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1">
              Дата рождения:
            </label>
          </template>
          <template #input>
            <input
              type="date"
              class="w-full px-3 py-2 rounded-md bg-gray-700 border border-gray-600 focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500"
              placeholder="Дата рождения: ММ.ДД.ГГ"
              v-model="birthdate"
              min="1900-01-01"
              :max="currentDate"
            />
            <span class="error-message">{{ birthdateError }}</span>
          </template>
        </BaseInputLayout>

        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1"
              >Выберите страну:
            </label>
          </template>
          <template #input>
            <select
              class="w-full p-2 border border-gray-300 rounded-lg focus:border-blue-500 focus:ring-2 focus:ring-blue-500 outline-none appearance-none bg-gray-700 text-white scrollbar-custom"
              v-model="country"
            >
              <option value="">Выберите страну</option>
              <option
                v-for="country in countries"
                :key="country"
                :value="country"
              >
                {{ country }}
              </option>
            </select>
            <span class="error-message">{{ countryError }}</span>
          </template>
        </BaseInputLayout>

        <span class="error-message" v-if="registerStore.serverErrors">
          {{ registerStore.serverErrors }}
        </span>

        <ButtonBaseLayout
          type="submit"
          aria-label="Создание аккаунта"
          class="font-medium w-full mt-4 disabled:bg-gray-600 disabled:opacity-60 disabled:cursor-not-allowed"
          :disabled="!meta.valid"
        >
          Создать аккаунт
        </ButtonBaseLayout>
      </div>
    </form>

    <div class="text-center text-sm text-gray-400 mt-4">
      Уже есть аккаунт?
      <router-link to="/auth/login" class="text-blue-100">Войти</router-link>
    </div>
  </AuthLayout>
</template>

<style scoped>
input[type="date"] {
  background-image: url("/icons/calendar-white.svg");
  background-repeat: no-repeat;
  background-position: right 10px center;
  background-size: 20px;
  /* padding-right: 40px; */
}

input[type="date"]::-webkit-calendar-picker-indicator {
  opacity: 0;
  cursor: pointer;
}

input[type="date"]::-moz-calendar-picker-indicator {
  opacity: 0;
}

.error-message {
  color: crimson;
  font-size: 14px;
}
</style>
