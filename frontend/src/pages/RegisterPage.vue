<script setup lang="ts">
import { RouterLink } from "vue-router";

import AuthLayout from "../layouts/AuthLayout.vue";
import { useRouter } from "vue-router";
import { useRegisterStore } from "../stores/RegisterStore";
import countries from "../data/countries.json";
import { useForm, useField } from "vee-validate";
import ButtonBaseLayout from "../layouts/ButtonBaseLayout.vue";
import BaseInput from "../components/BaseInput.vue";
import Autocomplete from "../components/Autocomplete.vue";
import registerSchema from "../schemas/registerSchema";
import DatePicker from "../components/DatePicker.vue";

const router = useRouter();
const registerStore = useRegisterStore();



const { handleSubmit, meta } = useForm({
  validationSchema: registerSchema,
});

// Поля
const {
  value: email,
  errorMessage: emailError,
  setTouched: setTouchedEmail,
} = useField<string>("email");
const { value: password, errorMessage: passwordError } =
  useField<string>("password");
const { value: username, errorMessage: usernameError } =
  useField<string>("username");
const { value: birthdate, errorMessage: birthdateError } =
  useField<string>("birthdate");
// const { value: country, errorMessage: countryError } = useField<string>(
//   "country",
//   undefined,
//   {
//     initialValue: "",
//   },
// );
const { value: country, errorMessage: countryError } =
  useField<string>("country");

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

      <div class="flex flex-col gap-3">
        <BaseInput
          label="Имя пользователя"
          placeholder="Имя пользователя"
          :error="usernameError"
          v-model="username"
          variant="form"
        />

        <BaseInput
          label="Email"
          placeholder="Email"
          :error="meta.touched ? emailError : ''"
          v-model="email"
          type="email"
          variant="form"
          @focus="setTouchedEmail(false)"
          @blur="setTouchedEmail(true)"
        />

        <BaseInput
          label="Пароль"
          type="password"
          placeholder="********"
          v-model="password"
          :error="passwordError"
          variant="form"
        />

        <DatePicker v-model:birthdate="birthdate" />

        <Autocomplete
          label="Выберите страну"
          v-model="country"
          :error="countryError"
          :source="countries"
        />
      </div>

      <ButtonBaseLayout
        type="submit"
        aria-label="Создание аккаунта"
        class="font-medium w-full mt-5 disabled:bg-gray-600 disabled:opacity-60 disabled:cursor-not-allowed"
        :disabled="!meta.valid"
      >
        Создать аккаунт
      </ButtonBaseLayout>
    </form>

    <div class="text-center font-medium text-sm text-(--dark-theme-forth) mt-5">
      Уже есть аккаунт?
      <router-link to="/auth/login" class="text-(--dark-theme-fifth)"
        >Войти</router-link
      >
    </div>
  </AuthLayout>
</template>

<style scoped></style>
