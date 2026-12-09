<template>
  <base-view :domain-key="domainKey">
    <template #default="{ baseViewLoading }">
      <crud-card
        :empty-item-template="EMPTY_ITEM_TEMPLATE"
        :loading="baseViewLoading"
        :table-headers="headers"
        :api="bewilligungApi"
        :domain-key="domainKey"
        :enable-actions="true"
        :should-load-form-context="true"
        :handle-create="handleCreate"
        :handle-update="handleUpdate"
        :handle-delete="handleDelete"
        :form-ref="bewilligungFormRef"
        :expandable="true"
      >
        <template #form="{ item, updateValidity, inputDisplayMode }">
          <bewilligung-form
            v-if="bewilligungFormContext"
            ref="bewilligungForm"
            :model-value="item"
            :bewilligung-form-context="bewilligungFormContext"
            :antraege="antraege"
            :display-mode="inputDisplayMode"
            @is-valid="updateValidity"
          />
        </template>

        <template #[`item.bdatum`]="{ item }">
          {{ formatDate(item.bdatum) }}
        </template>

        <template #expanded="{ item }">
          <div class="pa-4">
            <div class="text-subtitle-2 mb-2">
              {{ t("model.bewilligung.notizen") }}
            </div>

            <div
              class="text-body-2"
              style="white-space: pre-wrap"
            >
              {{ item.notizen || "—" }}
            </div>
          </div>
        </template>
      </crud-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type {
  BewilligungFormContext,
  BewilligungResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { DataTableHeader } from "vuetify/framework";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import CrudCard from "@/components/common/CrudCard.vue";
import BewilligungForm from "@/components/forms/BewilligungForm.vue";
import { useBewilligungApi } from "@/composables/api/useBewilligungApi";
import { Role } from "@/types/Role";

const domainKey = "model.bewilligung.modelName";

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

const headers: DataTableHeader<Partial<BewilligungResponseDTO>>[] = [
  {
    title: t("model.bewilligung.projnr"),
    value: "projnr",
    width: 90,
  },
  {
    title: t("model.bewilligung.antId"),
    value: "antId",
    width: 90,
  },
  {
    title: t("model.bewilligung.fobFb"),
    value: "fobFb",
    width: 50,
  },
  {
    title: t("model.bewilligung.pname"),
    value: "pname",
    width: 180,
  },
  {
    title: t("model.bewilligung.bdatum"),
    value: "bdatum",
    width: 110,
  },
  {
    title: t("model.bewilligung.afsatz"),
    value: "afsatz",
    width: 110,
  },
  {
    title: t("model.bewilligung.bfsatz"),
    value: "bfsatz",
    width: 110,
  },
  {
    title: t("model.bewilligung.bzwfkosten"),
    value: "bzwfkosten",
    width: 130,
  },
  {
    title: t("model.bewilligung.bzuwendungZ"),
    value: "bzuwendungZ",
    width: 130,
  },
  {
    title: t("model.bewilligung.bzuwendungD"),
    value: "bzuwendungD",
    width: 130,
  },
  {
    title: t("model.bewilligung.bzuwendungK"),
    value: "bzuwendungK",
    width: 130,
  },
];

const EMPTY_ITEM_TEMPLATE: Partial<BewilligungResponseDTO> = {
  projnr: undefined,
  antId: undefined,
  afsatz: 0,
  bfsatz: 0,
  bzwfkosten: 0,
  bzuwendungZ: 0,
  bzuwendungD: 0,
  bzuwendungK: 0,
  geszuwendungen: 0,
  geskonnex: 0,
  baktenzeichen: undefined,
  notizen: undefined,
  bdatum: undefined,
  bzuwart: undefined,
  krw: undefined,
};

const bewilligungApi = useBewilligungApi();

const bewilligungFormContext = computed<BewilligungFormContext | undefined>(
  () => bewilligungApi.context?.data.value
);

const antraege = computed(
  () => bewilligungFormContext.value?.bewilligungen ?? []
);

type BewilligungFormType = InstanceType<typeof BewilligungForm>;

const bewilligungFormRef =
  useTemplateRef<BewilligungFormType>("bewilligungForm");

const handleCreate = async (
  bewilligungCreateDTO: Partial<BewilligungResponseDTO>
) => {
  const model = bewilligungCreateDTO as BewilligungResponseDTO;

  await bewilligungApi.create?.call({
    bewilligungCreateDTO: model,
  });
};

const handleUpdate = async (
  bewilligungUpdateDTO: Partial<BewilligungResponseDTO>
) => {
  const model = bewilligungUpdateDTO as BewilligungResponseDTO;

  await bewilligungApi.update?.call({
    id: model.id,
    bewilligungUpdateDTO: model,
  });
};

const handleDelete = async (id: string) => {
  await bewilligungApi.delete?.call({
    id,
  });
};

const formatDate = (value?: Date | null) =>
  value
    ? value.toLocaleDateString("de-DE", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
      })
    : "";
</script>
