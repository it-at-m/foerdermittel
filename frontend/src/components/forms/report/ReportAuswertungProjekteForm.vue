<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungProjektFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row align="center">
      <v-col
        cols="12"
        md="2"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahr"
          clearable
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.jahr')"
          validation-attribute-key="jahr"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-spacer />

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.offen"
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungProjekt.offen')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.kauf"
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungProjekt.kauf')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.relevant"
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungProjekt.relevant')"
          true-value="1"
        />
      </v-col>
    </v-row>

    <v-row>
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
          :items="props.reportAuswertungProjektFormContext?.sbls ?? []"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="sbl"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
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
          :items="props.reportAuswertungProjektFormContext?.bezs ?? []"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="bez"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.sbl"
        />
      </v-col>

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
          :items="props.reportAuswertungProjektFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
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
          :items="props.reportAuswertungProjektFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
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
          :items="props.reportAuswertungProjektFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sgt"
          clearable
          density="comfortable"
          :item-title="getSiedlungsgebietTitle"
          item-value="siedlungsgebiet"
          :items="props.reportAuswertungProjektFormContext?.sgts ?? []"
          :label="t('domain.report.common.sgt')"
          validation-attribute-key="sgt"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bpg"
          clearable
          density="comfortable"
          :item-title="getBauprogrammTitle"
          item-value="bauprogramm"
          :items="props.reportAuswertungProjektFormContext?.bpgs ?? []"
          :label="t('domain.report.common.bpg')"
          validation-attribute-key="bpg"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krisofp"
          clearable
          density="comfortable"
          :items="krisofpList"
          :label="t('domain.report.common.krisofp')"
          validation-attribute-key="krisofp"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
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
          v-model="modelValue.parameters!.pname"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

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
            ReportAuswertungProjekteDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-select
          v-model="modelValue.parameters!.type"
          density="comfortable"
          :items="formatOptions"
          :label="t('domain.report.common.reportFormat')"
        />
      </v-col>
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
  BauprogrammFormContextDTO,
  FoerderbereichFormContextDTO,
  GetReportAuswertungProjektRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ReportAuswertungProjektFormContext,
  SiedlungsgebietFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungProjekteDTOPropertyValidationAttributesMap,
  ReportAuswertungProjekteSort,
  ReportFormat,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import {
  enumToList,
  getEnumOptions,
  krisofpList,
  reportFormatList,
} from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<GetReportAuswertungProjektRequest>>({
  required: true,
});

const props = defineProps<{
  reportAuswertungProjektFormContext?: DeepReadonly<ReportAuswertungProjektFormContext>;
}>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

const formRef = useTemplateRef<VForm>("form");

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

async function validate() {
  if (formRef.value) {
    await formRef.value.validate();
  }
}

defineExpose({
  validate,
});

function getFoerderbereichTitle(item: FoerderbereichFormContextDTO) {
  return item ? `${item.fb} (${item.bezeichnung})` : "";
}

/**
 * Stadtbezirksliste.
 */
function getStadtbezirkslisteTitle(
  item: ListennameStadtbezirkslisteFormContextDTO
) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
}

function getStadtbezirkTitle(item: StadtbezirkFormContextDTO) {
  return item ? `${item.stadtbezirk} (${item.bezeichnung})` : "";
}

function getUnterabschnittTitle(item: UnterabschnittFormContextDTO) {
  return item ? `${item.ua} (${item.bezeichnung})` : "";
}

function getKurzbezeichnungTitle(item: KurzbezeichnungFormContextDTO) {
  return item ? `${item.kurzbez ?? ""} (${item.bezeichnung})` : "";
}

function getSiedlungsgebietTitle(item: SiedlungsgebietFormContextDTO) {
  return item ? `${item.siedlungsgebiet ?? ""} (${item.bezeichnung})` : "";
}

function getBauprogrammTitle(item: BauprogrammFormContextDTO) {
  return item ? `${item.bauprogramm} (${item.bezeichnung})` : "";
}

const sortOptions = enumToList(
  "reportAuswertungProjekteSort",
  ReportAuswertungProjekteSort
);

const formatOptions = getEnumOptions(reportFormatList, [
  ReportFormat.PDF,
  ReportFormat.EXCEL,
]);
</script>
