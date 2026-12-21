<template>
  <v-card
    :loading="loading"
    :title="title"
  >
    <template #text>
      <slot>
        {{ text }}
      </slot>
    </template>
    <template #actions>
      <v-spacer />

      <v-btn
        :class="{ 'mr-4': !hideConfirm }"
        :disabled="loading"
        :text="
          cancelText
            ? cancelText
            : hideConfirm
              ? t('common.action.close')
              : t('common.action.cancel')
        "
        @click="cancel"
      />
      <v-btn
        v-if="!hideConfirm"
        :append-icon="confirmIcon"
        color="accent"
        :disabled="loading || disableConfirm"
        :text="confirmText ?? t('common.action.save')"
        variant="flat"
        @click="confirm"
      />
    </template>
  </v-card>
</template>

<script setup lang="ts">
import { mdiContentSave } from "@mdi/js";
import { useI18n } from "vue-i18n";

const { t } = useI18n();

const {
  loading = false,
  disableConfirm = false,
  confirmIcon = mdiContentSave,
  hideConfirm = false,
} = defineProps<{
  title: string;
  text?: string;
  confirmText?: string;
  confirmIcon?: string;
  cancelText?: string;
  loading?: boolean;
  disableConfirm?: boolean;
  hideConfirm?: boolean;
}>();

const emit = defineEmits<{
  confirm: [];
  cancel: [];
}>();

const confirm = () => emit("confirm");
const cancel = () => emit("cancel");
</script>
