<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportBewilligungAuszahlungVergleichApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportBewilligungAuszahlungVergleichFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-bewilligung-auszahlung-vergleich-form
            ref="reportBewilligungAuszahlungVergleichForm"
            :model-value="item"
            :report-bewilligung-auszahlung-vergleich-form-context="
              reportBewilligungAuszahlungVergleichFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportBewilligungAuszahlungVergleichRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { ReportFormat } from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportBewilligungAuszahlungVergleichForm from "@/components/forms/report/ReportBewilligungAuszahlungVergleichForm.vue";
import { useReportBewilligungAuszahlungVergleichApi } from "@/composables/api/report/useReportBewilligungAuszahlungVergleichApi";
import { Role } from "@/types/Role";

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

const title = t("common.generics.reportTitle", [
  t("domain.report.bewilligungAuszahlungVergleich.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportBewilligungAuszahlungVergleichRequest> =
  {
    parameters: {
      offen: false,
      geschlossen: false,
      erfolgt: false,
      bewillOffen: false,
      fag: false,
      type: ReportFormat.PDF,
    },
  };

const reportBewilligungAuszahlungVergleichApi =
  useReportBewilligungAuszahlungVergleichApi();

const reportBewilligungAuszahlungVergleichFormContext = computed(
  () => reportBewilligungAuszahlungVergleichApi.context.data.value
);

type ReportBewilligungAuszahlungVergleichFormRef = InstanceType<
  typeof ReportBewilligungAuszahlungVergleichForm
>;

const reportBewilligungAuszahlungVergleichFormRef =
  useTemplateRef<ReportBewilligungAuszahlungVergleichFormRef>(
    "reportBewilligungAuszahlungVergleichForm"
  );
</script>
