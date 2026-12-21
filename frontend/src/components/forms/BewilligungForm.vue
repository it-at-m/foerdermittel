<template>
  <v-form
    ref="form"
    :readonly="displayMode === InputDisplayMode.READ"
    @update:model-value="onValidityChanged"
  >
    <!-- Project details -->
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          :additional-rules="[projektExists]"
          density="comfortable"
          disable-edit
          :display-mode="displayMode"
          item-title="displayName"
          item-value="projnr"
          :items="projektItems"
          :label="t('model.bewilligung.projnr')"
          :model-value="modelValue.projnr"
          required
          validation-attribute-key="projnr"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
          @update:model-value="modelValue.projnr = $event"
        />
      </v-col>

      <v-col
        v-if="selectedProjekt"
        cols="9"
      >
        <v-row>
          <v-col cols="3">
            <fm-text-field
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.projnr')"
              :model-value="selectedProjekt.projnr"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-text-field
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.pname')"
              :model-value="selectedProjekt.pname"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.fobFb')"
              :model-value="selectedProjekt.fobFb"
              rows="1"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>

    <!-- Antrag details -->
    <v-row>
      <v-col
        cols="12"
        md="3"
      >
        <fm-autocomplete
          :additional-rules="[requiredProjektAndAntragRule]"
          density="comfortable"
          disable-edit
          :disabled="!modelValue.projnr"
          :display-mode="displayMode"
          item-title="displayName"
          item-value="antId"
          :items="antragItems"
          :label="t('model.bewilligung.antId')"
          :model-value="modelValue.antId"
          required
          validation-attribute-key="antId"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
          @update:model-value="modelValue.antId = $event"
        />
      </v-col>

      <v-col
        v-if="selectedAntrag"
        cols="8"
      >
        <v-row>
          <v-col cols="3">
            <fm-date-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.antragsdatum')"
              :model-value="selectedAntrag.antragsdatum"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-text-field
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.antragstyp')"
              :model-value="
                antragstypList
                  .find(({ value }) => value === selectedAntrag?.antragstyp)
                  ?.title.split(': ')
                  .at(-1)
              "
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.zwfkosten')"
              :model-value="selectedAntrag.zwfkosten"
              prefix="€"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.geskosten')"
              :model-value="selectedAntrag.geskosten"
              prefix="€"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.asuZ')"
              :model-value="selectedAntrag.asuZ"
              prefix="€"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.asuD')"
              :model-value="selectedAntrag.asuD"
              prefix="€"
              rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
              :display-mode="InputDisplayMode.READ"
              :label="t('model.bewilligung.asuK')"
              :model-value="selectedAntrag.asuK"
              prefix="€"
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
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.afsatz')"
          prefix="%"
          validation-attribute-key="afsatz"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bfsatz"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bfsatz')"
          prefix="%"
          validation-attribute-key="bfsatz"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bzwfkosten"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bzwfkosten')"
          prefix="€"
          validation-attribute-key="bzwfkosten"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bzuwendungZ"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bzuwendungZ')"
          prefix="€"
          validation-attribute-key="bzuwendungZ"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bzuwendungD"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bzuwendungD')"
          prefix="€"
          validation-attribute-key="bzuwendungD"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.bzuwendungK"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bzuwendungK')"
          prefix="€"
          validation-attribute-key="bzuwendungK"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.geszuwendungen"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.geszuwendungen')"
          prefix="€"
          validation-attribute-key="geszuwendungen"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-number-input
          v-model="modelValue.geskonnex"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.geskonnex')"
          prefix="€"
          validation-attribute-key="geskonnex"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="3">
        <fm-text-field
          v-model="modelValue.baktenzeichen"
          control-variant="hidden"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.baktenzeichen')"
          validation-attribute-key="baktenzeichen"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-date-input
          v-model="modelValue.bdatum"
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :display-mode="displayMode"
          :label="t('model.bewilligung.bdatum')"
          validation-attribute-key="bdatum"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
          v-model="modelValue.bzuwart"
          clearable
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :items="bzuwartList"
          :label="t('model.bewilligung.bzuwart')"
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
          v-model="modelValue.krw"
          clearable
          density="comfortable"
          :disabled="!hasProjektAndAntrag"
          :items="krwList"
          :label="t('model.bewilligung.krw')"
        />
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12">
        <fm-text-area
          v-model="modelValue.notizen"
          density="comfortable"
          :display-mode="displayMode"
          :label="t('model.bewilligung.notizen')"
          validation-attribute-key="notizen"
          :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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

