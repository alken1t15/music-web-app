<script setup lang="ts">
import DropDownLayout from "../layouts/DropDownLayout.vue";
import DropDownItemLayout from "../layouts/DropDownItemLayout.vue";
import getIcon from "../utils/getIcon";

const open = defineModel<boolean>("open");
</script>

<template>
  <DropDownLayout size="sm" position="bottom" :isVisible="open as boolean">
    <template #base>
      <DropDownItemLayout>
        <div class="flex gap-3 items-center">
          <component class="w-4 h-4" :is="getIcon('pencil')">
          </component>
          <span>Редактировать</span>
        </div>
      </DropDownItemLayout>
      <DropDownItemLayout>
        <div class="flex gap-3 items-center">
          <component class="w-4 h-4" :is="getIcon('delete')"></component>
          <span>Удалить</span>
        </div>
      </DropDownItemLayout>
    </template>
  </DropDownLayout>
</template>
