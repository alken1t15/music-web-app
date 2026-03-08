<script setup>
import { RouterLink, useRouter } from "vue-router";
import TitleBase from "../components/TitleBase.vue";
import { useLoginStore } from "../stores/LoginStore";
import { useUserStore } from "../stores/UserStore";

import AuthLayout from "../layouts/AuthLayout.vue";
import BaseInputLayout from "../layouts/InputBaseLayout.vue";
import ButtonBaseLayout from "../components/ButtonBase.vue";

import { useForm, useField } from "vee-validate";
import { useToast } from "../composables/useToast";
import * as yup from "yup";
import BaseInput from "../components/BaseInput.vue";
import loginSchema from "../schemas/loginSchema";
import ErrorMessage from "../components/ErrorMessage.vue";

const loginStore = useLoginStore();
const userStore = useUserStore();

const router = useRouter();

const { handleSubmit, meta } = useForm({
  validationSchema: loginSchema,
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
</script>

<template>
  <AuthLayout>
    <form @submit.prevent="onSubmit">
      <TitleBase size="h4" class="text-center text-white mb-4">Войти</TitleBase>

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
      </div>

      <ErrorMessage
        :error="loginStore.serverErrors"
        v-if="loginStore.serverErrors"
      />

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
