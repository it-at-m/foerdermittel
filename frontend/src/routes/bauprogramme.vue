<template>
  <base-view :domain-key="domainKey">
    <template #default="{ baseViewLoading }">
      <crud-card
        :api="bauprogrammApi"
        :domain-key="domainKey"
        :empty-item-template="EMPTY_ITEM_TEMPLATE"
        :enable-actions="isAdmin"
        :form-ref="bauprogrammFormRef"
        :handle-create="handleCreate"
        :handle-delete="handleDelete"
        :handle-update="handleUpdate"
        :loading="baseViewLoading"
        :should-load-form-context="isAdmin"
        :table-headers="headers"
      >
        <template #form="{ item, updateValidity, inputDisplayMode }">
          <bauprogramm-form
            v-if="bauprogrammFormContext"
            ref="bauprogrammForm"
            :bauprogramm-form-context="bauprogrammFormContext"
            :display-mode="inputDisplayMode"
            :model-value="item"
            @is-valid="updateValidity"
          />
        </template>
      </crud-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { BauprogrammResponseDTO } from "@/apis/generated/foerdermittel-backend";
import type { DataTableHeader } from "vuetify/framework";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import CrudCard from "@/components/common/CrudCard.vue";
import BauprogrammForm from "@/components/forms/BauprogrammForm.vue";
import { useBauprogrammApi } from "@/composables/api/useBauprogrammApi";
import useHasAnyRole from "@/composables/useHasAnyRole";
import { Role } from "@/types/Role";

const domainKey = "model.bauprogramm.modelName";

const isAdmin = useHasAnyRole(Role.ADMIN);

definePage({
  meta: {
    hasAnyRole: [
      Role.SACHBEARBEITUNG,
      Role.SACHBEARBEITUNG_HAUSHALT,
      Role.ADMIN,
    ],
  },
});

const { t } = useI18n();

const headers: DataTableHeader<Partial<BauprogrammResponseDTO>>[] = [
  {
    title: t("model.bauprogramm.bauprogramm"),
    value: "bauprogramm",
    align: "center",
    width: 100,
  },
  { title: t("model.bauprogramm.bezeichnung"), value: "bezeichnung" },
];

const EMPTY_ITEM_TEMPLATE: Partial<BauprogrammResponseDTO> = {
  bauprogramm: undefined,
  bezeichnung: "",
};

type BauprogrammFormType = InstanceType<typeof BauprogrammForm>;
const bauprogrammFormRef =
  useTemplateRef<BauprogrammFormType>("bauprogrammForm");

const bauprogrammApi = useBauprogrammApi();

const bauprogrammFormContext = computed(
  () => bauprogrammApi.context?.data.value
);

const handleCreate = async (
  bauprogrammCreateDTO: Partial<BauprogrammResponseDTO>
) => {
  // TODO: some type checking improvements
  const model = bauprogrammCreateDTO as BauprogrammResponseDTO;
  await bauprogrammApi.create?.call({
    bauprogrammCreateDTO: model,
  });
};

const handleUpdate = async (
  bauprogrammUpdateDTO: Partial<BauprogrammResponseDTO>
) => {
  // TODO: some type checking improvements
  const model = bauprogrammUpdateDTO as BauprogrammResponseDTO;
  await bauprogrammApi.update?.call({
    id: model.id,
    bauprogrammUpdateDTO: model,
  });
};

const handleDelete = async (id: string) => {
  await bauprogrammApi.delete?.call({
    id,
  });
};
</script>
