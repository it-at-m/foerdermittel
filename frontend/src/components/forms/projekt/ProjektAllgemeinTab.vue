<template>
  <v-row>
    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        v-if="projnr"
        density="comfortable"
        disable-edit
        :display-mode="InputDisplayMode.READ"
        :label="t('model.projekt.projnr')"
        :model-value="projnr"
        readonly
        rows="1"
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.uasUa"
        density="comfortable"
        disable-edit
        :display-mode="displayMode"
        :item-title="getUnterabschnittTitle"
        item-value="ua"
        :items="projektFormContext.uas"
        :label="t('model.projekt.uasUa')"
        validation-attribute-key="uasUa"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        density="comfortable"
        disable-edit
        :display-mode="displayMode"
        :label="t('model.projekt.jahr')"
        :model-value="modelValue.jahr?.toString()"
        validation-attribute-key="jahr"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @blur="formatJahr"
        @update:model-value="updateNumberField('jahr', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        density="comfortable"
        disable-edit
        :display-mode="displayMode"
        :label="t('model.projekt.lfdnr1')"
        :model-value="modelValue.lfdnr1?.toString()"
        validation-attribute-key="lfdnr1"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @blur="formatLfdnr1"
        @update:model-value="updateNumberField('lfdnr1', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        density="comfortable"
        disable-edit
        :display-mode="displayMode"
        :label="t('model.projekt.lfdnr2')"
        :model-value="modelValue.lfdnr2?.toString()"
        validation-attribute-key="lfdnr2"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @blur="formatLfdnr2"
        @update:model-value="updateNumberField('lfdnr2', $event)"
      />
    </v-col>
  </v-row>
  <v-row>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        clearable
        density="comfortable"
        :item-title="getFoerderbereichTitle"
        item-value="fb"
        :items="projektFormContext.fbs"
        :label="t('model.projekt.fobFb')"
        :model-value="modelValue.fobFb"
        validation-attribute-key="fobFb"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="updateNumberField('fobFb', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.kurKurzbez"
        clearable
        density="comfortable"
        :item-title="getKurzbezeichnungTitle"
        item-value="kurzbez"
        :items="projektFormContext.kurzs"
        :label="t('model.projekt.kurKurzbez')"
        validation-attribute-key="kurKurzbez"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="12"
      md="2"
    >
      <fm-checkbox
        v-model="modelValue.refinanzierbar"
        :display-mode="displayMode"
        :label="t('model.projekt.refinanzierbar')"
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-checkbox
        v-model="modelValue.kauf"
        :display-mode="displayMode"
        :label="t('model.projekt.kauf')"
      />
    </v-col>
  </v-row>

  <!-- Projektinformationen -->
  <v-row>
    <v-col
      cols="12"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.pstrasse"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.pstrasse')"
        validation-attribute-key="pstrasse"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.pname"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.pname')"
        validation-attribute-key="pname"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-text-field
        v-model="modelValue.projart"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.projart')"
        validation-attribute-key="projart"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
  </v-row>
  <v-row>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        clearable
        density="comfortable"
        :item-title="getStadtbezirkTitle"
        item-value="stadtbezirk"
        :items="projektFormContext.bezs"
        :label="t('model.projekt.bezStadtbezirk')"
        :model-value="modelValue.bezStadtbezirk"
        validation-attribute-key="bezStadtbezirk"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="updateNumberField('bezStadtbezirk', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        clearable
        density="comfortable"
        :item-title="getBauprogrammTitle"
        item-value="bauprogramm"
        :items="projektFormContext.bpgs"
        :label="t('model.projekt.bpgBauprogramm')"
        :model-value="modelValue.bpgBauprogramm"
        validation-attribute-key="bpgBauprogramm"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="updateNumberField('bpgBauprogramm', $event)"
      />
    </v-col>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        clearable
        density="comfortable"
        :item-title="getSiedlungsgebietTitle"
        item-value="siedlungsgebiet"
        :items="projektFormContext.sgts"
        :label="t('model.projekt.sgtSiedlungsgebiet')"
        :model-value="modelValue.sgtSiedlungsgebiet"
        validation-attribute-key="sgtSiedlungsgebiet"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="updateNumberField('sgtSiedlungsgebiet', $event)"
      />
    </v-col>
  </v-row>

  <v-row>
    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.krisofp"
        clearable
        density="comfortable"
        :items="krisofpList"
        :label="t('model.projekt.krisofp')"
        validation-attribute-key="krisofp"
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
        v-model="modelValue.krnKrhname"
        clearable
        density="comfortable"
        :item-title="getKrankenhausTitle"
        item-value="krhname"
        :items="projektFormContext.krhs"
        :label="t('model.projekt.krnKrhname')"
        validation-attribute-key="krnKrhname"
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
        v-model="modelValue.krhzweck"
        clearable
        density="comfortable"
        :items="krhzweckList"
        :label="t('model.projekt.krhzweck')"
        validation-attribute-key="krhzweck"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
  </v-row>

  <v-row>
    <v-col
      cols="12"
      md="3"
    >
      <fm-number-input
        v-model="modelValue.kripplatz"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.kripplatz')"
        validation-attribute-key="kripplatz"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
      <fm-number-input
        v-model="modelValue.kigaplatz"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.kigaplatz')"
        validation-attribute-key="kigaplatz"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
      <fm-number-input
        v-model="modelValue.hortplatz"
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.hortplatz')"
        validation-attribute-key="hortplatz"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
      />
    </v-col>
    <v-col
      class="d-flex"
      cols="12"
      md="9"
    >
      <fm-text-area
        v-model="modelValue.notizen"
        :display-mode="displayMode"
        :label="t('model.projekt.notizen')"
      />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type {
  BauprogrammFormContextDTO,
  FoerderbereichFormContextDTO,
  KrankenhausFormContextDTO,
  KurzbezeichnungFormContextDTO,
  ProjektFormContext,
  ProjektResponseDTO,
  SiedlungsgebietFormContextDTO,
  StadtbezirkFormContextDTO,
  UnterabschnittFormContextDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";

import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";

import { ProjektCreateDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmCheckbox from "@/components/common/FmCheckbox.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextArea from "@/components/common/FmTextArea.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { krhzweckList, krisofpList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<ProjektResponseDTO>>({
  required: true,
});

const { projektFormContext, displayMode = InputDisplayMode.CREATE } =
  defineProps<{
    projektFormContext: DeepReadonly<ProjektFormContext>;
    displayMode?: InputDisplayMode;
  }>();

const projnr = computed(() => {
  const ua = modelValue.value.uasUa ?? "";
  const jahr = modelValue.value.jahr;
  const lfdnr1 = modelValue.value.lfdnr1;
  const lfdnr2 = modelValue.value.lfdnr2;

  if (
    !ua ||
    jahr === undefined ||
    lfdnr1 === undefined ||
    lfdnr2 === undefined
  ) {
    return "";
  }

  return [
    ua,
    String(jahr).slice(-2).padStart(2, "0"),
    String(lfdnr1),
    String(lfdnr2).padStart(2, "0"),
  ].join("");
});

watch(
  projnr,
  (newProjnr) => {
    if (displayMode === InputDisplayMode.CREATE) {
      modelValue.value.projnr = newProjnr;
    }
  },
  { immediate: true }
);

function updateNumberField(
  field:
    | "jahr"
    | "lfdnr1"
    | "lfdnr2"
    | "fobFb"
    | "bezStadtbezirk"
    | "sgtSiedlungsgebiet"
    | "bpgBauprogramm",
  value: string | number | null | undefined
) {
  const normalizedValue = String(value ?? "").trim();
  const numericValue = Number(normalizedValue);

  modelValue.value[field] =
    normalizedValue === "" || !Number.isFinite(numericValue)
      ? undefined
      : numericValue;
}

function formatJahr() {
  const value = String(modelValue.value.jahr ?? "").trim();
  if (!value) return;
  modelValue.value.jahr = Number(value.slice(-2));
}

function formatLfdnr1() {
  const value = String(modelValue.value.lfdnr1 ?? "").trim();
  if (!value) return;

  modelValue.value.lfdnr1 = Number(value.slice(-1));
}

function formatLfdnr2() {
  const value = String(modelValue.value.lfdnr2 ?? "").trim();
  if (!value) return;
  modelValue.value.lfdnr2 = Number(value.slice(-2));
}

function getFoerderbereichTitle(item: FoerderbereichFormContextDTO) {
  return item ? `${item.fb ?? ""} (${item.bezeichnung})` : "";
}

function getStadtbezirkTitle(item: StadtbezirkFormContextDTO) {
  return item ? `${item.stadtbezirk ?? ""} (${item.bezeichnung})` : "";
}

function getUnterabschnittTitle(item: UnterabschnittFormContextDTO) {
  return item ? `${item.ua} (${item.bezeichnung})` : "";
}

function getKurzbezeichnungTitle(item: KurzbezeichnungFormContextDTO) {
  return item ? `${item.kurzbez ?? ""} (${item.bezeichnung})` : "";
}

function getSiedlungsgebietTitle(item: SiedlungsgebietFormContextDTO) {
  return item ? `${item.siedlungsgebiet ?? ""} (${item.bezeichnung})` : "";
}

function getBauprogrammTitle(item: BauprogrammFormContextDTO) {
  return item ? `${item.bauprogramm ?? ""} (${item.bezeichnung})` : "";
}

function getKrankenhausTitle(item: KrankenhausFormContextDTO) {
  return item ? `${item.krhname} (${item.bezeichnung})` : "";
}
</script>
