<!-- <template>
  <div class="flex justify-center px-4 py-12 min-h-screen">
    <div class="p-8 rounded-2xl max-w-md bg-(--dark-theme-primary-bg) w-full">
      <div class="flex flex-col">
        <slot></slot>
      </div>
    </div>
  </div>
</template> -->

<template>
  <div
    class="min-h-[100svh] flex flex-col justify-center items-center bg-(--dark-theme-primary) w-full max-w-2xl"
  >
    <div
      class="w-full max-w-2xl mx-auto bg-(--dark-theme-primary-bg) rounded-2xl p-8"
    >
      <slot />
    </div>
  </div>
</template>
