<template>
  <v-form
    ref="form"
    :disabled="!reportausstehendeBewilligungenFbformcontext"
    @update:model-value="onValidityChanged"
  >
    <v-row align="center">
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrVon"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="jahrVon"
          :additional-rules="jahrVonAdditionalRules"
          :label="t('domain.report.ausstehendeBewilligungenFb.jahrVon')"
          density="comfortable"
          control-variant="hidden"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrBis"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="jahrBis"
          :additional-rules="jahrBisAdditionalRules"
          :label="t('domain.report.ausstehendeBewilligungenFb.jahrBis')"
          density="comfortable"
          control-variant="hidden"
          clearable
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.bez"
          :items="reportausstehendeBewilligungenFbformcontext?.bezs ?? []"
          :item-title="getStadtbezirkTitle"
          item-value="stadtbezirk"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="stadtbezirk"
          :label="t('domain.report.ausstehendeBewilligungenFb.bez')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.fb"
          :items="reportausstehendeBewilligungenFbformcontext?.fbs ?? []"
          :item-title="getFoerderbereichTitle"
          item-value="fb"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="fb"
          :label="t('domain.report.common.fb')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.ua"
          :items="reportausstehendeBewilligungenFbformcontext?.uas ?? []"
          :item-title="getUnterabschnittTitle"
          item-value="ua"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="ua"
          :label="t('domain.report.common.ua')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.kurz"
          :items="reportausstehendeBewilligungenFbformcontext?.kurzs ?? []"
          :item-title="getKurzbezeichnungTitle"
          item-value="kurzbez"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="kurz"
          :label="t('domain.report.common.kurz')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.projnr"
          :items="reportausstehendeBewilligungenFbformcontext?.projs"
          :item-title="getProjektTitle"
          item-value="projnr"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="projnr"
          :label="t('model.projekt.projnr')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pstrasse"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="pstrasse"
          :label="t('domain.report.common.pstrasse')"
          density="comfortable"
          clearable
        />
      </v-col>

      <v-col
        cols="12"
        md="3"
      >
        <fm-text-field
          v-model="modelValue.parameters!.pname"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="pname"
          :label="t('domain.report.common.pname')"
          density="comfortable"
          clearable
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.krisofp"
          :items="reportausstehendeBewilligungenFbformcontext?.krisofps"
          :item-title="getKrisofpTitle"
          :item-value="getKrisofpValue"
          :validation-attribute-map="
            ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="krisofp"
          :label="t('domain.report.common.krisofp')"
          density="comfortable"
          clearable
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.fag"
          :label="t('domain.report.common.fag')"
          density="compact"
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.notiz"
          :label="t('domain.report.ausstehendeBewilligungenFb.notiz')"
          density="compact"
        />
      </v-col>
      <v-col
        cols="12"
        md="3"
      >
        <fm-checkbox
          v-model="modelValue.parameters!.offen"
          :label="t('domain.report.common.offen')"
          density="compact"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  FoerderbereichFormContextDTO,
  GetReportAusstehendeBewilligungenFbRequest,
  KurzbezeichnungFormContextDTO,
  ReportAusstehendeBewilligungenFbFormContext,
  ReportAusstehendeBewilligungenFbFormContextKrisofpsEnum,
  ReportAuswertungAntragFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import { ReportAusstehendeBewilligungenFbDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { getKrisofpTitle } from "@/utils/krisofpUtils";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<
  Partial<GetReportAusstehendeBewilligungenFbRequest>
>({
  required: true,
});

const { reportausstehendeBewilligungenFbformcontext } = defineProps<{
  reportausstehendeBewilligungenFbformcontext?: DeepReadonly<ReportAusstehendeBewilligungenFbFormContext>;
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

function getKrisofpValue(
  item: ReportAusstehendeBewilligungenFbFormContextKrisofpsEnum
): string {
  return item;
}

function getProjektTitle(item: ReportAuswertungAntragFormContextDTO) {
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
