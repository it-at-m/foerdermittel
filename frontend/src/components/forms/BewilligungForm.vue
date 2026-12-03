<template>
  <v-form
    ref="form"
    :readonly="displayMode === InputDisplayMode.READ"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col cols="6">
        <fm-autocomplete
          v-model="modelValue.projnr"
          :items="projektItems"
          item-title="displayName"
          item-value="projnr"
          :display-mode="displayMode"
          :label="t('model.bewilligung.projnr')"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
          validation-attribute-key="projnr"
          :additional-rules="[projektExists]"
          :disable-edit="displayMode === InputDisplayMode.EDIT"
        />
      </v-col>

      <v-col
        v-if="selectedProjekt"
        cols="6"
      >
        <v-row>
          <v-col cols="5">
            <fm-text-field
              v-model="selectedProjekt.pname"
              :label="t('model.bewilligung.pname')"
              :display-mode="InputDisplayMode.READ"
            />
          </v-col>
          <v-col cols="5">
            <fm-text-field
              v-model="selectedProjekt.pstrasse"
              :label="t('model.bewilligung.pstrasse')"
              :display-mode="InputDisplayMode.READ"
            />
          </v-col>
          <v-col cols="2">
            <fm-number-input
              v-model="selectedProjekt.fobFb"
              :label="t('model.bewilligung.fobFb')"
              :display-mode="InputDisplayMode.READ"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.antragsdatum"
          :label="t('model.bewilligung.antragsdatum')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-text-field
          v-model="modelValue.antragstyp"
          :label="t('model.bewilligung.antragstyp')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.antId"
          :label="t('model.bewilligung.antId')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.zwfkosten"
          :label="t('model.bewilligung.zwfkosten')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuZ"
          :label="t('model.bewilligung.asuZ')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuD"
          :label="t('model.bewilligung.asuD')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuK"
          :label="t('model.bewilligung.asuK')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.geskosten"
          :label="t('model.bewilligung.geskosten')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.unbeddat"
          :label="t('model.bewilligung.unbeddat')"
          :display-mode="InputDisplayMode.READ"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.afsatz"
          :label="t('model.bewilligung.afsatz')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bfsatz"
          :label="t('model.bewilligung.bfsatz')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bzwfkosten"
          :label="t('model.bewilligung.bzwfkosten')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bzuwendungZ"
          :label="t('model.bewilligung.bzuwendungZ')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bzuwendungD"
          :label="t('model.bewilligung.bzuwendungD')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bzuwendungK"
          :label="t('model.bewilligung.bzuwendungK')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.geszuwendungen"
          :label="t('model.bewilligung.geszuwendungen')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.geskonnex"
          :label="t('model.bewilligung.geskonnex')"
          :display-mode="displayMode"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-text-field
          v-model="modelValue.baktenzeichen"
          :label="t('model.bewilligung.baktenzeichen')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.bdatum"
          :label="t('model.bewilligung.bdatum')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-text-field
          v-model="modelValue.bzuwart"
          :label="t('model.bewilligung.bzuwart')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="4">
        <fm-text-field
          v-model="modelValue.krw"
          :label="t('model.bewilligung.krw')"
          :display-mode="displayMode"
        />
      </v-col>
      <v-col cols="12">
        <fm-text-area
          v-model="modelValue.notizen"
          :label="t('model.bewilligung.notizen')"
          :display-mode="displayMode"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  BewilligungCreateDTO,
  BewilligungFormContextDTO,
  BewilligungResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { BewilligungCreateDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextArea from "@/components/common/FmTextArea.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const emit = defineEmits<{
  "update:modelValue": [value: BewilligungCreateDTO | BewilligungResponseDTO];
  isValid: [value: boolean];
}>();

const { t } = useI18n();

const formRef = useTemplateRef<VForm>("form");

const { projekte, displayMode = InputDisplayMode.CREATE } = defineProps<{
  projekte: BewilligungFormContextDTO[];
  displayMode?: InputDisplayMode;
}>();

const projektItems = computed(() =>
  projekte.map((projekt) => ({
    ...projekt,
    displayName: `${projekt.projnr} (${projekt.pname}, ${projekt.pstrasse})`,
  }))
);

const selectedProjekt = computed(() =>
  projekte.find((projekt) => projekt.projnr === modelValue.value.projnr)
);

const projektExists = (projnr?: string) =>
  !projnr ||
  projekte.some((projekt) => projekt.projnr === projnr) ||
  t("model.antrag.validation.projektNotFound");

const modelValue = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

async function validate(): Promise<boolean> {
  if (!formRef.value) {
    return false;
  }

  const result = await formRef.value.validate();

  emit("isValid", result.valid);

  return result.valid;
}

function onValidityChanged() {
  void validate();
}

defineExpose({
  validate,
});
</script>
