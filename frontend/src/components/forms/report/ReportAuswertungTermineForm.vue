<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungTermineFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row align="center">
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahr"
          clearable
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungTermine.jahr')"
          validation-attribute-key="jahr"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.monat"
          clearable
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.monat')"
          validation-attribute-key="monat"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :items="reportAuswertungTermineFormContext?.sbls ?? []"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="sbl"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.bez"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :items="reportAuswertungTermineFormContext?.bezs ?? []"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="bez"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.sbl"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          clearable
          density="comfortable"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportAuswertungTermineFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.ua"
          clearable
          density="comfortable"
          :item-title="getUnterabschnittTitle"
          item-value="ua"
          :items="reportAuswertungTermineFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.kurz"
          clearable
          density="comfortable"
          :item-title="getKurzbezeichnungTitle"
          item-value="kurzbez"
          :items="reportAuswertungTermineFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pstrasse"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportAuswertungTermineDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.zukunft"
          density="compact"
          :label="t('domain.report.auswertungTermine.zukunft')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.ueb"
          density="compact"
          :label="t('domain.report.auswertungTermine.ueb')"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-select
          v-model="modelValue.parameters!.sort"
          density="comfortable"
          :items="sortOptions"
          :label="t('domain.report.common.reportSort')"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  FoerderbereichFormContextDTO,
  GetReportAuswertungTermineRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ReportAuswertungTermineFormContext,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungTermineDTOPropertyValidationAttributesMap,
  ReportAuswertungTermineSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { enumToList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<GetReportAuswertungTermineRequest>>({
  required: true,
});

const { reportAuswertungTermineFormContext } = defineProps<{
  reportAuswertungTermineFormContext?: DeepReadonly<ReportAuswertungTermineFormContext>;
}>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

function getStadtbezirkslisteTitle(
  item: ListennameStadtbezirkslisteFormContextDTO
) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
}

function getStadtbezirkTitle(item: StadtbezirkFormContextDTO) {
  return item ? `${item.stadtbezirk} (${item.bezeichnung})` : "";
}

function getFoerderbereichTitle(item: FoerderbereichFormContextDTO) {
  return item ? `${item.fb} (${item.bezeichnung})` : "";
}

function getUnterabschnittTitle(item: UnterabschnittFormContextDTO) {
  return item ? `${item.ua} (${item.bezeichnung})` : "";
}

function getKurzbezeichnungTitle(item: KurzbezeichnungFormContextDTO) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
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

const sortOptions = enumToList(
  "reportAuswertungTermineSort",
  ReportAuswertungTermineSort
);
</script>
