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
          :additional-rules="[projektExists, antragstypUnique]"
          :disable-edit="displayMode === InputDisplayMode.EDIT"
          :display-mode="displayMode"
          item-title="displayName"
          item-value="projnr"
          :items="projektItems"
          :label="t('model.antrag.projnr')"
          validation-attribute-key="projnr"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col
        v-if="selectedProjekt"
        cols="6"
      >
        <v-row>
          <v-col cols="5">
            <fm-text-field
              :display-mode="InputDisplayMode.READ"
              :label="t('model.antrag.pname')"
              :model-value="selectedProjekt.pname"
              rows="1"
            />
          </v-col>
          <v-col cols="5">
            <fm-text-field
              :display-mode="InputDisplayMode.READ"
              :label="t('model.antrag.pstrasse')"
              :model-value="selectedProjekt.pstrasse"
              rows="1"
            />
          </v-col>
          <v-col cols="2">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.antrag.fobFb')"
              :model-value="selectedProjekt.fobFb"
              rows="1"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-autocomplete
          v-model="modelValue.antragstyp"
          :additional-rules="[rules.required(), antragstypUnique]"
          :disabled="noProjekt"
          :display-mode="displayMode"
          :items="antragstypList"
          :label="t('model.antrag.antragstyp')"
          name="antragstyp"
          :required="true"
          validation-attribute-key="antragstyp"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
          @update:model-value="onAntragstypChanged"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.antragsdatum"
          :additional-rules="[antragsdatumRequired]"
          clearable
          :disabled="locked || isU"
          :display-mode="displayMode"
          :label="t('model.antrag.antragsdatum')"
          name="antragsdatum"
          :required="!isU"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.unbeddat"
          :additional-rules="[unbeddatRequired]"
          clearable
          :disabled="locked || !isU"
          :display-mode="displayMode"
          :label="t('model.antrag.unbeddat')"
          name="unbeddat"
          :required="isU"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.unbedja"
          :additional-rules="[unbedjaRequired]"
          clearable
          :disabled="locked || !isU"
          :display-mode="displayMode"
          :label="t('model.antrag.unbedja')"
          name="unbedja"
          :required="!!modelValue.unbedbis"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.unbedbis"
          clearable
          :disabled="locked || !isU"
          :display-mode="displayMode"
          :label="t('model.antrag.unbedbis')"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.geskosten"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.geskosten')"
          prefix="€"
          validation-attribute-key="geskosten"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.zwfkosten"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.zwfkosten')"
          prefix="€"
          validation-attribute-key="zwfkosten"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuZ"
          :additional-rules="[amountRequested]"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.asuZ')"
          name="asuZ"
          prefix="€"
          validation-attribute-key="asuZ"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuD"
          :additional-rules="[amountRequested]"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.asuD')"
          name="asuD"
          prefix="€"
          validation-attribute-key="asuD"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.asuK"
          :additional-rules="[amountRequested]"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.asuK')"
          name="asuK"
          prefix="€"
          validation-attribute-key="asuK"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bvorSuZ"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.bvorSuZ')"
          prefix="€"
          validation-attribute-key="bvorSuZ"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bvorSuD"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.bvorSuD')"
          prefix="€"
          validation-attribute-key="bvorSuD"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
      <v-col cols="4">
        <fm-number-input
          v-model="modelValue.bvorSuK"
          class="currency-input"
          :disabled="locked"
          :display-mode="displayMode"
          grouping
          :label="t('model.antrag.bvorSuK')"
          prefix="€"
          validation-attribute-key="bvorSuK"
          :validation-attribute-map="
            AntragCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="4">
        <fm-checkbox
          v-model="modelValue.vorzbeg"
          :disabled="locked"
          :display-mode="displayMode"
          :label="t('model.antrag.vorzbeg')"
        />
      </v-col>
      <v-col cols="4">
        <fm-date-input
          v-model="modelValue.vbdatum"
          clearable
          :disabled="locked"
          :display-mode="displayMode"
          :label="t('model.antrag.vbdatum')"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12">
        <fm-text-area
          v-model="modelValue.notizen"
          :disabled="locked"
          :display-mode="displayMode"
          :label="t('model.antrag.notizen')"
        />
      </v-col>
    </v-row>

    <v-row v-if="modelValue.anlagedatum">
      <v-col
        class="text-caption"
        cols="12"
      >
        <div>
          {{
            t("model.antrag.created", [
              formatDateTime(modelValue.anlagedatum),
              modelValue.anlagevon,
            ])
          }}
        </div>
        <div v-if="modelValue.aenderungsdatum">
          {{
            t("model.antrag.modified", [
              formatDateTime(modelValue.aenderungsdatum),
              modelValue.aenderungvon,
            ])
          }}
        </div>
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  AntragProjektFormContextDTO,
  AntragResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  AntragCreateDTOPropertyValidationAttributesMap,
  Antragstyp,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextArea from "@/components/common/FmTextArea.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { antragstypList } from "@/utils/enum-utils.ts";

