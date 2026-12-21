<template>
  <v-expansion-panels
    v-if="$slots['form']"
    elevation="0"
    static
    @update:model-value="checkOpened"
  >
    <v-expansion-panel
      class="border rounded-lg"
      :collapse-icon="mdiMagnify"
      :expand-icon="mdiMagnify"
    >
      <template #title>
        <div class="d-flex align-center justify-start w-100 mr-2">
          <span class="pr-5">{{ t("component.filterPanel.title") }}</span>

          <v-btn
            v-if="isFilterActive"
            :prepend-icon="mdiClose"
            size="small"
            :text="t('component.filterPanel.reset')"
            variant="tonal"
            @click.stop="resetFilter"
          />
        </div>
      </template>
      <v-expansion-panel-text>
        <slot
          :filter="filterFormValue"
          name="form"
          :update-validity="updateFormValidity"
        />

        <div class="d-flex justify-end mt-4">
          <v-btn
            class="mr-3"
            :disabled="loading || !isFilterActive"
            :text="t('component.filterPanel.reset')"
            @click="resetFilter"
          />
          <v-btn
            color="accent"
            :disabled="!formValid"
            :loading="loading"
            :text="t('component.filterPanel.showResults')"
            variant="flat"
            @click="applyFilter"
          />
        </div>
      </v-expansion-panel-text>
    </v-expansion-panel>
  </v-expansion-panels>
</template>

<script setup lang="ts">
import { mdiClose, mdiMagnify } from "@mdi/js";
import { nextTick } from "vue";
import { useI18n } from "vue-i18n";

import { useFilter } from "@/composables/useFilter";

const { filterDefault, loading = false } = defineProps<{
  filterDefault?: Record<string, unknown>;
  loading?: boolean;
}>();

const { t } = useI18n();

const {
  formValid,
  updateFormValidity,
  filterFormValue,
  appliedFilter,
  search,
  isFilterActive,
  applyFilter,
  resetFilter,
  syncForm,
} = useFilter(filterDefault);

async function checkOpened(panelValue: unknown) {
  if (panelValue === 0) {
    await nextTick(); // wait until expansion panel is opened before syncing the state
    syncForm();
  }
}

defineExpose({
  appliedFilter,
  search,
});
</script>
