<template>
  <v-row>
    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        density="comfortable"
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
        :display-mode="displayMode"
        :readonly="displayMode !== InputDisplayMode.CREATE"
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
      <fm-number-input
        :model-value="modelValue.jahr"
        :label="t('model.projekt.jahr')"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        validation-attribute-key="jahr"
        :display-mode="displayMode"
        :readonly="displayMode !== InputDisplayMode.CREATE"
        density="comfortable"
        control-variant="hidden"
        @update:model-value="updateNumberField('jahr', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-number-input
        :model-value="modelValue.lfdnr1"
        :label="t('model.projekt.lfdnr1')"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        validation-attribute-key="lfdnr1"
        :display-mode="displayMode"
        :readonly="displayMode !== InputDisplayMode.CREATE"
        control-variant="hidden"
        density="comfortable"
        @update:model-value="updateNumberField('lfdnr1', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      md="2"
    >
      <fm-text-field
        density="comfortable"
        :display-mode="displayMode"
        :label="t('model.projekt.lfdnr2')"
        :model-value="lfdnr2Input"
        :disable-edit="displayMode !== InputDisplayMode.CREATE"
        validation-attribute-key="lfdnr2"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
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
        v-model="modelValue.fobFb"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getFoerderbereichTitle"
        item-value="fb"
        :items="projektFormContext.fbs"
        :label="t('model.projekt.fobFb')"
        validation-attribute-key="fobFb"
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
        v-model="modelValue.kurKurzbez"
        clearable
        density="comfortable"
        :display-mode="displayMode"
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
        v-model="modelValue.bezStadtbezirk"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getStadtbezirkTitle"
        item-value="stadtbezirk"
        :items="projektFormContext.bezs"
        :label="t('model.projekt.bezStadtbezirk')"
        validation-attribute-key="bezStadtbezirk"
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
        v-model="modelValue.bpgBauprogramm"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getBauprogrammTitle"
        item-value="bauprogramm"
        :items="projektFormContext.bpgs"
        :label="t('model.projekt.bpgBauprogramm')"
        validation-attribute-key="bpgBauprogramm"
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
        v-model="modelValue.sgtSiedlungsgebiet"
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getSiedlungsgebietTitle"
        item-value="siedlungsgebiet"
        :items="projektFormContext.sgts"
        :label="t('model.projekt.sgtSiedlungsgebiet')"
        validation-attribute-key="sgtSiedlungsgebiet"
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
        v-model="modelValue.krisofp"
        density="comfortable"
        :display-mode="displayMode"
        :items="krisofpList"
        :label="t('model.projekt.krisofp')"
        clearable
      />
    </v-col>

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        v-model="modelValue.krnKrhname"
        :display-mode="displayMode"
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
        density="comfortable"
        :display-mode="displayMode"
        :items="krhzweckList"
        :label="t('model.projekt.krhzweck')"
        clearable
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
      cols="12"
      md="9"
      class="d-flex"
    >
      <fm-text-area
        v-model="modelValue.notizen"
        :display-mode="displayMode"
        :label="t('model.projekt.notizen')"
        :variant="displayMode === InputDisplayMode.READ ? 'plain' : 'outlined'"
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

import { computed, ref, watch } from "vue";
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

const { displayMode = InputDisplayMode.CREATE } = defineProps<{
  projektFormContext: DeepReadonly<ProjektFormContext>;
  displayMode?: InputDisplayMode;
}>();

// Use a text field for lfdnr2 to preserve leading zeros, which are removed by number fields.
const lfdnr2Input = ref(
  modelValue.value.lfdnr2 != null
    ? String(modelValue.value.lfdnr2).padStart(2, "0")
    : ""
);

const projnr = computed(() => {
  const { uasUa, jahr, lfdnr1 } = modelValue.value;
  const lfdnr2 = lfdnr2Input.value.trim();

  if (
    !uasUa ||
    jahr === undefined ||
    lfdnr1 === undefined ||
    !/^\d{1,2}$/.test(lfdnr2)
  ) {
    return "";
  }

  return `${uasUa}${String(jahr).slice(-2).padStart(2, "0")}${lfdnr1}${lfdnr2.padStart(2, "0")}`;
});

watch(
  projnr,
  (value) => {
    if (displayMode === InputDisplayMode.CREATE) {
      modelValue.value.projnr = value;
    }
  },
  { immediate: true }
);

function updateNumberField(
  field: "jahr" | "lfdnr1" | "lfdnr2",
  value: string | number | null | undefined
) {
  const normalizedValue = String(value ?? "").trim();
  const numericValue = Number(normalizedValue);

  modelValue.value[field] =
    normalizedValue === "" || !Number.isFinite(numericValue)
      ? undefined
      : numericValue;

  if (field === "lfdnr2") {
    lfdnr2Input.value = normalizedValue;
  }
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
  return item ? `${item.siedlungsgebiet} (${item.bezeichnung})` : "";
}

function getBauprogrammTitle(item: BauprogrammFormContextDTO) {
  return item ? `${item.bauprogramm} (${item.bezeichnung})` : "";
}

function getKrankenhausTitle(item: KrankenhausFormContextDTO) {
  return item ? `${item.krhname} (${item.bezeichnung})` : "";
}
</script>
