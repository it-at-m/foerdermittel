<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungArchivFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :items="reportAuswertungArchivFormContext?.bezs ?? []"
          :label="t('domain.report.auswertungArchiv.bez')"
          validation-attribute-key="stadtbezirk"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          clearable
          density="comfortable"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportAuswertungArchivFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.ua"
          clearable
          density="comfortable"
          :item-title="getUnterabschnittTitle"
          item-value="ua"
          :items="reportAuswertungArchivFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.kurz"
          clearable
          density="comfortable"
          :item-title="getKurzbezeichnungTitle"
          item-value="kurzbez"
          :items="reportAuswertungArchivFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          clearable
          density="comfortable"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportAuswertungArchivFormContext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pstrasse"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krisofp"
          clearable
          density="comfortable"
          :items="krisofpList"
          :label="t('domain.report.common.krisofp')"
          validation-attribute-key="krisofp"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="4"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.film"
          clearable
          density="compact"
          :label="t('domain.report.auswertungArchiv.film')"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.filmohne"
          clearable
          density="compact"
          :label="t('domain.report.auswertungArchiv.filmohne')"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.offen"
          clearable
          density="compact"
          :label="t('domain.report.auswertungArchiv.offen')"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-date-input
          v-model="modelValue.parameters!.planab"
          clearable
          density="comfortable"
          :label="t('domain.report.auswertungArchiv.planab')"
          validation-attribute-key="planab"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <fm-date-input
          v-model="modelValue.parameters!.spseit"
          clearable
          density="comfortable"
          :label="t('domain.report.auswertungArchiv.spseit')"
          validation-attribute-key="spseit"
          :validation-attribute-map="
            ReportAuswertungArchivDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row align="center">
      <v-col
        cols="12"
        md="4"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.op"
          clearable
          density="compact"
          :label="t('domain.report.auswertungArchiv.op')"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.mp"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungArchiv.mp')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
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
  GetReportAuswertungArchivRequest,
  KurzbezeichnungFormContextDTO,
  ProjektBasicFormContextDTO,
  ReportAuswertungArchivFormContext,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungArchivDTOPropertyValidationAttributesMap,
  ReportAuswertungArchivSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { enumToList, krisofpList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<GetReportAuswertungArchivRequest>>({
  required: true,
});

const { reportAuswertungArchivFormContext } = defineProps<{
  reportAuswertungArchivFormContext?: DeepReadonly<ReportAuswertungArchivFormContext>;
}>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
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

function getProjektTitle(item: ProjektBasicFormContextDTO) {
  return item ? `${item.projnr} (${item.pname}, ${item.pstrasse})` : "";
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
  "reportAuswertungArchivSort",
  ReportAuswertungArchivSort
);
</script>
