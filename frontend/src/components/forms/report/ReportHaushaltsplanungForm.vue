<template>
  <v-form
    ref="form"
    :disabled="!reportHaushaltsplanungFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.haushaltsjahr"
          :item-title="getHaushaltsjahrTitle"
          item-value="haushaltsjahr"
          :items="haushaltsjahre"
          :label="t('model.haushaltsjahr.modelName')"
          validation-attribute-key="haushaltsjahr"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportHaushaltsplanungFormContext?.fbs"
          :label="t('model.foerderbereich.modelName')"
          validation-attribute-key="foerderbereich"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.sbl"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :items="reportHaushaltsplanungFormContext?.sbls"
          :label="t('model.stadtbezirksliste.modelName')"
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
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
          :items="reportHaushaltsplanungFormContext?.bezs"
          :label="t('model.stadtbezirk.modelName')"
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          @update:model-value="delete modelValue.parameters!.sbl"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fipo"
          :item-title="getFipoTitle"
          item-value="fipo"
          :items="gefilterteFipos"
          :label="t('domain.report.haushaltsplanung.fipo')"
          validation-attribute-key="fipo"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="6"
      >
        <v-checkbox
          v-model="modelValue.parameters!.hh"
          item-value="hh"
          :label="t('domain.report.haushaltsplanung.hh')"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12">
        <fm-select
          v-model="modelValue.parameters!.type"
          density="comfortable"
          :items="reportFormatList"
          :label="t('domain.report.common.reportFormat')"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12">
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
  FoerderbereichFormContextDTO,
  GetReportHaushaltsplanungRequest,
  HhplanFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ReportHaushaltsplanungFormContext,
  StadtbezirkFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportHaushaltsplanungDTOPropertyValidationAttributesMap,
  ReportHaushaltsplanungSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import { enumToList, reportFormatList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<GetReportHaushaltsplanungRequest>>({
  required: true,
});

const { reportHaushaltsplanungFormContext } = defineProps<{
  reportHaushaltsplanungFormContext?: DeepReadonly<ReportHaushaltsplanungFormContext>;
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

function getFoerderbereichTitle(item: FoerderbereichFormContextDTO) {
  return item ? `${item.fb} (${item.bezeichnung})` : "";
}

function getStadtbezirkslisteTitle(
  item: ListennameStadtbezirkslisteFormContextDTO
) {
  return item ? `${item.kurzbez} (${item.bezeichnung})` : "";
}
function getStadtbezirkTitle(item: StadtbezirkFormContextDTO) {
  return item ? `${item.stadtbezirk} (${item.bezeichnung})` : "";
}

function getFipoTitle(item: HhplanFormContextDTO) {
  return item ? `${item.fipo}` : "";
}
const gefilterteFipos = computed(() => {
  const fipos = reportHaushaltsplanungFormContext?.fipos ?? [];
  const haushaltsjahr = modelValue.value.parameters?.haushaltsjahr;

  const gefiltert = !haushaltsjahr
    ? fipos
    : fipos.filter((item) => item.hhjJahr.toString() === haushaltsjahr);

  return [...new Map(gefiltert.map((item) => [item.fipo, item])).values()];
});

function getHaushaltsjahrTitle(item: HhplanFormContextDTO) {
  return item ? `${item.hhjJahr}` : "";
}

const haushaltsjahre = computed(() => {
  const fipos = reportHaushaltsplanungFormContext?.fipos ?? [];

  return Array.from(
    new Map(fipos.map((item) => [item.hhjJahr, item])).values()
  );
});

const filteredSortOptions = computed(() => {
  if (modelValue.value.parameters?.type === "PDF") {
    return sortOptions.slice(3, 6);
  }

  return sortOptions;
});
watch(
  () => modelValue.value.parameters?.type,
  (type) => {
    const parameters = modelValue.value.parameters;

    if (type === "PDF" && parameters) {
      parameters.sort = "FB_PROJEKTNUMMER";
    }
  }
);

const sortOptions = enumToList(
  "reportHaushaltsplanungSort",
  ReportHaushaltsplanungSort
);
</script>
