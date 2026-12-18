<template>
  <v-form
    ref="form"
    :disabled="!reportProjektuebersichtMsFormContext"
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
          :label="t('domain.report.projektUebersichtMs.jahr')"
          validation-attribute-key="jahr"
          :validation-attribute-map="
            ReportProjektuebersichtMsDTOPropertyValidationAttributesMap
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
          :label="t('domain.report.projektUebersichtMs.offen')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.vn"
          density="compact"
          :label="t('domain.report.projektUebersichtMs.vn')"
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
          :items="reportProjektuebersichtMsFormContext?.stadtbezirkslisten"
          :label="t('domain.report.projektUebersichtMs.sbl')"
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
          :items="reportProjektuebersichtMsFormContext?.stadtbezirke"
          :label="t('domain.report.projektUebersichtMs.bez')"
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
          :items="reportProjektuebersichtMsFormContext?.foerderbereiche"
          :label="t('domain.report.projektUebersichtMs.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportProjektuebersichtMsDTOPropertyValidationAttributesMap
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
          :items="reportProjektuebersichtMsFormContext?.unterabschnitte"
          :label="t('domain.report.projektUebersichtMs.ua')"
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
          :items="reportProjektuebersichtMsFormContext?.kurzbezeichnungen"
          :label="t('domain.report.projektUebersichtMs.kurz')"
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
          :label="t('domain.report.projektUebersichtMs.krisofp')"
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
          :items="reportProjektuebersichtMsFormContext?.siedlungsgebiete"
          :label="t('domain.report.projektUebersichtMs.sgt')"
          validation-attribute-key="sgt"
          :validation-attribute-map="
            ReportProjektuebersichtMsDTOPropertyValidationAttributesMap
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
          :items="reportProjektuebersichtMsFormContext?.bauprogramme"
          :label="t('domain.report.projektUebersichtMs.bpg')"
          validation-attribute-key="bpg"
          :validation-attribute-map="
            ReportProjektuebersichtMsDTOPropertyValidationAttributesMap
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
          :additional-rules="[rules.required()]"
          density="comfortable"
          :items="formatOptions"
          :label="t('domain.report.common.reportFormat')"
          required
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-select
          v-model="modelValue.parameters!.sort"
          :additional-rules="[rules.required()]"
          density="comfortable"
          :items="sortOptions"
          :label="t('domain.report.common.reportSort')"
          required
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  BauprogrammFormContextDTO,
  FoerderbereichFormContextDTO,
  GetReportProjektuebersichtMsRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ReportProjektuebersichtMsFormContext,
  SiedlungsgebietFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ReportFormat,
  ReportProjektuebersichtMsDTOPropertyValidationAttributesMap,
  ReportProjektuebersichtMsSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import {
  enumToList,
  getEnumOptions,
  krisofpList,
  reportFormatList,
} from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<Partial<GetReportProjektuebersichtMsRequest>>({
  required: true,
});

defineProps<{
  reportProjektuebersichtMsFormContext?: DeepReadonly<ReportProjektuebersichtMsFormContext>;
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

function getSiedlungsgebietTitle(item: SiedlungsgebietFormContextDTO) {
  return item ? `${item.siedlungsgebiet} (${item.bezeichnung})` : "";
}

function getBauprogrammTitle(item: BauprogrammFormContextDTO) {
  return item ? `${item.bauprogramm} (${item.bezeichnung})` : "";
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
  "reportProjektuebersichtMsSort",
  ReportProjektuebersichtMsSort
);

const formatOptions = getEnumOptions(reportFormatList, [
  ReportFormat.PDF,
  ReportFormat.EXCEL,
]);
</script>
