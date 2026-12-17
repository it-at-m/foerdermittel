<template>
  <v-row>
    <v-col
      cols="12"
      md="6"
    >
      <fm-autocomplete
        v-model="modelValue.bauleitung"
        :items="projektFormContext.baus"
        item-value="bauleitung"
        :item-title="getBauleitungTitle"
        :label="t('model.projekt.bauleitung')"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        :display-mode="displayMode"
        validation-attribute-key="bauleitung"
        density="comfortable"
        clearable
      />
    </v-col>
    <v-col
      cols="12"
      md="6"
    >
      <fm-text-field
        v-model="modelValue.bauleitungkontakt"
        :display-mode="displayMode"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        validation-attribute-key="bauleitungkontakt"
        :label="t('model.projekt.bauleitungkontakt')"
        density="comfortable"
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
        :display-mode="displayMode"
        :label="t('model.projekt.bauvergabe1')"
        density="comfortable"
        clearable
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.baubeginn"
        :display-mode="displayMode"
        :label="t('model.projekt.baubeginn')"
        density="comfortable"
        clearable
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.baumitteilung"
        :display-mode="displayMode"
        :label="t('model.projekt.baumitteilung')"
        density="comfortable"
        clearable
      />
    </v-col>
    <v-col
      cols="6"
      md="2"
    >
      <fm-date-input
        v-model="modelValue.bauende"
        :display-mode="displayMode"
        :label="t('model.projekt.bauende')"
        :additional-rules="bauendeAdditionalRules"
        density="comfortable"
        clearable
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-select
        v-model="modelValue.baubeendet"
        :display-mode="displayMode"
        :items="enumToList('baubeendet', Baubeendet)"
        :label="t('model.projekt.baubeendet')"
        :additional-rules="baubeendetAdditionalRules"
        density="comfortable"
        clearable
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
        :display-mode="displayMode"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        validation-attribute-key="psbaubuch"
        :label="t('model.projekt.psbaubuch')"
        density="comfortable"
      />
    </v-col>
    <v-col
      cols="6"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.psbaunr"
        :display-mode="displayMode"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        validation-attribute-key="psbaunr"
        :label="t('model.projekt.psbaunr')"
        density="comfortable"
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.psbauref"
        :items="enumToList('psbauref', Psbauref)"
        :label="t('model.projekt.psbauref')"
        :display-mode="displayMode"
        density="comfortable"
        clearable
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

// TODO KLÄREN WARUM AUTOCOMPLETE UND SELECT AUF EMPTY STRING MAPPT BEIM CLEAREN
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
