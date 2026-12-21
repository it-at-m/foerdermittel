<template>
  <v-text-field
    v-if="displayMode !== InputDisplayMode.READ"
    ref="inputRef"
    :counter="counter"
    :model-value="model"
    :readonly="canNotEdit"
    :rules="allRules"
    v-bind="$attrs"
    @blur="trimModel"
    @update:model-value="updateModel"
  >
    <template #label>
      {{ label }}
      <span
        v-if="required && !canNotEdit"
        class="text-red"
        >{{ t("common.word.required") }}</span
      >
      <span v-if="displayMode === InputDisplayMode.EDIT && canNotEdit">{{
        t("common.word.readOnly")
      }}</span>
    </template>
  </v-text-field>
  <v-textarea
    v-else
    auto-grow
    hide-details
    :label="label"
    :model-value="model"
    readonly
    variant="plain"
    v-bind="$attrs"
  />
</template>

<script
  setup
  lang="ts"
  generic="
    M extends Record<string, ValidationAttributes>,
    K extends keyof M & string
  "
>
import type { ValidationAttributes } from "@/utils/validation";
import type { VTextField } from "vuetify/components";
import type { ValidationRule } from "vuetify/framework";

import { nextTick } from "vue";
import { useI18n } from "vue-i18n";

import { useInputValidation } from "@/composables/useInputValidation";
import { InputDisplayMode } from "@/types/InputDisplayMode";
import { toTrimmedString } from "@/utils/formatter";

const {
  displayMode = InputDisplayMode.CREATE,
  disableEdit = false,
  uppercase = false,
  validationAttributeMap,
  validationAttributeKey,
  additionalRules = [],
  required: requiredOverride = undefined,
} = defineProps<{
  label: string;
  displayMode?: InputDisplayMode;
  disableEdit?: boolean;
  uppercase?: boolean;
  validationAttributeMap?: M;
  validationAttributeKey?: K;
  additionalRules?: ValidationRule[];
  /** Overrides the required marker from the OpenAPI spec, e.g. for conditionally required fields */
  required?: boolean;
}>();

const { required, allRules, counter, canNotEdit, inputRef } =
  useInputValidation<VTextField>(
    displayMode,
    disableEdit,
    () => additionalRules,
    validationAttributeMap,
    validationAttributeKey,
    true,
    () => requiredOverride
  );

const model = defineModel<string>();

async function updateModel(newModelValue: string) {
  const input = inputRef.value?.$el.querySelector("input") as HTMLInputElement;

  const start = input?.selectionStart;
  const end = input?.selectionEnd;

  model.value = uppercase ? newModelValue.toUpperCase() : newModelValue;

  await nextTick();

  input?.setSelectionRange(start, end);
}

function trimModel() {
  model.value = toTrimmedString(model.value);
}

const { t } = useI18n();
</script>
