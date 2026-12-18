<template>
  <v-form
    ref="form"
    :disabled="!reportFortsetzungsantragFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :items="reportFortsetzungsantragFormContext?.sbls"
          :label="t('model.stadtbezirksliste.modelName')"
          validation-attribute-key="sbl"
          :validation-attribute-map="
            ReportFortsetzungsantragDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.bez"
        />
      </v-col>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :items="reportFortsetzungsantragFormContext?.bezs"
          :label="t('model.stadtbezirk.modelName')"
          validation-attribute-key="bez"
          :validation-attribute-map="
            ReportFortsetzungsantragDTOPropertyValidationAttributesMap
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
        <v-checkbox
          v-model="modelValue.parameters!.fag"
          false-value="0"
          item-value="fag"
          :label="t('domain.report.fortsetzungsAntrag.fag')"
          true-value="1"
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <v-checkbox
          v-model="modelValue.parameters!.ofPro"
          false-value="0"
          item-value="ofPro"
          :label="t('domain.report.fortsetzungsAntrag.ofPro')"
          true-value="1"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12">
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
  GetReportFortsetzungsantragRequest,
  ListennameStadtbezirkslisteFormContextDTO,
  ReportFortsetzungsantragFormContext,
  StadtbezirkFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ReportFormat,
  ReportFortsetzungsantragDTOPropertyValidationAttributesMap,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import { getEnumOptions, reportFormatList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<Partial<GetReportFortsetzungsantragRequest>>({
  required: true,
});

defineProps<{
  reportFortsetzungsantragFormContext?: DeepReadonly<ReportFortsetzungsantragFormContext>;
}>();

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

function getStadtbezirkslisteTitle(
  item: ListennameStadtbezirkslisteFormContextDTO
) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
}
function getStadtbezirkTitle(item: StadtbezirkFormContextDTO) {
  return item ? `${item.stadtbezirk} (${item.bezeichnung})` : "";
}

const formatOptions = getEnumOptions(reportFormatList, [
  ReportFormat.PDF,
  ReportFormat.EXCEL,
]);
</script>
