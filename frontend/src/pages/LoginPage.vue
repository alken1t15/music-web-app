<script setup>
import { RouterLink, useRouter } from "vue-router";
import { useLoginStore } from "../stores/LoginStore";
import { useUserStore } from "../stores/UserStore";

import AuthLayout from "../layouts/AuthLayout.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import { watch } from "vue";

import { useForm, useField } from "vee-validate";
import { useToast } from "../composables/useToast";
import * as yup from "yup";
import BaseInput from "../components/BaseInput.vue";

const loginStore = useLoginStore();
const userStore = useUserStore();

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

const { success: showSuccess, error: errorMessage } = useToast();

const onSubmit = handleSubmit(async (values) => {
  loginStore.userEmail = values.email;
  loginStore.userPassword = values.password;

  const success = await loginStore.loginUser();

  if (success) {
    router.push("/");
    userStore.fetchCurrentUser();
    showSuccess(`Пользователь успешно авторизовался`);
  }
});

watch([email, password], () => {
  loginStore.serverErrors = "";
});
</script>

<template>
  <AuthLayout>
    <form @submit.prevent="onSubmit">
      <h2 class="text-center text-2xl font-semibold text-white mb-4">Войти</h2>

      <div class="flex flex-col gap-2">
        <BaseInput
          label="Email"
          placeholder="test123@gmail.com"
          type="email"
          :error="emailError"
          v-model="email"
          variant="form"
        />

        <BaseInput
          label="Пароль"
          placeholder="********"
          type="password"
          :error="passwordError"
          v-model="password"
          variant="form"
        />
        <!-- <BaseInputLayout>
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
        </BaseInputLayout> -->

        <!-- <BaseInputLayout>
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
        </BaseInputLayout> -->
      </div>

      <span class="error-message" v-if="loginStore.serverErrors">
        {{ loginStore.serverErrors }}
      </span>

      <ButtonBaseLayout
        type="submit"
        aria-label="Авторизация аккаунта"
        class="font-medium w-full mt-4 disabled:bg-gray-600 disabled:opacity-60 disabled:cursor-not-allowed"
        :disabled="!meta.valid"
      >
        Войти
      </ButtonBaseLayout>
    </form>

    <div class="text-center text-sm text-(--dark-theme-forth) mt-4">
      Нет аккаунта?
      <RouterLink to="/auth/register" class="text-(--dark-theme-fifth)"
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