import { BewilligungCreateDTOPropertyValidationAttributesMap } from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmDateInput from "@/components/common/FmDateInput.vue";
import FmNumberInput from "@/components/common/FmNumberInput.vue";
import FmTextArea from "@/components/common/FmTextArea.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { antragstypList, bzuwartList, krwList } from "@/utils/enum-utils.ts";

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

// Autocomplete Projekt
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

const selectedProjekt = computed(() =>
  antraege.value.find((antrag) => antrag.projnr === modelValue.value.projnr)
);

// Autocomplete Antrag
const antragItems = computed(() =>
  antraege.value
    .filter((antrag) => antrag.projnr === modelValue.value.projnr)
    .map((antrag) => ({
      antId: antrag.antId,
      antragstyp: antrag.antragstyp,
      displayName: `${antrag.antId} (${
        antragstypList
          .find(({ value }) => value === antrag.antragstyp)
          ?.title.split(": ")
          .at(-1) ?? antrag.antragstyp
      })`,
    }))
);

// Get the selected Antrag
const selectedAntrag = computed(() =>
  antraege.value.find(
    (antrag) =>
      antrag.antId === modelValue.value.antId &&
      antrag.projnr === modelValue.value.projnr
  )
);

// Clear all fields that depend on the selected Antrag
function clearBewilligungFields() {
  Object.assign(modelValue.value, {
    afsatz: undefined,
    bfsatz: undefined,
    bzwfkosten: undefined,
    bzuwendungZ: undefined,
    bzuwendungD: undefined,
    bzuwendungK: undefined,
    geszuwendungen: undefined,
    geskonnex: undefined,
    bzuwart: undefined,
    krw: undefined,
    bdatum: undefined,
    baktenzeichen: undefined,
    notizen: undefined,
  });
}

// Reset the application and dependent fields when the project changes
// Prefill fields with data from the latest Bewilligung for the selected Antrag
watch(
  [() => modelValue.value.projnr, () => modelValue.value.antId],
  ([projnr, antId], [oldProjnr, oldAntId]) => {
    if (projnr !== oldProjnr) {
      if (displayMode === InputDisplayMode.CREATE) {
        modelValue.value.antId = undefined;
        clearBewilligungFields();
      } else if (!antragItems.value.some((antrag) => antrag.antId === antId)) {
        modelValue.value.antId = undefined;
      }

      return;
    }

    if (displayMode !== InputDisplayMode.CREATE || antId === oldAntId) {
      return;
    }

    clearBewilligungFields();

    if (antId == null) return;

    const letzteBewilligung = [...bewilligungen.value]
      .filter((bewilligung) => bewilligung.antId === antId)
      .sort((a, b) => Number(b.id) - Number(a.id))[0];

    if (!letzteBewilligung) return;

    Object.assign(modelValue.value, {
      afsatz: letzteBewilligung.afsatz,
      bfsatz: letzteBewilligung.bfsatz,
      bzwfkosten: letzteBewilligung.bzwfkosten,
      bzuwendungZ: letzteBewilligung.bzuwendungZ,
      bzuwendungD: letzteBewilligung.bzuwendungD,
      bzuwendungK: letzteBewilligung.bzuwendungK,
      geszuwendungen: letzteBewilligung.geszuwendungen,
      geskonnex: letzteBewilligung.geskonnex,
      bzuwart: letzteBewilligung.bzuwart,
      krw: letzteBewilligung.krw,
    });
  }
);

// Check if both project and application are selected
const hasProjektAndAntrag = computed(
  () => !!modelValue.value.projnr && modelValue.value.antId != null
);

const requiredProjektAndAntragRule = () =>
  !modelValue.value.projnr ||
  hasProjektAndAntrag.value ||
  t("model.bewilligung.validation.ProjektAntragRequired");
</script>
