<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungIstausgabenFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahr"
          clearable
          control-variant="hidden"
          density="comfortable"
          :label="t('domain.report.common.jahr')"
          validation-attribute-key="jahr"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkslisteTitle"
          item-value="stadtbezirksliste"
          :items="reportAuswertungIstausgabenFormContext?.sbls ?? []"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="stadtbezirksliste"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.bez"
        />
      </v-col>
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
          :items="reportAuswertungIstausgabenFormContext?.bezs ?? []"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="stadtbezirk"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.sbl"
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
          :items="reportAuswertungIstausgabenFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
          v-model="modelValue.parameters!.ua"
          clearable
          density="comfortable"
          :item-title="getUnterabschnittTitle"
          item-value="ua"
          :items="reportAuswertungIstausgabenFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
          :items="reportAuswertungIstausgabenFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        lg="3"
        sm="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krh"
          clearable
          density="comfortable"
          :item-title="getKrankenhausTitle"
          item-value="krhname"
          :items="reportAuswertungIstausgabenFormContext?.krhs"
          :label="t('domain.report.common.krh')"
          validation-attribute-key="krh"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
          :items="reportAuswertungIstausgabenFormContext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
            ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap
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
          v-model="modelValue.parameters!.offen"
          clearable
          density="compact"
          :label="t('domain.report.common.offen')"
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.fag"
          clearable
          density="compact"
          :label="t('domain.report.common.fag')"
        />
      </v-col>
    </v-row>

    <v-row align="center">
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
  GetReportAuswertungIstausgabenRequest,
  KrankenhausFormContextDTO,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ProjektBasicFormContextDTO,
  ReportAuswertungIstausgabenFormContext,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungIstausgabenDTOPropertyValidationAttributesMap,
  ReportAuswertungIstausgabenSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { enumToList, krisofpList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<GetReportAuswertungIstausgabenRequest>>({
  required: true,
});

const { reportAuswertungIstausgabenFormContext } = defineProps<{
  reportAuswertungIstausgabenFormContext?: DeepReadonly<ReportAuswertungIstausgabenFormContext>;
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

function getStadtbezirkslisteTitle(
  item: ListennameStadtbezirkslisteFormContextDTO
) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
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

function getKrankenhausTitle(item: KrankenhausFormContextDTO) {
  return item ? `${item.krhname} (${item.bezeichnung})` : "";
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
  "reportAuswertungIstausgabenSort",
  ReportAuswertungIstausgabenSort
);
</script>
