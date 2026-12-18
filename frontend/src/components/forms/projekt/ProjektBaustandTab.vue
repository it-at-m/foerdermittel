<template>
  <v-row>
    <v-col
      cols="12"
      md="6"
    >
      <fm-autocomplete
        v-model="modelValue.bauleitung"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getBauleitungTitle"
        item-value="bauleitung"
        :items="projektFormContext.baus"
        :label="t('model.projekt.bauleitung')"
        validation-attribute-key="bauleitung"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="12"
      md="6"
    >
      <fm-text-field
        v-model="modelValue.bauleitungkontakt"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.bauleitungkontakt')"
        validation-attribute-key="bauleitungkontakt"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
  </v-row>
  <v-row>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.bauvergabe1"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.bauvergabe1')"
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.baubeginn"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.baubeginn')"
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.baumitteilung"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.baumitteilung')"
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.bauende"
        :additional-rules="bauendeAdditionalRules"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.bauende')"
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-select
        v-model="modelValue.baubeendet"
        :additional-rules="baubeendetAdditionalRules"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :items="enumToList('baubeendet', Baubeendet)"
        :label="t('model.projekt.baubeendet')"
      />
    </v-col>
  </v-row>
  <v-row>
    <v-col
      cols="6"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.psbaubuch"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.psbaubuch')"
        validation-attribute-key="psbaubuch"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="6"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.psbaunr"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.psbaunr')"
        validation-attribute-key="psbaunr"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.psbauref"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :items="enumToList('psbauref', Psbauref)"
        :label="t('model.projekt.psbauref')"
      />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type {
  BauleitungFormContextDTO,
  ProjektFormContext,
  ProjektResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { InputDisplayMode } from "@/types/InputDisplayMode";
import type { DeepReadonly } from "vue";

import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify/framework";

import {
  Baubeendet,
  ProjektCreateDTOPropertyValidationAttributesMap,
  Psbauref,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmSelect from "@/components/common/FmSelect.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { enumToList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const rules = useRules();

const modelValue = defineModel<Partial<ProjektResponseDTO>>({ required: true });
defineProps<{
  projektFormContext: DeepReadonly<ProjektFormContext>;
  displayMode: InputDisplayMode;
}>();

function getBauleitungTitle(item: BauleitungFormContextDTO) {
  return item ? `${item.bauleitung ?? ""} (${item.bezeichnung})` : "";
}

const bauendeAdditionalRules = computed(() => {
  const baubeendet = modelValue.value.baubeendet;
  const rule = baubeendet != null && rules.required();
  return rule ? [rule] : [];
});

const baubeendetAdditionalRules = computed(() => {
  const bauende = modelValue.value.bauende;
  const rule = bauende != null && rules.required();
  return rule ? [rule] : [];
});
</script>
