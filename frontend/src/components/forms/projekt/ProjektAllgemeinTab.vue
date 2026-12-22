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
        :model-value="modelValue.uasUa"
        density="comfortable"
        :disable-edit="displayMode !== InputDisplayMode.CREATE"
        :item-title="getUnterabschnittTitle"
        item-value="ua"
        :items="projektFormContext.uas"
        :label="t('model.projekt.uasUa')"
        validation-attribute-key="uasUa"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="modelValue.uasUa = $event"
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
        @update:model-value="updateLfdnr2"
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
        :display-mode="displayMode"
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
        clearable
        density="comfortable"
        :display-mode="displayMode"
        :item-title="getKurzbezeichnungTitle"
        item-value="kurzbez"
        :items="projektFormContext.kurzs"
        :label="t('model.projekt.kurKurzbez')"
        :model-value="modelValue.kurKurzbez"
        validation-attribute-key="kurKurzbez"
        :validation-attribute-map="
          ProjektCreateDTOPropertyValidationAttributesMap
        "
        @update:model-value="modelValue.kurKurzbez = $event"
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
        :display-mode="displayMode"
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
        :display-mode="displayMode"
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
        :display-mode="displayMode"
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

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        :model-value="modelValue.krisofp"
        density="comfortable"
        :display-mode="displayMode"
        :items="krisofpList"
        :label="t('model.projekt.krisofp')"
        clearable
        @update:model-value="modelValue.krisofp = $event"
      />
    </v-col>

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        :model-value="modelValue.krnKrhname"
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
        @update:model-value="modelValue.krnKrhname = $event"
      />
    </v-col>

    <v-col
      cols="12"
      md="4"
    >
      <fm-autocomplete
        :model-value="modelValue.krhzweck"
        density="comfortable"
        :display-mode="displayMode"
        :items="krhzweckList"
        :label="t('model.projekt.krhzweck')"
        clearable
        @update:model-value="modelValue.krhzweck = $event"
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

const lfdnr2Input = ref(
  modelValue.value.lfdnr2 === undefined
    ? ""
    : String(modelValue.value.lfdnr2).padStart(2, "0")
);

const projnr = computed(() => {
  const ua = modelValue.value.uasUa ?? "";
  const jahr = modelValue.value.jahr;
  const lfdnr1 = modelValue.value.lfdnr1;
  const lfdnr2 = lfdnr2Input.value.trim();

  if (
    !ua ||
    jahr === undefined ||
    lfdnr1 === undefined ||
    !/^\d{1,2}$/.test(lfdnr2)
  ) {
    return "";
  }

  return [
    ua,
    String(jahr).slice(-2).padStart(2, "0"),
    String(lfdnr1),
    lfdnr2.padStart(2, "0"),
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

function updateLfdnr2(value: string | number | null | undefined) {
  const normalizedValue = String(value ?? "").trim();

  lfdnr2Input.value = normalizedValue;
  modelValue.value.lfdnr2 =
    normalizedValue === "" ? undefined : Number(normalizedValue);
}

function updateNumberField(
  field:
    | "jahr"
    | "lfdnr1"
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
