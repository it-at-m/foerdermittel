<template>
  <v-form
    ref="form"
    :disabled="!reportEuinformationenFormContext"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-number-input
          v-model="modelValue.parameters!.jahrVon"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportEuinformationDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="jahrVon"
          :additional-rules="jahrVonAdditionalRules"
          :label="t('domain.report.euinformation.jahrVon')"
          density="comfortable"
          control-variant="hidden"
          clearable
        />
      </v-col>
      <v-col md="6">
        <fm-number-input
          v-model="modelValue.parameters!.jahrBis"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportEuinformationDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="jahrBis"
          :additional-rules="jahrBisAdditionalRules"
          :label="t('domain.report.euinformation.jahrBis')"
          density="comfortable"
          control-variant="hidden"
          clearable
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-autocomplete
          v-model="modelValue.parameters!.publikation"
          :items="reportEuinformationenFormContext?.publikationen"
          :item-title="getPublikationTitle"
          item-value="kurzform"
          :validation-attribute-map="
            ReportEuinformationDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="publikation"
          :label="t('domain.report.euinformation.publikation')"
          density="comfortable"
          clearable
        />
      </v-col>

      <v-col md="6">
        <fm-autocomplete
          v-model="modelValue.parameters!.referatId"
          :items="referatOptions"
          :validation-attribute-map="
            ReportEuinformationDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="referatId"
          :label="t('domain.report.euinformation.referat')"
          density="comfortable"
          clearable
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <fm-text-field
          v-model="modelValue.parameters!.inhalt"
          :display-mode="InputDisplayMode.EDIT"
          :validation-attribute-map="
            ReportEuinformationDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="inhalt"
          :label="t('domain.report.euinformation.inhalt')"
          density="comfortable"
          clearable
        />
      </v-col>

      <v-col md="6">
        <fm-select
          v-model="modelValue.parameters!.sort"
          :items="sortOptions"
          :label="t('domain.report.common.reportSort')"
          density="comfortable"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  GetReportEuinformationenRequest,
  PublikationFormContextDTO,
  ReportEuinformationFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ReportEuinformationDTOPropertyValidationAttributesMap,
  ReportEuinformationSort,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { enumToList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<Partial<GetReportEuinformationenRequest>>({
  required: true,
});

const { reportEuinformationenFormContext } = defineProps<{
  reportEuinformationenFormContext?: DeepReadonly<ReportEuinformationFormContext>;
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

function getPublikationTitle(item: PublikationFormContextDTO) {
  return item ? `${item.kurzform} (${item.bezeichnung})` : "";
}
const referatOptions = [
  {
    title: t("domain.report.euinformation.referatEnum.alleReferate"),
    value: "20",
  },
  {
    title: t("domain.report.euinformation.referatEnum.raw"),
    value: "1",
  },
  {
    title: t("domain.report.euinformation.referatEnum.rbs"),
    value: "2",
  },
  {
    title: t("domain.report.euinformation.referatEnum.sozrefR5"),
    value: "3",
  },
  {
    title: t("domain.report.euinformation.referatEnum.rgu11"),
    value: "4",
  },
  {
    title: t("domain.report.euinformation.referatEnum.rguCs"),
    value: "5",
  },
  {
    title: t("domain.report.euinformation.referatEnum.krh"),
    value: "6",
  },
  {
    title: t("domain.report.euinformation.referatEnum.awb"),
    value: "7",
  },
  {
    title: t("domain.report.euinformation.referatEnum.swm"),
    value: "8",
  },
  {
    title: t("domain.report.euinformation.referatEnum.kulturref"),
    value: "9",
  },
  {
    title: t("domain.report.euinformation.referatEnum.bauref"),
    value: "10",
  },
  {
    title: t("domain.report.euinformation.referatEnum.planref"),
    value: "11",
  },
  {
    title: t("domain.report.euinformation.referatEnum.direktorium"),
    value: "12",
  },
  {
    title: t("domain.report.euinformation.referatEnum.por"),
    value: "13",
  },
  {
    title: t("domain.report.euinformation.referatEnum.kvr"),
    value: "14",
  },
  {
    title: t("domain.report.euinformation.referatEnum.komref"),
    value: "15",
  },
  {
    title: t("domain.report.euinformation.referatEnum.mse"),
    value: "16",
  },
  {
    title: t("domain.report.euinformation.referatEnum.stk"),
    value: "17",
  },
];

const sortOptions = enumToList(
  "reportEuinformationSort",
  ReportEuinformationSort
);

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
