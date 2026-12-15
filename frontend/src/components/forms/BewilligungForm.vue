
<template>
  <v-form
      ref="form"
      :readonly="displayMode === InputDisplayMode.READ"
      @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col cols="12" md="3">
        <fm-autocomplete
            v-model="modelValue.projnr"
            :items="projektItems"
            item-title="displayName"
            item-value="projnr"
            :display-mode="displayMode"
            :label="t('model.bewilligung.projnr')"
            :required="true"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="projnr"
            :additional-rules="[projektExists]"
            :disable-edit="displayMode === InputDisplayMode.EDIT"
            density="comfortable"
        />
      </v-col>

      <v-col v-if="selectedProjekt" cols="9">
        <v-row>
          <v-col cols="3">
            <fm-text-field
                :model-value="selectedProjekt.projnr"
                :label="t('model.bewilligung.projnr')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-text-field
                :model-value="selectedProjekt.pname"
                :label="t('model.bewilligung.pname')"
                :display-mode="InputDisplayMode.READ"
                disable-edit
                readonly
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedProjekt.fobFb"
                :label="t('model.bewilligung.fobFb')"
                :display-mode="InputDisplayMode.READ"
                disable-edit
                readonly
                rows="1"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12" md="3">
        <fm-autocomplete
            v-model="modelValue.antId"
            :items="antragItems"
            item-title="displayName"
            item-value="antId"
            :required="true"
            :display-mode="displayMode"
            :label="t('model.bewilligung.antId')"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="antId"
            :additional-rules="[bewilligungExists]"
            :disabled="!modelValue.projnr"
            density="comfortable"
        />
      </v-col>

      <v-col v-if="selectedAntrag" cols="8">
        <v-row>
          <v-col cols="3">
            <fm-date-input
                :model-value="selectedAntrag.antragsdatum"
                :label="t('model.bewilligung.antragsdatum')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-text-field
                :model-value="selectedAntrag.antragstyp"
                :label="t('model.bewilligung.antragstyp')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedAntrag.zwfkosten"
                prefix="€"
                :label="t('model.bewilligung.zwfkosten')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedAntrag.geskosten"
                prefix="€"
                :label="t('model.bewilligung.geskosten')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedAntrag.asuZ"
                :label="t('model.bewilligung.asuZ')"
                prefix="€"
                :display-mode="InputDisplayMode.READ"
                required
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedAntrag.asuD"
                prefix="€"
                :label="t('model.bewilligung.asuD')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
          <v-col cols="3">
            <fm-number-input
                :model-value="selectedAntrag.asuK"
                prefix="€"
                :label="t('model.bewilligung.asuK')"
                :display-mode="InputDisplayMode.READ"
                rows="1"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.afsatz"
            :label="t('model.bewilligung.afsatz')"
            :display-mode="displayMode"
            prefix="%"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="afsatz"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.bfsatz"
            :label="t('model.bewilligung.bfsatz')"
            :display-mode="displayMode"
            prefix="%"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bfsatz"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.bzwfkosten"
            :label="t('model.bewilligung.bzwfkosten')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bzwfkosten"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.bzuwendungZ"
            :label="t('model.bewilligung.bzuwendungZ')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bzuwendungZ"
            :disabled="!hasProjektAndAntrag"
            :required="true"
            :error-messages="!hasRequiredAmountZ ? 'Muss ausgefüllt werden' : ''"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.bzuwendungD"
            :label="t('model.bewilligung.bzuwendungD')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bzuwendungD"
            :disabled="!hasProjektAndAntrag"
            :required="true"
            :error-messages="!hasRequiredAmountD ? 'Muss ausgefüllt werden' : ''"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.bzuwendungK"
            :label="t('model.bewilligung.bzuwendungK')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bzuwendungK"
            :disabled="!hasProjektAndAntrag"
            :required="true"
            :error-messages="!hasRequiredAmountK ? 'Muss ausgefüllt werden' : ''"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.geszuwendungen"
            :label="t('model.bewilligung.geszuwendungen')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="geszuwendungen"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
            v-model="modelValue.geskonnex"
            :label="t('model.bewilligung.geskonnex')"
            :display-mode="displayMode"
            prefix="€"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="geskonnex"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="3">
        <fm-text-field
            v-model="modelValue.baktenzeichen"
            :label="t('model.bewilligung.baktenzeichen')"
            :display-mode="displayMode"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="baktenzeichen"
            :disabled="!hasProjektAndAntrag"
            control-variant="hidden"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-date-input
            v-model="modelValue.bdatum"
            :label="t('model.bewilligung.bdatum')"
            :display-mode="displayMode"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bdatum"
            :required="true"
            :disabled="!hasRequiredAmounts || !hasProjektAndAntrag"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
            v-model="modelValue.bzuwart"
            :items="bzuwartList"
            :display-mode="displayMode"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="bzuwart"
            :label="t('model.bewilligung.bzuwart')"
            :disabled="!hasProjektAndAntrag"
            :required="true"
            density="comfortable"
            clearable
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
            v-model="modelValue.krw"
            :items="krwList"
            :display-mode="displayMode"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="krw"
            :label="t('model.bewilligung.krw')"
            :disabled="!hasProjektAndAntrag"
            :required="true"
            density="comfortable"
            clearable
        />
      </v-col>

      <v-col cols="12">
        <fm-text-area
            v-model="modelValue.notizen"
            :label="t('model.bewilligung.notizen')"
            :display-mode="displayMode"
            :validation-attribute-map="BewilligungCreateDTOPropertyValidationAttributesMap"
            validation-attribute-key="notizen"
            density="comfortable"
        />
      </v-col>
    </v-row>
  </v-form>
