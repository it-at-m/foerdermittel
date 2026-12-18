<template>
  <v-form
    ref="form"
    :readonly="displayMode === InputDisplayMode.READ"
    @update:model-value="onValidityChanged"
  >
    <v-row>
      <v-col cols="3">
        <fm-text-field
          v-model="modelValue.kurzbez"
          :additional-rules="[
            rules['unique']!(
              listennameFormContext.stadtbezirkslistenIds,
              currentKurzbez
            ),
          ]"
          disable-edit
          :display-mode="displayMode"
          :label="t('model.stadtbezirksliste.lnaKurzbez')"
          required
          uppercase
          validation-attribute-key="kurzbez"
          :validation-attribute-map="
            ListennameCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>

      <v-col cols="9">
        <fm-text-field
          v-model="modelValue.bezeichnung"
          :display-mode="displayMode"
          :label="t('model.stadtbezirksliste.bezeichnung')"
          required
          validation-attribute-key="bezeichnung"
          :validation-attribute-map="
            ListennameCreateDTOPropertyValidationAttributesMap
          "
        />
      </v-col>
    </v-row>
    <v-divider class="my-4" />

    <!-- Stadtbezirke -->
    <div class="d-flex align-center mb-4">
      <div>
        <div class="text-subtitle-1 font-weight-medium">
          {{ t("model.stadtbezirksliste.stadtBezirkeDerListe") }}
        </div>
        <div class="text-body-2 text-medium-emphasis">
          {{
            t(
              "model.stadtbezirksliste.stadtbezirkeAdded",
              [assignedStadtbezirkeCount],
              assignedStadtbezirkeCount
            )
          }}
        </div>
      </div>
      <v-spacer />
    </div>
    <!-- Bereits zugeordnete Stadtbezirke -->
    <v-sheet
      v-if="assignedStadtbezirkeCount"
      border
      class="mb-4 overflow-hidden"
      rounded="lg"
    >
      <div
        v-for="(stadtbezirk, index) in modelValue.assignedStadtbezirke"
        :key="stadtbezirk.stadtbezirkId"
      >
        <div class="d-flex align-center px-4 py-3">
          <v-avatar
            class="mr-3"
            size="32"
            variant="tonal"
          >
            <span class="text-caption font-weight-bold">
              {{ stadtbezirk.stadtbezirkId }}
            </span>
          </v-avatar>

          <div
            class="text-body-1 font-weight-medium mr-4"
            style="min-width: 180px"
          >
            {{ stadtbezirk.stadtbezirkBezeichnung }}
          </div>

          <div class="flex-grow-1">
            <fm-text-field
              v-model="stadtbezirk.bezeichnung"
              density="compact"
              :display-mode="displayMode"
              hide-details
              :label="t('model.stadtbezirksliste.listeBezeichnung')"
              validation-attribute-key="bezeichnung"
              :validation-attribute-map="
                StadtbezirkslisteAssignmentResponseDTOPropertyValidationAttributesMap
              "
              variant="outlined"
            />
          </div>

          <v-icon-btn
            class="ml-2"
            :disabled="displayMode === InputDisplayMode.READ"
            :icon="mdiDelete"
            @click="removeStadtbezirk(stadtbezirk.stadtbezirkId!)"
          />
        </div>

        <v-divider v-if="index < assignedStadtbezirkeCount - 1" />
      </div>
    </v-sheet>

    <!-- Empty State -->
    <v-sheet
      v-else
      border
      class="d-flex flex-column align-center justify-center pa-6 mb-4"
      rounded="lg"
    >
      <v-icon
        class="mb-2 text-medium-emphasis"
        :icon="mdiMapMarkerRemoveOutline"
        size="36"
      />
      <div class="text-body-1 font-weight-medium">
        {{ t("model.stadtbezirksliste.noDistricts") }}
      </div>
      <div class="text-body-2 text-medium-emphasis mt-1">
        {{ t("model.stadtbezirksliste.selectHint") }}
      </div>
    </v-sheet>

    <!-- Stadtbezirk hinzufügen -->
    <v-sheet
      border
      class="pa-4"
      rounded="lg"
    >
      <div class="text-subtitle-2 font-weight-medium mb-3">
        {{ t("model.stadtbezirksliste.addBezirke") }}
      </div>

      <v-row
        align="start"
        density="comfortable"
      >
        <v-col
          cols="12"
          md="3"
        >
          <fm-autocomplete
            v-model="selectedStadtbezirk"
            density="compact"
            :display-mode="displayMode"
            :item-title="formatStadtbezirk"
            :items="availableStadtbezirke"
            :label="t('model.stadtbezirksliste.bezStadtbezirk')"
            :loading="stadtbezirkLoading"
            :menu-props="{
              location: 'bottom',
            }"
            :return-object="true"
          />
        </v-col>

        <v-col
          cols="12"
          md="7"
        >
          <fm-text-field
            v-model="newBezeichnung"
            density="compact"
            :display-mode="displayMode"
            :label="t('model.stadtbezirksliste.listeBezeichnung')"
            validation-attribute-key="bezeichnung"
            :validation-attribute-map="
              StadtbezirkslisteAssignmentResponseDTOPropertyValidationAttributesMap
            "
          />
        </v-col>

        <v-col
          class="d-flex"
          cols="12"
          md="2"
        >
          <v-btn
            block
            color="primary"
            :disabled="
              !selectedStadtbezirk || displayMode === InputDisplayMode.READ
            "
            height="40"
            variant="tonal"
            @click="addStadtbezirk"
          >
            {{ t("common.action.add") }}
          </v-btn>
        </v-col>
      </v-row>
    </v-sheet>
  </v-form>
