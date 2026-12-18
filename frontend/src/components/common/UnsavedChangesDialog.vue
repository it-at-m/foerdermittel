<template>
  <v-dialog
    :max-width="DialogWidth.SMALL"
    :model-value="showDialog"
  >
    <confirm-card
      :cancel-text="t('common.action.discardChanges')"
      :confirm-icon="mdiPencil"
      :confirm-text="t('common.action.continueEditing')"
      :loading="loading"
      :text="t('component.unsavedChangesDialog.text')"
      :title="t('component.unsavedChangesDialog.title')"
      @cancel="emit('cancel')"
      @confirm="emit('confirm')"
    />
  </v-dialog>
</template>

<script setup lang="ts">
import { mdiPencil } from "@mdi/js";
import { useI18n } from "vue-i18n";

import ConfirmCard from "@/components/common/ConfirmCard.vue";
import { DialogWidth } from "@/types/DialogWidth";

const { t } = useI18n();

const showDialog = defineModel<boolean>();

const { loading = false } = defineProps<{
  loading?: boolean;
}>();

const emit = defineEmits<{
  cancel: [];
  confirm: [];
}>();
</script>
