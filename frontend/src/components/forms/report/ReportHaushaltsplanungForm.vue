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
          :items="haushaltsjahre"
          :item-title="getHaushaltsjahrTitle"
          item-value="haushaltsjahr"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="haushaltsjahr"
          :label="t('model.haushaltsjahr.modelName')"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          :items="reportHaushaltsplanungFormContext?.fbs"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="foerderbereich"
          :label="t('model.foerderbereich.modelName')"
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
          :items="reportHaushaltsplanungFormContext?.sbls"
          :item-title="getStadtbezirkslisteTitle"
          item-value="kurzbez"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="kurzbez"
          :label="t('model.stadtbezirksliste.modelName')"
          @update:model-value="delete modelValue.parameters!.bez"
        />
      </v-col>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          :items="reportHaushaltsplanungFormContext?.bezs"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="kurzbez"
          :label="t('model.stadtbezirk.modelName')"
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
          :items="gefilterteFipos"
          :item-title="getFipoTitle"
          item-value="fipo"
          :validation-attribute-map="
            ReportHaushaltsplanungDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="fipo"
          :label="t('domain.report.haushaltsplanung.fipo')"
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
        <v-select
          v-model="modelValue.parameters!.type"
          :items="formatOptions"
          item-value="value"
          label="Format"
          variant="outlined"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12">
        <v-select
          v-model="modelValue.parameters!.sort"
          :items="filteredSortOptions"
          item-value="value"
          :label="t('common.word.sort')"
          variant="outlined"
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

import { ReportHaushaltsplanungDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";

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

const sortOptions = [
  {
    title: t("domain.report.haushaltsplanung.sortEnum.projektnummer"),
    value: "PROJEKTNUMMER",
  },
  {
    title: t("domain.report.haushaltsplanung.sortEnum.strasse"),
    value: "STRASSE",
  },
  {
    title: t("domain.report.haushaltsplanung.sortEnum.fipo"),
    value: "FIPO",
  },
  {
    title: t("domain.report.haushaltsplanung.sortEnum.fbProjektnummer"),
    value: "FB_PROJEKTNUMMER",
  },
  {
    title: t("domain.report.haushaltsplanung.sortEnum.fbStrasseProjektnummer"),
    value: "FB_STRASSE_PROJEKTNUMMER",
  },
  {
    title: t("domain.report.haushaltsplanung.sortEnum.fbFipo"),
    value: "FB_FIPO",
  },
];

const formatOptions = [
  {
    title: t("domain.report.haushaltsplanung.type.pdf"),
    value: "PDF",
  },
  {
    title: t("domain.report.haushaltsplanung.type.pdfFlat"),
    value: "PDF_FLAT",
  },
  {
    title: t("domain.report.haushaltsplanung.type.excel"),
    value: "EXCEL",
  },
];
</script>
