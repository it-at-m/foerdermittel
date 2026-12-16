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
        :dialog-width="DialogWidth.LARGE"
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
        <template #expanded="{ item }">
          <div class="pa-4">
            <div class="text-subtitle-1 font-weight-medium mb-2">
              {{ t("model.bewilligung.details") }}
            </div>
            <v-row dense>
              <v-col
                cols="12"
                md="6"
              >
                <v-row
                  v-for="detail in getBewilligungenDetails(item)"
                  :key="detail.label"
                  dense
                  class="mb-0"
                >
                  <v-col
                    cols="4"
                    class="py-1 text-medium-emphasis"
                  >
                    {{ detail.label }}
                  </v-col>
                  <v-col
                    cols="8"
                    class="py-1"
                  >
                    {{ detail.value }}
                  </v-col>
                </v-row>
              </v-col>
              <v-col
                cols="12"
                md="6"
              >
                <v-row
                  v-for="detail in getAntragDetails(item)"
                  :key="detail.label"
                  dense
                  class="mb-0"
                >
                  <v-col
                    cols="4"
                    class="py-1 text-medium-emphasis"
                  >
                    {{ detail.label }}
                  </v-col>
                  <v-col
                    cols="8"
                    class="py-1"
                  >
                    {{ detail.value }}
                  </v-col>
                </v-row>
              </v-col>

              <v-divider class="my-2" />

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
                    ? t("model.bewilligung.anlagevon") + " " + item.anlagevon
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
import { DialogWidth } from "@/types/DialogWidth.ts";
import { Role } from "@/types/Role";
import { antragstypList, bzuwartList, krwList } from "@/utils/enum-utils.ts";

const { t } = useI18n();

const domainKey = "model.bewilligung.modelName";

definePage({
  meta: {
    roles: [Role.SACHBEARBEITUNG, Role.SACHBEARBEITUNG_HAUSHALT, Role.ADMIN],
  },
});

const headers: DataTableHeader[] = [
  {
    title: t("model.bewilligung.projnr"),
    key: "projnr",
  },
  {
    title: t("model.bewilligung.fobFb"),
    key: "fobFb",
  },
  {
    title: t("model.bewilligung.pname"),
    key: "pname",
  },
  {
    title: t("model.bewilligung.antragstyp"),
    key: "antragstyp",
  },
  {
    title: t("model.bewilligung.bdatum"),
    key: "bdatum",
    value: (item) => formatDate(item.bdatum),
  },
  {
    title: t("model.bewilligung.bzwfkosten"),
    key: "bzwfkosten",
    value: (item) => formatCurrency(item.bzwfkosten),
  },
  {
    title: t("model.bewilligung.bzuwendungZ"),
    key: "bzuwendungZ",
    value: (item) => formatCurrency(item.bzuwendungZ),
  },
];

const getBewilligungenDetails = (item: BewilligungResponseDTO) => [
  {
    label: t("model.bewilligung.bzuwart"),
    value:
      bzuwartList.find(({ value }) => value === item.bzuwart)?.title || "—",
  },
  {
    label: t("model.bewilligung.krw"),
    value: krwList.find(({ value }) => value === item.krw)?.title || "—",
  },
  {
    label: t("model.bewilligung.baktenzeichen"),
    value: item.baktenzeichen || "—",
  },
  {
    label: t("model.bewilligung.afsatz"),
    value: formatPercent(item.afsatz) || "—",
  },
  {
    label: t("model.bewilligung.bfsatz"),
    value: formatPercent(item.bfsatz) || "—",
  },
  {
    label: t("model.bewilligung.bzuwendungD"),
    value: formatCurrency(item.bzuwendungD) || "—",
  },
  {
    label: t("model.bewilligung.bzuwendungK"),
    value: formatCurrency(item.bzuwendungK) || "—",
  },
  {
    label: t("model.bewilligung.geskonnex"),
    value: formatCurrency(item.geskonnex) || "—",
  },
  {
    label: t("model.bewilligung.geszuwendungen"),
    value: formatCurrency(item.geszuwendungen) || "—",
  },
];

const getAntragDetails = (item: BewilligungResponseDTO) => [
  {
    label: t("model.bewilligung.antId"),
    value: item.antId || "—",
  },
  {
    label: t("model.bewilligung.antragsdatum"),
    value: formatDate(item.antragsdatum) || "—",
  },
  {
    label: t("model.bewilligung.unbeddat"),
    value: formatDate(item.unbeddat) || "—",
  },
  {
    label: t("model.bewilligung.antragstyp"),
    value:
      antragstypList.find(({ value }) => value === item.antragstyp)?.title ||
      "—",
  },
  {
    label: t("model.bewilligung.zwfkosten"),
    value: formatCurrency(item.zwfkosten) || "—",
  },
  {
    label: t("model.bewilligung.asuZ"),
    value: formatCurrency(item.asuZ) || "—",
  },
  {
    label: t("model.bewilligung.asuD"),
    value: formatCurrency(item.asuD) || "—",
  },
  {
    label: t("model.bewilligung.asuK"),
    value: formatCurrency(item.asuK) || "—",
  },
  {
    label: t("model.bewilligung.geskosten"),
    value: formatCurrency(item.geskosten) || "—",
  },
];

const EMPTY_ITEM_TEMPLATE: Partial<BewilligungResponseDTO> = {
  antId: undefined,
  projnr: "",
  afsatz: 0,
  bfsatz: 0,
  bzwfkosten: 0,
  bzuwendungZ: 0,
  bzuwendungD: 0,
  bzuwendungK: 0,
  bdatum: undefined,
  bzuwart: undefined,
  krw: undefined,
  geskonnex: 0,
  geszuwendungen: 0,
  baktenzeichen: "",
  notizen: "",
};

const bewilligungApi = useBewilligungApi();

const bewilligungFormContext = computed(
  () => bewilligungApi.context?.data.value as BewilligungFormContext | undefined
);

const antraege = computed(() => bewilligungFormContext.value?.antraege ?? []);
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

const formatDate = (value?: Date | string | null) =>
  value
    ? new Date(value).toLocaleDateString("de-DE", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
      })
    : "";

const formatCurrency = (value?: number | null) => {
  if (value !== undefined && value !== null) {
    return new Intl.NumberFormat("de-DE", {
      style: "currency",
      currency: "EUR",
    }).format(value);
  }
  return "";
};

const formatPercent = (value?: number | null) =>
  value != null
    ? new Intl.NumberFormat("de-DE", {
        style: "percent",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      }).format(value / 100)
    : "";
</script>
