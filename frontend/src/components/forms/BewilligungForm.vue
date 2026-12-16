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
            v-model="modelValue.projnr"
            :items="projektItems"
            item-title="displayName"
            item-value="projnr"
            :display-mode="displayMode"
            :label="t('model.bewilligung.projnr')"
            required
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="projnr"
            :additional-rules="[projektExists]"
            :disable-edit="displayMode === InputDisplayMode.EDIT"
            density="comfortable"
        />
      </v-col>

      <v-col
          v-if="selectedProjekt"
          cols="9"
      >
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
                rows="1"
            />
          </v-col>

          <v-col cols="3">
            <fm-number-input
                :model-value="selectedProjekt.fobFb"
                :label="t('model.bewilligung.fobFb')"
                :display-mode="InputDisplayMode.READ"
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
            v-model="modelValue.antId"
            :items="antragItems"
            item-title="displayName"
            item-value="antId"
            :display-mode="displayMode"
            :label="t('model.bewilligung.antId')"
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="antId"
            :additional-rules="[requiredProjektAndAntragRule]"
            :disabled="!modelValue.projnr"
            required
            density="comfortable"
        />
      </v-col>

      <v-col
          v-if="selectedAntrag"
          cols="8"
      >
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
                :model-value="
                antragstypList
                  .find(({ value }) => value === selectedAntrag?.antragstyp)
                  ?.title.split(': ')
                  .at(-1)
              "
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
                :display-mode="InputDisplayMode.READ"
                prefix="€"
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="bzuwendungZ"
            :disabled="!hasProjektAndAntrag"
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="bzuwendungD"
            :disabled="!hasProjektAndAntrag"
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="bzuwendungK"
            :disabled="!hasProjektAndAntrag"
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="bdatum"
            :disabled="!hasProjektAndAntrag"
            density="comfortable"
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
            :model-value="modelValue.bzuwart ?? null"
            :items="bzuwartList"
            :display-mode="displayMode"
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="bzuwart"
            :label="t('model.bewilligung.bzuwart')"
            :disabled="!hasProjektAndAntrag"
            density="comfortable"
            clearable
            @update:model-value="
            (value) => (modelValue.bzuwart = value ?? undefined)
          "
        />
      </v-col>

      <v-col cols="3">
        <fm-autocomplete
            :model-value="modelValue.krw ?? null"
            :items="krwList"
            :display-mode="displayMode"
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
            validation-attribute-key="krw"
            :label="t('model.bewilligung.krw')"
            :disabled="!hasProjektAndAntrag"
            density="comfortable"
            clearable
            @update:model-value="(value) => (modelValue.krw = value ?? undefined)"
        />
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12">
        <fm-text-area
            v-model="modelValue.notizen"
            :label="t('model.bewilligung.notizen')"
            :display-mode="displayMode"
            :validation-attribute-map="
            BewilligungCreateDTOPropertyValidationAttributesMap
          "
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

// Get available applications and existing approvals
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
    antraege.value.find((antrag) => antrag.antId === modelValue.value.antId)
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
watch(
    () => modelValue.value.projnr,
    () => {
      if (displayMode === InputDisplayMode.CREATE) {
        modelValue.value.antId = undefined;
        clearBewilligungFields();
        return;
      }

      if (
          !antragItems.value.some(
              (antrag) => antrag.antId === modelValue.value.antId
          )
      ) {
        modelValue.value.antId = undefined;
      }
    }
);

// Prefill fields with data from the latest Bewilligung for the selected Antrag
watch(
    () => modelValue.value.antId,
    (antId) => {
      if (displayMode !== InputDisplayMode.CREATE) return;

      clearBewilligungFields();

      if (antId == null) return;

      const letzteBewilligung = [...bewilligungen.value]
          .filter((b) => b.antId === antId)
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