const { t } = useI18n();
const rules = useRules();

const { projekte, displayMode = InputDisplayMode.CREATE } = defineProps<{
  projekte: AntragProjektFormContextDTO[];
  displayMode?: InputDisplayMode;
}>();

const modelValue = defineModel<Partial<AntragResponseDTO>>({
  required: true,
});

const projektItems = computed(() =>
  projekte.map((projekt) => ({
    ...projekt,
    displayName: `${projekt.projnr} (${projekt.pname}, ${projekt.pstrasse})`,
  }))
);

const selectedProjekt = computed(() =>
  projekte.find((projekt) => projekt.projnr === modelValue.value.projnr)
);

const noProjekt = computed(() => !modelValue.value.projnr);
const locked = computed(() => noProjekt.value || !modelValue.value.antragstyp);
const isU = computed(() => modelValue.value.antragstyp === Antragstyp.U);

// clear only on user action, so loading an existing Antrag never wipes data
function onAntragstypChanged(antragstyp?: Antragstyp) {
  if (antragstyp === Antragstyp.U) {
    modelValue.value.antragsdatum = undefined;
  } else {
    modelValue.value.unbeddat = undefined;
    modelValue.value.unbedja = undefined;
    modelValue.value.unbedbis = undefined;
  }
}

// Mirrors the backend plausibility rules in AntragDTO.java
const projektExists = (projnr?: string) =>
  !projnr ||
  projekte.some((projekt) => projekt.projnr === projnr) ||
  t("model.antrag.validation.projektNotFound");

// E and U may exist only once per Projekt; the Antrag being edited itself is no duplicate
const antragstypUnique = () => {
  const existingId =
    modelValue.value.antragstyp === Antragstyp.E
      ? selectedProjekt.value?.erstantragId
      : modelValue.value.antragstyp === Antragstyp.U
        ? selectedProjekt.value?.unbedenklichkeitsantragId
        : undefined;
  return (
    existingId === undefined ||
    String(existingId) === modelValue.value.id ||
    t("model.antrag.validation.antragstypExists")
  );
};

const antragsdatumRequired = () =>
  isU.value ||
  !!modelValue.value.antragsdatum ||
  t("model.antrag.validation.antragsdatumRequired");

const unbeddatRequired = () =>
  !isU.value ||
  !!modelValue.value.unbeddat ||
  t("model.antrag.validation.unbeddatRequired");

const amountRequested = () =>
  isU.value ||
  [modelValue.value.asuZ, modelValue.value.asuD, modelValue.value.asuK].some(
    (betrag) => (betrag ?? 0) > 0
  ) ||
  t("model.antrag.validation.amountRequired");

const unbedjaRequired = () =>
  !modelValue.value.unbedbis ||
  !!modelValue.value.unbedja ||
  t("model.antrag.validation.unbedjaRequired");

const formatDateTime = (value?: Date) => value?.toLocaleString("de-DE") ?? "";

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(value: boolean | null) {
  emit("isValid", value);
}

const formRef = useTemplateRef<VForm>("form");

// cross-field rules: re-check dependent fields (matched by their name attribute), showing errors even if untouched;
// disabled fields only get their stale errors cleared
function revalidate(...names: string[]) {
  formRef.value?.items
    .filter((item) => names.includes(String(item.id)))
    .forEach((item) =>
      item.vm.props.disabled ? item.resetValidation() : item.validate()
    );
}

// flush post: run after re-render, so the disabled state already reflects the new values
const afterRender = { flush: "post" } as const;
watch(
  () => modelValue.value.antragstyp,
  () => revalidate("antragsdatum", "unbeddat", "asuZ", "asuD", "asuK"),
  afterRender
);
watch(
  () => modelValue.value.projnr,
  () => revalidate("antragstyp"),
  afterRender
);
watch(
  () => modelValue.value.unbedbis,
  () => revalidate("unbedja"),
  afterRender
);
watch(
  () => modelValue.value.asuZ,
  () => revalidate("asuD", "asuK"),
  afterRender
);
watch(
  () => modelValue.value.asuD,
  () => revalidate("asuZ", "asuK"),
  afterRender
);
watch(
  () => modelValue.value.asuK,
  () => revalidate("asuZ", "asuD"),
  afterRender
);

async function validate(): Promise<boolean> {
  if (!formRef.value) {
    return false;
  }

  const result = await formRef.value.validate();

  emit("isValid", result.valid);

  return result.valid;
}

defineExpose({
  validate,
});
</script>

<style>
.currency-input input {
  text-align: right;
}
</style>
