<template>
  <v-form
    ref="form"
    :disabled="!reportAuswertungAbrufeFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrAbrufVon"
          :additional-rules="jahrAbrufVonAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungAbrufe.jahrAbrufVon')"
          validation-attribute-key="jahrAbrufVon"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrAbrufBis"
          :additional-rules="jahrAbrufBisAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungAbrufe.jahrAbrufBis')"
          validation-attribute-key="jahrAbrufBis"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrErhaltVon"
          :additional-rules="jahrErhaltVonAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungAbrufe.jahrErhaltVon')"
          validation-attribute-key="jahrErhaltVon"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrErhaltBis"
          :additional-rules="jahrErhaltBisAdditionalRules"
          control-variant="hidden"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.auswertungAbrufe.jahrErhaltBis')"
          validation-attribute-key="jahrErhaltBis"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :items="reportAuswertungAbrufeFormContext?.sbls ?? []"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.bez"
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          clearable
          density="comfortable"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :items="reportAuswertungAbrufeFormContext?.bezs ?? []"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="stadtbezirk"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.sbl"
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          clearable
          density="comfortable"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportAuswertungAbrufeFormContext?.fbs ?? []"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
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
          :items="reportAuswertungAbrufeFormContext?.uas ?? []"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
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
          :items="reportAuswertungAbrufeFormContext?.kurzs ?? []"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          clearable
          density="comfortable"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportAuswertungAbrufeFormContext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="5"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="5"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pstrasse"
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row align="center">
      <v-col
        cols="12"
        md="2"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.fag"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.common.fag')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.offen"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.common.offen')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.ohnebewill"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.common.ohnebewill')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.erh"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungAbrufe.erh')"
          true-value="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.nichterh"
          clearable
          density="compact"
          false-value="0"
          :label="t('domain.report.auswertungAbrufe.nichtErh')"
          true-value="1"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.ref"
          clearable
          density="comfortable"
          :item-title="getReferatTitle"
          item-value="refnr"
          :items="reportAuswertungAbrufeFormContext?.refs"
          :label="t('domain.report.common.ref')"
          validation-attribute-key="ref"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krh"
          clearable
          density="comfortable"
          :item-title="getKrankenhausTitle"
          item-value="krhname"
          :items="reportAuswertungAbrufeFormContext?.krhs"
          :label="t('domain.report.common.krh')"
          validation-attribute-key="krh"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krisofp"
          clearable
          density="comfortable"
          :items="krisofpList"
          :label="t('domain.report.common.krisofp')"
          validation-attribute-key="krisofp"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sgt"
          clearable
          density="comfortable"
          :item-title="getSiedlungsgebietTitle"
          item-value="siedlungsgebiet"
          :items="reportAuswertungAbrufeFormContext?.sgts ?? []"
          :label="t('domain.report.common.sgt')"
          validation-attribute-key="siedlungsgebiet"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="2"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bpg"
          clearable
          density="comfortable"
          :item-title="getBauprogrammTitle"
          item-value="bauprogramm"
          :items="reportAuswertungAbrufeFormContext?.bpgs ?? []"
          :label="t('domain.report.common.bpg')"
          validation-attribute-key="bauprogramm"
          :validation-attribute-map="
            ReportAuswertungAbrufeDTOPropertyValidationAttributesMap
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
  GetReportAuswertungAbrufeRequest,
  KrankenhausFormContextDTO,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ProjektBasicFormContextDTO,
  ReferatFormContextDTO,
  ReportAuswertungAbrufeFormContext,
  SiedlungsgebietFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ReportAuswertungAbrufeDTOPropertyValidationAttributesMap,
  ReportAuswertungAbrufeSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import {
  enumToList,
  krisofpList,
  reportFormatList,
} from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<Partial<GetReportAuswertungAbrufeRequest>>({
  required: true,
});

const { reportAuswertungAbrufeFormContext } = defineProps<{
  reportAuswertungAbrufeFormContext?: DeepReadonly<ReportAuswertungAbrufeFormContext>;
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

function getReferatTitle(item: ReferatFormContextDTO) {
  return item ? `${item.refnr} (${item.bezeichnung})` : "";
}

function getKrankenhausTitle(item: KrankenhausFormContextDTO) {
  return item ? `${item.krhname} (${item.bezeichnung})` : "";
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
  "reportAuswertungAbrufeSort",
  ReportAuswertungAbrufeSort
);

const filteredSortOptions = computed(() => {
  if (modelValue.value.parameters?.type === "PDF") {
    return sortOptions.slice(0, 4);
  }

  return sortOptions;
});

watch(
  () => modelValue.value.parameters?.type,
  (type) => {
    const parameters = modelValue.value.parameters;

    if (type === "PDF" && parameters) {
      parameters.sort = "FOERDERBEREICH_PROJEKTNUMMER_ADATUM";
    }
  }
);

const jahrAbrufVonAdditionalRules = computed(() => {
  const jahrBis = modelValue.value.parameters?.jahrAbrufBis;
  const rule = jahrBis != null && rules["max"]?.(jahrBis, false);
  return rule ? [rule] : [];
});

const jahrAbrufBisAdditionalRules = computed(() => {
  const jahrVon = modelValue.value.parameters?.jahrAbrufVon;
  const rule = jahrVon != null && rules["min"]?.(jahrVon, false);
  return rule ? [rule] : [];
});

const jahrErhaltVonAdditionalRules = computed(() => {
  const jahrBis = modelValue.value.parameters?.jahrErhaltBis;
  const rule = jahrBis != null && rules["max"]?.(jahrBis, false);
  return rule ? [rule] : [];
});

const jahrErhaltBisAdditionalRules = computed(() => {
  const jahrVon = modelValue.value.parameters?.jahrErhaltVon;
  const rule = jahrVon != null && rules["min"]?.(jahrVon, false);
  return rule ? [rule] : [];
});
</script>
