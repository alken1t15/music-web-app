<script setup lang="ts">
import AnimatedPlaceholder from "./AnimatedPlaceholder.vue";
</script>

<template>
  <section
    class="playerbar rounded-sm bg-(--dark-theme-color-third) text-white p-4 min-w-0"
    aria-label="Audio player bar loading"
  >
    <div
      class="grid grid-cols-[2fr_3fr_2fr] max-md:flex max-md:flex-row max-md:gap-2"
    >
      <!-- Скелетон для трека -->
      <div class="flex items-center gap-3 min-w-0 max-md:flex-1">
        <!-- Обложка -->
        <AnimatedPlaceholder 
          width="48px" 
          height="48px" 
          borderRadius="6px" 
        />

        <!-- Информация о треке -->
        <div class="text-sm min-w-0 flex-1 space-y-2">
          <AnimatedPlaceholder 
            width="70%" 
            height="16px" 
            borderRadius="4px" 
          />
          <AnimatedPlaceholder 
            width="50%" 
            height="14px" 
            borderRadius="4px" 
          />
        </div>
      </div>

      <!-- Скелетон для управления -->
      <div
        class="flex flex-col self-center justify-self-center flex-1 md:min-w-[250px] max-w-xl max-md:flex-0 max-md:w-full"
      >
        <!-- Кнопки управления -->
        <div class="flex items-center justify-center gap-4 mb-2 max-md:mb-0">
          <!-- Лайк -->
          <AnimatedPlaceholder 
            width="16px" 
            height="16px" 
            borderRadius="4px" 
          />
          
          <!-- Предыдущий трек -->
          <AnimatedPlaceholder 
            width="24px" 
            height="24px" 
            borderRadius="4px" 
            class="max-md:hidden"
          />
          
          <!-- Play/Pause -->
          <AnimatedPlaceholder 
            width="32px" 
            height="32px" 
            borderRadius="50%" 
          />
          
          <!-- Следующий трек -->
          <AnimatedPlaceholder 
            width="24px" 
            height="24px" 
            borderRadius="4px" 
            class="max-md:hidden"
          />
          
          <!-- Повтор -->
          <AnimatedPlaceholder 
            width="24px" 
            height="24px" 
            borderRadius="4px" 
            class="max-md:hidden"
          />
        </div>

        <!-- Прогресс-бар -->
        <div class="flex items-center gap-3 px-2 w-[400px] max-md:hidden">
          <AnimatedPlaceholder 
            width="40px" 
            height="12px" 
            borderRadius="4px"
          />
          <AnimatedPlaceholder 
            width="100%" 
            height="8px" 
            borderRadius="4px"
          />
          <AnimatedPlaceholder 
            width="40px" 
            height="12px" 
            borderRadius="4px"
          />
        </div>
      </div>

      <!-- Скелетон громкости -->
      <div class="flex items-center justify-end gap-2 max-md:hidden">
        <AnimatedPlaceholder 
          width="16px" 
          height="16px" 
          borderRadius="4px"
        />
        <AnimatedPlaceholder 
          width="120px" 
          height="8px" 
          borderRadius="4px"
        />
      </div>
    </div>
  </section>
</template>
