<script setup>
import { RouterLink, useRouter } from "vue-router";
import { useLoginStore } from "../stores/LoginStore";

import AuthLayout from "../layouts/AuthLayout.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import { watch } from "vue";

import { useForm, useField } from "vee-validate";
import * as yup from "yup";

const loginStore = useLoginStore();

const router = useRouter();

const schema = yup.object({
  email: yup
    .string()
    .trim()
    .required("Поле email обязательно")
    .email("Некорректный email"),
  password: yup.string().required("Поле password обязательно"),
});

const { handleSubmit, meta } = useForm({
  validationSchema: schema,
});

const { value: email, errorMessage: emailError } = useField("email");
const { value: password, errorMessage: passwordError } = useField("password");

const onSubmit = handleSubmit(async (values) => {
  loginStore.userEmail = values.email;
  loginStore.userPassword = values.password;

  const success = await loginStore.loginUser();

  if (success) {
    router.push("/");
  }
});

watch([email,password], () => {
  loginStore.serverErrors = '';
})
</script>

<template>
  <AuthLayout>
    <form @submit.prevent="onSubmit">
      <h2 class="text-center text-2xl font-semibold text-white mb-4">Войти</h2>

      <div class="flex flex-col gap-2">
        <BaseInputLayout>
          <template #label>
            <label class="text-left text-sm font-medium mb-1"> Email: </label>
          </template>
          <template #input>
            <input
              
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
      </div>

      <span class="error-message" v-if="loginStore.serverErrors">
        {{ loginStore.serverErrors }}
      </span>

      <!-- <button
        type="submit"
        aria-label="Создание аккаунта"
        class="bg-(--dark-theme-color-fifth) transition-colors duration-400 easy-out hover:bg-blue-600 text-white p-2 rounded-lg cursor-pointer font-medium w-full mt-4 disabled:bg-gray-600 disabled:opacity-60"
        :disabled="!meta.valid"
      >
        Войти
      </button> -->

      <ButtonBaseLayout
          type="submit"
          aria-label="Авторизация аккаунта"
          class="font-medium w-full mt-4 disabled:bg-gray-600 disabled:opacity-60 disabled:cursor-not-allowed"
          :disabled="!meta.valid"
        >
         Войти
        </ButtonBaseLayout>
    </form>

    <div class="text-center text-sm text-gray-400 mt-4">
      Нет аккаунта?
      <RouterLink to="/auth/register" class="text-blue-100"
        >Зарегистрироваться</RouterLink
      >
    </div>
  </AuthLayout>
</template>

<style scoped>
.error-message {
  color: crimson;
  font-size: 14px;
}
</style>
