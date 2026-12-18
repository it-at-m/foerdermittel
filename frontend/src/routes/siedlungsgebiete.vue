<template>
  <base-view :domain-key="domainKey">
    <template #default="{ baseViewLoading }">
      <crud-card
        :api="siedlungsgebietApi"
        :domain-key="domainKey"
        :empty-item-template="EMPTY_ITEM_TEMPLATE"
        :enable-actions="isAdmin"
        :form-ref="siedlungsgebietFormRef"
        :handle-create="handleCreate"
        :handle-delete="handleDelete"
        :handle-update="handleUpdate"
        :loading="baseViewLoading"
        :should-load-form-context="isAdmin"
        :table-headers="headers"
      >
        <template #form="{ item, updateValidity, inputDisplayMode }">
          <siedlungsgebiet-form
            v-if="siedlungsgebietFormContext"
            ref="siedlungsgebietForm"
            :display-mode="inputDisplayMode"
            :model-value="item"
            :siedlungsgebiet-form-context="siedlungsgebietFormContext"
            @is-valid="updateValidity"
          />
        </template>
      </crud-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { SiedlungsgebietResponseDTO } from "@/apis/generated/foerdermittel-backend";
import type { DataTableHeader } from "vuetify/framework";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import CrudCard from "@/components/common/CrudCard.vue";
import SiedlungsgebietForm from "@/components/forms/SiedlungsgebietForm.vue";
import { useSiedlungsgebietApi } from "@/composables/api/useSiedlungsgebietApi";
import useHasAnyRole from "@/composables/useHasAnyRole";
import { Role } from "@/types/Role";

const domainKey = "model.siedlungsgebiet.modelName";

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

const headers: DataTableHeader<Partial<SiedlungsgebietResponseDTO>>[] = [
  {
    title: t("model.siedlungsgebiet.siedlungsgebiet"),
    value: "siedlungsgebiet",
    align: "center",
    width: 120,
  },
  { title: t("model.siedlungsgebiet.bezeichnung"), value: "bezeichnung" },
];

const EMPTY_ITEM_TEMPLATE: Partial<SiedlungsgebietResponseDTO> = {
  siedlungsgebiet: undefined,
  bezeichnung: "",
};

const siedlungsgebietApi = useSiedlungsgebietApi();

const siedlungsgebietFormContext = computed(
  () => siedlungsgebietApi.context?.data.value
);

type SiedlungsgebietFormType = InstanceType<typeof SiedlungsgebietForm>;
const siedlungsgebietFormRef = useTemplateRef<SiedlungsgebietFormType>(
  "siedlungsgebietForm"
);

const handleCreate = async (
  siedlungsgebietCreateDTO: Partial<SiedlungsgebietResponseDTO>
) => {
  // TODO: some type checking improvements
  const model = siedlungsgebietCreateDTO as SiedlungsgebietResponseDTO;
  await siedlungsgebietApi.create?.call({
    siedlungsgebietCreateDTO: model,
  });
};

const handleUpdate = async (
  siedlungsgebietUpdateDTO: Partial<SiedlungsgebietResponseDTO>
) => {
  // TODO: some type checking improvements
  const model = siedlungsgebietUpdateDTO as SiedlungsgebietResponseDTO;
  await siedlungsgebietApi.update?.call({
    id: model.id,
    siedlungsgebietUpdateDTO: model,
  });
};

const handleDelete = async (id: string) => {
  await siedlungsgebietApi.delete?.call({
    id,
  });
};
</script>
