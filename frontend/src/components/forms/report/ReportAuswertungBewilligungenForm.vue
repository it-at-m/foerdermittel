<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungBewilligungenFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row align="center">
      <v-col
        cols="12"
        md="2"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrVon"
          :additional-rules="jahrVonAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.jahrVon')"
          validation-attribute-key="jahrVon"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="2"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrBis"
          :additional-rules="jahrBisAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.jahrBis')"
          validation-attribute-key="jahrBis"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="1"
      >
        <fm-text-field
          v-model="monat"
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungBewilligungen.monat')"
          validation-attribute-key="monat"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="2"
      >
        <fm-date-input
          v-model="modelValue.parameters!.bdatum"
          clearable
          density="comfortable"
          :label="t('domain.report.auswertungBewilligungen.datum')"
          validation-attribute-key="bdatum"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          density="comfortable"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :items="reportAuswertungBewilligungenFormContext?.sbls ?? []"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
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
          density="comfortable"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :items="reportAuswertungBewilligungenFormContext?.bezs ?? []"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="stadtbezirk"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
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
          density="comfortable"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportAuswertungBewilligungenFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.ua"
          density="comfortable"
          :item-title="getUnterabschnittTitle"
          item-value="ua"
          :items="reportAuswertungBewilligungenFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.kurz"
          density="comfortable"
          :item-title="getKurzbezeichnungTitle"
          item-value="kurzbez"
          :items="reportAuswertungBewilligungenFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          density="comfortable"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportAuswertungBewilligungenFormContext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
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
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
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
          v-model="modelValue.parameters!.erfolgt"
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungBewilligungen.erfolgt')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.fag"
          density="compact"
          false-value="0"
          :label="t('domain.report.common.fag')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.notizen"
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungBewilligungen.notizen')"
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
          v-model="modelValue.parameters!.krisofp"
          clearable
          density="comfortable"
          :items="krisofpList"
          :label="t('model.projekt.krisofp')"
          validation-attribute-key="krisofp"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bzuwart"
          clearable
          density="comfortable"
          :items="bzuwartList"
          :label="t('domain.report.auswertungBewilligungen.bzuwart')"
          validation-attribute-key="bzuwart"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sgt"
          density="comfortable"
          :item-title="getSiedlungsgebietTitle"
          item-value="siedlungsgebiet"
          :items="reportAuswertungBewilligungenFormContext?.sgts ?? []"
          :label="t('domain.report.common.sgt')"
          validation-attribute-key="siedlungsgebiet"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bpg"
          density="comfortable"
          :item-title="getBauprogrammTitle"
          item-value="bauprogramm"
          :items="reportAuswertungBewilligungenFormContext?.bpgs ?? []"
          :label="t('domain.report.common.bpg')"
          validation-attribute-key="bauprogramm"
          :validation-attribute-map="
            ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap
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
          :items="reportFormatList"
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
          :items="filteredSortOptions"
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
  GetReportAuswertungBewilligungenRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ProjektBasicFormContextDTO,
  ReportAuswertungBewilligungenFormContext,
  SiedlungsgebietFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify/framework";

import {
  ReportAuswertungBewilligungenDTOPropertyValidationAttributesMap,
  ReportAuswertungBewilligungenSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import {
  bzuwartList,
  enumToList,
  krisofpList,
  reportFormatList,
} from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<
  Partial<GetReportAuswertungBewilligungenRequest>
>({
  required: true,
});

const { reportAuswertungBewilligungenFormContext } = defineProps<{
  reportAuswertungBewilligungenFormContext?: DeepReadonly<ReportAuswertungBewilligungenFormContext>;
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

function getProjektTitle(item: ProjektBasicFormContextDTO) {
  return item ? `${item.projnr} (${item.pname}, ${item.pstrasse})` : "";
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

const filteredSortOptions = computed(() => {
  if (modelValue.value.parameters?.type === "PDF") {
    return sortOptions.slice(0, 2);
  }

  return sortOptions;
});

watch(
  () => modelValue.value.parameters?.type,
  (type) => {
    const parameters = modelValue.value.parameters;

    if (type === "PDF" && parameters) {
      parameters.sort = "FOERDERBEREICH_PROJEKTNUMMER_BEWILLIGTAM";
    }
  }
);

const sortOptions = enumToList(
  "reportAuswertungBewilligungenSort",
  ReportAuswertungBewilligungenSort
);

const monat = computed<string | undefined>({
  get: () => modelValue.value.parameters?.monat,

  set: (value) => {
    const parameters = modelValue.value.parameters;

    if (!parameters) {
      return;
    }

    if (!value?.trim()) {
      delete parameters.monat;
      return;
    }

    parameters.monat = value;
  },
});

const jahrVonAdditionalRules = computed(() => {
  const jahrBis = modelValue.value.parameters?.jahrBis;
  const rule = jahrBis != null && rules["max"]?.(jahrBis, false);
  return rule ? [rule] : [];
});

const jahrBisAdditionalRules = computed(() => {
  const jahrVon = modelValue.value.parameters?.jahrVon;
  const rule = jahrVon != null && rules["min"]?.(jahrVon, false);
  return rule ? [rule] : [];
});
</script>
