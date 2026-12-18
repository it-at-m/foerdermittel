<template>
  <v-sheet>
    <v-tabs
      v-model="tab"
      grow
    >
      <v-tab
        v-for="item in tabs"
        :key="item.value"
        :value="item.value"
        :class="{ 'text-error': getTabValidity(item.value) === false }"
      >
        {{ t(item.title) }}
      </v-tab>
    </v-tabs>

    <v-divider />

    <!-- Eager windows keep fields on unvisited tabs registered with their forms. -->
    <v-tabs-window v-model="tab">
      <v-tabs-window-item
        v-for="item in tabs"
        :key="item.value"
        :value="item.value"
        eager
      >
        <v-sheet class="pt-6">
          <v-form
            :ref="(instance) => setFormRef(item.value, instance)"
            :readonly="displayMode === InputDisplayMode.READ"
            @update:model-value="formValidity[item.value] = $event"
          >
            <component
              :is="item.component"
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
import type { ComponentPublicInstance, DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, reactive, ref, shallowRef, watch } from "vue";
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

const tabs = computed(() => [
  {
    value: ProjektTab.ALLGEMEIN,
    title: t("component.projektForm.tabs.allgemein"),
    component: ProjektAllgemeinTab,
  },
  {
    value: ProjektTab.BAUSTAND,
    title: t("component.projektForm.tabs.baustand"),
    component: ProjektBaustandTab,
  },
]);

const tab = ref<ProjektTab>(ProjektTab.ALLGEMEIN);
const formRefs = {
  [ProjektTab.ALLGEMEIN]: shallowRef<VForm | null>(null),
  [ProjektTab.BAUSTAND]: shallowRef<VForm | null>(null),
};
const formValidity = reactive<Record<ProjektTab, boolean | null>>({
  [ProjektTab.ALLGEMEIN]: null,
  [ProjektTab.BAUSTAND]: null,
});

function setFormRef(
  tab: ProjektTab,
  instance: Element | ComponentPublicInstance | null
) {
  formRefs[tab].value = instance as VForm | null;
}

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
