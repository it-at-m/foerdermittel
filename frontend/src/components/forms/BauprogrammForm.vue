<template>
  <v-form
    ref="form"
    :readonly="displayMode === InputDisplayMode.READ"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bauprogramm"
          :additional-rules="[
            rules['unique']!(
              bauprogrammFormContext.bauprogramme,
              currentBauprogramm
            ),
          ]"
          disable-edit
          :display-mode="displayMode"
          :label="t('model.bauprogramm.bauprogramm')"
          validation-attribute-key="bauprogramm"
          :validation-attribute-map="
            BauprogrammCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="9">
        <fm-text-field
          v-model="modelValue.bezeichnung"
          :display-mode="displayMode"
          :label="t('model.bauprogramm.bezeichnung')"
          validation-attribute-key="bezeichnung"
          :validation-attribute-map="
            BauprogrammCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  BauprogrammFormContext,
  BauprogrammResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { ref, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import { BauprogrammCreateDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const { t } = useI18n();

const modelValue = defineModel<Partial<BauprogrammResponseDTO>>({
  required: true,
});

// Reactivity is intentionally dropped here to maintain the initial state when form gets mounted.
const currentBauprogramm = ref(modelValue.value.bauprogramm);

const { bauprogrammFormContext, displayMode = InputDisplayMode.CREATE } =
  defineProps<{
    bauprogrammFormContext: DeepReadonly<BauprogrammFormContext>;
    displayMode?: InputDisplayMode;
  }>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

const rules = useRules();

const formRef = useTemplateRef<VForm>("form");
async function validate() {
  if (formRef.value) {
    await formRef.value.validate();
  }
}
defineExpose({
  validate,
});
</script>
