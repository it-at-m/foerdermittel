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
            <v-row>
              <v-col
                v-for="field in expandedFields"
                :key="field"
                cols="12"
                md="2"
              >
                <div class="text-subtitle-2 mb-2">
                  {{ t(`model.bewilligung.${field}`) }}
                </div>
                <div>
                  {{
                    ["antragsdatum", "unbeddat"].includes(field)
                      ? formatDate(item[field])
                      : (item[field] ?? "—")
                  }}
                </div>
              </v-col>
            </v-row>

            <v-row>
              <v-divider />
              <v-col cols="12">
                <div class="text-subtitle-2 mb-2">
                  {{ t("model.bewilligung.notizen") }}
                </div>
                <div style="white-space: pre-wrap">
                  {{ item.notizen || "—" }}
                </div>
              </v-col>
            </v-row>

            <v-divider class="my-2" />

            <div class="text-caption text-medium-emphasis">
              <div v-if="item.anlagedatum || item.anlagevon">
                {{ t("model.bewilligung.anlagedatum") }}
                {{ item.anlagedatum ? formatDate(item.anlagedatum) : "" }}
                {{
                  item.anlagevon
                    ? t("model.haushaltsplanung.anlagevon") +
                      " " +
                      item.anlagevon
                    : ""
                }}
              </div>

              <div v-if="item.aenderungsdatum || item.aenderungvon">
                {{ t("model.bewilligung.aenderungdatum") }}
                {{
                  item.aenderungsdatum ? formatDate(item.aenderungsdatum) : ""
                }}
                {{
                  item.aenderungvon
                    ? t("model.bewilligung.aenderungvon") +
                      " " +
                      item.aenderungvon
                    : ""
                }}
              </div>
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

const { t } = useI18n();

const domainKey = "model.bewilligung.modelName";

definePage({
  meta: {
    roles: [Role.SACHBEARBEITUNG, Role.SACHBEARBEITUNG_HAUSHALT, Role.ADMIN],
  },
});

const headers: DataTableHeader[] = [
  {
    title: t("model.bewilligung.antId"),
    key: "antId",
  },
  {
    title: t("model.bewilligung.projnr"),
    key: "projnr",
  },
  {
    title: t("model.bewilligung.afsatz"),
    key: "afsatz",
  },
  {
    title: t("model.bewilligung.bfsatz"),
    key: "bfsatz",
  },
  {
    title: t("model.bewilligung.bzwfkosten"),
    key: "bzwfkosten",
  },
  {
    title: t("model.bewilligung.bzuwendungZ"),
    key: "bzuwendungZ",
  },
  {
    title: t("model.bewilligung.bzuwendungD"),
    key: "bzuwendungD",
  },
  {
    title: t("model.bewilligung.bzuwendungK"),
    key: "bzuwendungK",
  },
  {
    title: t("model.bewilligung.bdatum"),
    key: "bdatum",
  },
  {
    title: t("model.bewilligung.bzuwart"),
    key: "bzuwart",
  },
  {
    title: t("model.bewilligung.krw"),
    key: "krw",
  },
  {
    title: t("model.bewilligung.baktenzeichen"),
    key: "baktenzeichen",
  },
];

const expandedFields = [
  "antragsdatum",
  "antragstyp",
  "zwfkosten",
  "asuZ",
  "asuD",
  "asuK",
  "geskosten",
  "unbeddat",
  "pname",
  "pstrasse",
  "fobFb",
] as const;

const EMPTY_ITEM_TEMPLATE: Partial<BewilligungResponseDTO> = {
  antId: undefined,
  projnr: "",
  afsatz: undefined,
  bfsatz: undefined,
  bzwfkosten: undefined,
  bzuwendungZ: undefined,
  bzuwendungD: undefined,
  bzuwendungK: undefined,
  bdatum: undefined,
  bzuwart: undefined,
  krw: undefined,
  baktenzeichen: "",
  notizen: "",
};

const bewilligungApi = useBewilligungApi();

const bewilligungFormContext = computed(
  () => bewilligungApi.context?.data.value as BewilligungFormContext | undefined
);

const antraege = computed(
  () => bewilligungFormContext.value?.bewilligungen ?? []
);

const bewilligungFormRef = useTemplateRef("bewilligungForm");

const handleCreate = (item: BewilligungResponseDTO) =>
  bewilligungApi.create?.call(bewilligungApi, item);

const handleUpdate = (item: BewilligungResponseDTO) =>
  bewilligungApi.update?.call(bewilligungApi, item);

const handleDelete = (item: BewilligungResponseDTO) =>
  bewilligungApi.delete?.call(bewilligungApi, item.id);

const formatDate = (value?: Date | string | null) =>
  value
    ? new Date(value).toLocaleDateString("de-DE", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
      })
    : "";

const formatDateTime = (value?: Date | string | null) =>
  value ? new Date(value).toLocaleString("de-DE") : "";
</script>
