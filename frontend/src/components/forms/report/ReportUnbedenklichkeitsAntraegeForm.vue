<template>
  <v-form
    ref="form"
    :disabled="!reportauswertungantraegeformcontext"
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
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.jahrVon')"
          validation-attribute-key="jahrVon"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.jahrBis')"
          validation-attribute-key="jahrBis"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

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
          :items="reportauswertungantraegeformcontext?.sbls"
          :label="t('domain.report.common.sbl')"
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          :items="reportauswertungantraegeformcontext?.bezs"
          :label="t('domain.report.common.bez')"
          validation-attribute-key="stadtbezirk"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          clearable
          density="comfortable"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :items="reportauswertungantraegeformcontext?.fbs"
          :label="t('domain.report.common.fb')"
          validation-attribute-key="fb"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          :items="reportauswertungantraegeformcontext?.uas"
          :label="t('domain.report.common.ua')"
          validation-attribute-key="ua"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          :items="reportauswertungantraegeformcontext?.kurzs"
          :label="t('domain.report.common.kurz')"
          validation-attribute-key="kurz"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          clearable
          density="comfortable"
          :item-title="getProjektTitle"
          item-value="projnr"
          :items="reportauswertungantraegeformcontext?.projs"
          :label="t('model.projekt.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          clearable
          density="comfortable"
          :display-mode="InputDisplayMode.EDIT"
          :label="t('domain.report.common.pstrasse')"
          validation-attribute-key="pstrasse"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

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
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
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
          v-model="modelValue.parameters!.notiz"
          density="compact"
          :label="t('domain.report.unbedenklichkeitsAntraege.notiz')"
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
          v-model="modelValue.parameters!.frist"
          density="compact"
          :label="t('domain.report.unbedenklichkeitsAntraege.frist')"
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.unbed"
          density="compact"
          :label="t('domain.report.unbedenklichkeitsAntraege.unbed')"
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
          :label="t('domain.report.common.krisofp')"
          validation-attribute-key="krisofp"
          :validation-attribute-map="
            ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  FoerderbereichFormContextDTO,
  GetReportUnbedenklichkeitsAntraegeRequest,
  KurzbezeichnungFormContextDTO,
  ListennameStadtbezirkslisteFormContextDTO,
  ProjektBasicFormContextDTO,
  ReportUnbedenklichkeitsAntraegeFormContext,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import { ReportUnbedenklichkeitsAntraegeDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { krisofpList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<
  Partial<GetReportUnbedenklichkeitsAntraegeRequest>
>({
  required: true,
});

const { reportauswertungantraegeformcontext } = defineProps<{
  reportauswertungantraegeformcontext?: DeepReadonly<ReportUnbedenklichkeitsAntraegeFormContext>;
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
