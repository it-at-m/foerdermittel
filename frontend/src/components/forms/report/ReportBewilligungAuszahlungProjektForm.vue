<template>
  <v-form
    ref="form"
    :disabled="!reportBewilligungAuszahlungProjektFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col cols="12">
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportBewilligungAuszahlungProjektFormContext?.projekte"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportBewilligungAuszahlungProjektDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="12">
        <fm-text-field
          :disable-edit="true"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('model.projekt.pname')"
          :model-value="selectedProjekt?.pname ?? ''"
        />
      </v-col>
      <v-col cols="12">
        <fm-text-field
          :disable-edit="true"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('model.projekt.pstrasse')"
          :model-value="selectedProjekt?.pstrasse ?? ''"
        />
      </v-col>
      <v-col cols="12">
        <fm-checkbox
          v-model="modelValue.parameters!.erfolgt"
          :label="t('domain.report.bewilligungAuszahlungProjekt.erfolgt')"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  GetReportBewilligungAuszahlungProjektRequest,
  ProjektBasicFormContextDTO,
  ReportBewilligungAuszahlungProjektFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { ReportBewilligungAuszahlungProjektDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const { t } = useI18n();

const modelValue = defineModel<
  Partial<GetReportBewilligungAuszahlungProjektRequest>
>({
  required: true,
});

const { reportBewilligungAuszahlungProjektFormContext } = defineProps<{
  reportBewilligungAuszahlungProjektFormContext?: DeepReadonly<ReportBewilligungAuszahlungProjektFormContext>;
}>();

const selectedProjekt = computed(() =>
  reportBewilligungAuszahlungProjektFormContext?.projekte.find(
    (projekt) => projekt.projnr === modelValue.value.parameters?.projnr
  )
);

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

const formRef = useTemplateRef<VForm>("form");
async function validate() {
  if (formRef.value) {
    await formRef.value.validate();
  }
}
defineExpose({
  validate,
});

function getProjektTitle(item: ProjektBasicFormContextDTO) {
  return item ? `${item.projnr} (${item.pname}, ${item.pstrasse})` : "";
}
</script>
