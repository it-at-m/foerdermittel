<template>
  <v-form
    ref="form"
    :disabled="!reportBewilligungAuszahlungVergleichFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row align="center">
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrVon"
          :additional-rules="jahrVonAdditionalRules"
          clearable
          control-variant="hidden"
          density="comfortable"
          :label="t('domain.report.bewilligungAuszahlungVergleich.jahrVon')"
          validation-attribute-key="jahrVon"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrBis"
          :additional-rules="jahrBisAdditionalRules"
          clearable
          control-variant="hidden"
          density="comfortable"
          :label="t('domain.report.common.jahrBis')"
          validation-attribute-key="jahrBis"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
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
          item-value="monat"
          :label="t('domain.report.common.monat')"
          validation-attribute-key="monat"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-date-input
          v-model="modelValue.parameters!.bdatum"
          clearable
          density="comfortable"
          :label="t('domain.report.bewilligungAuszahlungVergleich.datum')"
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
          :items="reportBewilligungAuszahlungVergleichFormContext?.sbls"
          :label="t('domain.report.common.sbl')"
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
          :items="reportBewilligungAuszahlungVergleichFormContext?.bezs"
          :label="t('domain.report.common.bez')"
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
          :items="reportBewilligungAuszahlungVergleichFormContext?.fbs"
          :label="t('domain.report.common.fb')"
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
          :items="reportBewilligungAuszahlungVergleichFormContext?.uas"
          :label="t('domain.report.common.ua')"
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
          :items="reportBewilligungAuszahlungVergleichFormContext?.kurzs"
          :label="t('domain.report.common.kurz')"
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
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col
        cols="12"
        md="4"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          clearable
          density="comfortable"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportBewilligungAuszahlungVergleichFormContext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="4"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pstrasse"
          clearable
          density="comfortable"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          clearable
          density="comfortable"
          :label="t('domain.report.common.pname')"
          validation-attribute-key="pname"
          :validation-attribute-map="
            ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap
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
          density="compact"
          :label="t('domain.report.common.offen')"
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.geschlossen"
          density="compact"
          :label="t('domain.report.bewilligungAuszahlungVergleich.geschlossen')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.erfolgt"
          density="compact"
          :label="t('domain.report.bewilligungAuszahlungVergleich.erfolgt')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.bewillOffen"
          density="compact"
          :label="t('domain.report.bewilligungAuszahlungVergleich.bewillOffen')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.fag"
          density="compact"
          :label="t('domain.report.common.fag')"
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
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  FoerderbereichFormContextDTO,
  GetReportBewilligungAuszahlungVergleichRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ProjektBasicFormContextDTO,
  ReportBewilligungAuszahlungVergleichFormContext,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ReportBewilligungAuszahlungVergleichDTOPropertyValidationAttributesMap,
  ReportFormat,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import {
  getEnumOptions,
  krisofpList,
  reportFormatList,
} from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<
  Partial<GetReportBewilligungAuszahlungVergleichRequest>
>({
  required: true,
});

defineProps<{
  reportBewilligungAuszahlungVergleichFormContext?: DeepReadonly<ReportBewilligungAuszahlungVergleichFormContext>;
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

const formatOptions = getEnumOptions(reportFormatList, [
  ReportFormat.PDF,
  ReportFormat.EXCEL,
]);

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