</template>

<script setup lang="ts">
import type {
  BewilligungFormContext,
  BewilligungResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { computed, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import {
  BewilligungCreateDTOPropertyValidationAttributesMap,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextArea from "@/components/common/FmTextArea.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { krwList, bzuwartList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const modelValue = defineModel<Partial<BewilligungResponseDTO>>({
  required: true,
});

const { bewilligungFormContext, displayMode = InputDisplayMode.CREATE } =
    defineProps<{
      bewilligungFormContext: DeepReadonly<BewilligungFormContext>;
      displayMode?: InputDisplayMode;
    }>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

const formRef = useTemplateRef<VForm>("form");

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

async function validate() {
  if (formRef.value) {
    await formRef.value.validate();
  }
}

defineExpose({ validate });

const antraege = computed(() => bewilligungFormContext.antraege ?? []);

const bewilligungen = computed(
    () => bewilligungFormContext.bewilligungen ?? []
);

const projektItems = computed(() => {
  const projekte = new Map(
      antraege.value.map((antrag) => [
        antrag.projnr,
        {
          projnr: antrag.projnr,
          pname: antrag.pname,
          pstrasse: antrag.pstrasse,
          fobFb: antrag.fobFb,
        },
      ])
  );

  return Array.from(projekte.values()).map((projekt) => ({
    ...projekt,
    displayName: `${projekt.projnr} (${projekt.pname}, ${projekt.pstrasse})`,
  }));
});

function projektExists(projnr?: string) {
  return (
      !projnr ||
      projektItems.value.some((projekt) => projekt.projnr === projnr) ||
      t("model.antrag.validation.projektNotFound")
  );
}

function bewilligungExists(antId?: number) {
  return (
      !antId ||
      !bewilligungen.value.some(
          (bewilligung) =>
              bewilligung.antId === antId &&
              bewilligung.projnr === modelValue.value.projnr &&
              bewilligung.id !== modelValue.value.id
      ) ||
      "Für diesen Antrag existiert bereits eine Bewilligung."
  );
}

const selectedProjekt = computed(() =>
    antraege.value.find((projekt) => projekt.projnr === modelValue.value.projnr)
);

const selectedAntrag = computed(() =>
    antraege.value.find((antrag) => antrag.antId === modelValue.value.antId)
);

const antragItems = computed(() =>
    antraege.value
        .filter((antrag) => antrag.projnr === modelValue.value.projnr)
        .map((antrag) => ({
          antId: antrag.antId,
          antragstyp: antrag.antragstyp,
          displayName: `${antrag.antId} (${antrag.antragstyp})`,
        }))
);

watch(
    () => modelValue.value.projnr,
    () => {
      const antragExists = antragItems.value.some(
          (antrag) => antrag.antId === modelValue.value.antId
      );

      if (!antragExists) {
        modelValue.value.antId = undefined;
      }
    }
);

function resetVorbelegung() {
  Object.assign(modelValue.value, {
    afsatz: 0,
    bfsatz: 0,
    bzwfkosten: 0,
    bzuwendungZ: undefined,
    bzuwendungD: undefined,
    bzuwendungK: undefined,
    geszuwendungen: 0,
    geskonnex: 0,
    bzuwart: undefined,
    krw: undefined,
    bdatum: undefined,
    baktenzeichen: "",
    notizen: "",
  });
}

function uebernehmeLetzteBewilligung(antId: number) {
  const letzteBewilligung = [...bewilligungen.value]
      .filter((bewilligung) => bewilligung.antId === antId)
      .at(-1);

  if (!letzteBewilligung) {
    resetVorbelegung();
    return;
  }

  Object.assign(modelValue.value, {
    bzwfkosten: letzteBewilligung.bzwfkosten ?? 0,
    bzuwendungZ: letzteBewilligung.bzuwendungZ,
    bzuwendungD: letzteBewilligung.bzuwendungD,
    bzuwendungK: letzteBewilligung.bzuwendungK,
    geszuwendungen: letzteBewilligung.geszuwendungen ?? 0,
    geskonnex: letzteBewilligung.geskonnex ?? 0,
    bzuwart: letzteBewilligung.bzuwart,
    krw: letzteBewilligung.krw,
  });
}

watch(
    () => modelValue.value.antId,
    (antId) => {
      if (displayMode !== InputDisplayMode.CREATE) {
        return;
      }

      if (antId != null) {
        uebernehmeLetzteBewilligung(antId);
      } else {
        resetVorbelegung();
      }
    }
);

const hasProjektAndAntrag = computed(
    () => !!modelValue.value.projnr && !!modelValue.value.antId
);

const hasRequiredAmountZ = computed(
    () => modelValue.value.bzuwendungZ != null
);

const hasRequiredAmountD = computed(
    () => modelValue.value.bzuwendungD != null
);

const hasRequiredAmountK = computed(
    () => modelValue.value.bzuwendungK != null
);

const hasRequiredAmounts = computed(
    () =>
        hasRequiredAmountZ.value &&
        hasRequiredAmountD.value &&
        hasRequiredAmountK.value
);

const krwBezeichnungen = new Map<string, string>([
  ["Z", "ZTK"],
  ["H", "Höchstwert"],
  ["P", "Pauschale oder Festbetrag"],
]);
</script>


"krw": {
  "Z": "ZTK",
  "H": "Höchstwert",
  "P": "Pauschale oder Festbetrag"
}
