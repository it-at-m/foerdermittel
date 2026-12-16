<template>
  <v-sheet>
    <v-tabs v-model="tab">
      <v-tab
        :value="ProjektTab.ALLGEMEIN"
        :class="{
          'text-error': getTabValidity(ProjektTab.ALLGEMEIN) === false,
        }"
      >
        {{ t("component.projektForm.steps.allgemein") }}
      </v-tab>
      <v-tab
        :value="ProjektTab.BAUSTAND"
        :class="{ 'text-error': getTabValidity(ProjektTab.BAUSTAND) === false }"
      >
        {{ t("component.projektForm.steps.baustand") }}
      </v-tab>
    </v-tabs>
    <v-divider />

    <!-- Eager windows keep fields on unvisited tabs registered with their forms. -->
    <v-tabs-window v-model="tab">
      <v-tabs-window-item
        :value="ProjektTab.ALLGEMEIN"
        eager
      >
        <v-sheet class="pa-6">
          <v-form
            :ref="ProjektTab.ALLGEMEIN"
            :readonly="displayMode === InputDisplayMode.READ"
            @update:model-value="formValidity[ProjektTab.ALLGEMEIN] = $event"
          >
            <projekt-allgemein-tab
              v-model="modelValue"
              :display-mode="displayMode"
              :projekt-form-context="projektFormContext"
            />
          </v-form>
        </v-sheet>
      </v-tabs-window-item>
      <v-tabs-window-item
        :value="ProjektTab.BAUSTAND"
        eager
      >
        <v-sheet class="pa-6">
          <v-form
            :ref="ProjektTab.BAUSTAND"
            :readonly="displayMode === InputDisplayMode.READ"
            @update:model-value="formValidity[ProjektTab.BAUSTAND] = $event"
          >
            <projekt-baustand-tab
              v-model="modelValue"
              :display-mode="displayMode"
              :projekt-form-context="projektFormContext"
            />
          </v-form>
        </v-sheet>
      </v-tabs-window-item>
    </v-tabs-window>
  </v-sheet>
</template>

<script setup lang="ts">
import type {
  ProjektFormContext,
  ProjektResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, reactive, ref, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import ProjektAllgemeinTab from "@/components/forms/projekt/ProjektAllgemeinTab.vue";
import ProjektBaustandTab from "@/components/forms/projekt/ProjektBaustandTab.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const { t } = useI18n();
const modelValue = defineModel<Partial<ProjektResponseDTO>>({ required: true });
const { projektFormContext, displayMode = InputDisplayMode.CREATE } =
  defineProps<{
    projektFormContext: DeepReadonly<ProjektFormContext>;
    displayMode?: InputDisplayMode;
  }>();
const emit = defineEmits<{ isValid: [boolean | null] }>();

enum ProjektTab {
  ALLGEMEIN = "allgemein",
  BAUSTAND = "baustand",
}

const tab = ref<ProjektTab>(ProjektTab.ALLGEMEIN);
const formRefs = {
  [ProjektTab.ALLGEMEIN]: useTemplateRef<VForm>(ProjektTab.ALLGEMEIN),
  [ProjektTab.BAUSTAND]: useTemplateRef<VForm>(ProjektTab.BAUSTAND),
};
const formValidity = reactive<Record<ProjektTab, boolean | null>>({
  [ProjektTab.ALLGEMEIN]: null,
  [ProjektTab.BAUSTAND]: null,
});

watch(
  tab,
  (_, previousTab) => {
    void formRefs[previousTab].value?.validate();
  },
  { flush: "sync" }
);

// Vuetify does not emit a validity value for a form that has no fields.
function getTabValidity(tab: ProjektTab) {
  const form = formRefs[tab].value;
  return form && form.items.length === 0 ? true : formValidity[tab];
}

const overallValidity = computed(() => {
  const validity = Object.values(ProjektTab).map(getTabValidity);
  return validity.includes(false)
    ? false
    : validity.includes(null)
      ? null
      : true;
});

watch(overallValidity, (validity) => emit("isValid", validity), {
  immediate: true,
  flush: "post",
});

async function validate() {
  await Promise.all(
    Object.values(formRefs).map((form) => form.value?.validate())
  );
}

defineExpose({ validate });
</script>