</template>

<script setup lang="ts">
import type {
  StadtbezirkResponseDTO,
  StadtbezirkslisteFormContext,
  StadtbezirkslisteResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DeepReadonly } from "vue";
import type { VForm } from "vuetify/components";

import { mdiDelete, mdiMapMarkerRemoveOutline } from "@mdi/js";
import { computed, ref, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";
import { useRules } from "vuetify";

import {
  ListennameCreateDTOPropertyValidationAttributesMap,
  StadtbezirkslisteAssignmentResponseDTOPropertyValidationAttributesMap,
} from "@/apis/generated/foerdermittel-backend";
import FmAutocomplete from "@/components/common/FmAutocomplete.vue";
import FmTextField from "@/components/common/FmTextField.vue";
import { useGetStadtbezirke } from "@/composables/api/useStadtbezirkApi";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const { t } = useI18n();

const modelValue = defineModel<Partial<StadtbezirkslisteResponseDTO>>({
  required: true,
});

const {
  data: stadtbezirke,
  call: getStadtbezirke,
  loading: stadtbezirkLoading,
} = useGetStadtbezirke();

getStadtbezirke({
  page: 0,
  size: 1000,
});

const availableStadtbezirke = computed(
  () =>
    stadtbezirke.value?.content?.filter(
      (sb) =>
        !modelValue.value.assignedStadtbezirke?.some(
          (assigned) => assigned.stadtbezirkId === Number(sb.id)
        )
    ) ?? []
);

const assignedStadtbezirkeCount = computed(
  () => modelValue.value.assignedStadtbezirke?.length ?? 0
);

function formatStadtbezirk(stadtbezirk: StadtbezirkResponseDTO) {
  return stadtbezirk ? `${stadtbezirk.id} (${stadtbezirk.bezeichnung})` : "";
}

const selectedStadtbezirk = ref<StadtbezirkResponseDTO | null>(null);
const newBezeichnung = ref("");

function addStadtbezirk() {
  if (!selectedStadtbezirk.value) {
    return;
  }

  modelValue.value.assignedStadtbezirke ??= [];

  modelValue.value.assignedStadtbezirke.push({
    stadtbezirkId: Number(selectedStadtbezirk.value.id),
    stadtbezirkBezeichnung: selectedStadtbezirk.value.bezeichnung,
    bezeichnung: newBezeichnung.value,
  });

  selectedStadtbezirk.value = null;
  newBezeichnung.value = "";
}

// Initialwert merken, damit die Unique-Regel beim Bearbeiten funktioniert
const currentKurzbez = ref(modelValue.value.kurzbez);

const { listennameFormContext, displayMode = InputDisplayMode.CREATE } =
  defineProps<{
    listennameFormContext: DeepReadonly<StadtbezirkslisteFormContext>;
    displayMode?: InputDisplayMode;
  }>();

const emit = defineEmits<{
  isValid: [boolean | null];
}>();

function onValidityChanged(newIsValid: boolean | null) {
  emit("isValid", newIsValid);
}

function removeStadtbezirk(stadtbezirkId: number) {
  modelValue.value.assignedStadtbezirke =
    modelValue.value.assignedStadtbezirke?.filter(
      (s) => s.stadtbezirkId !== stadtbezirkId
    ) ?? [];
}

const rules = useRules();

const formRef = useTemplateRef<VForm>("form");

async function validate() {
  if (formRef.value) {
    await formRef.value.validate();
  }
}

defineExpose({
  validate,
});
</script>
