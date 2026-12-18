<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportAuswertungAntraegeApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportAuswertungAntraegeFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-auswertung-antraege-form
            ref="reportAuswertungAntraegeForm"
            :model-value="item"
            :report-auswertung-antraege-form-context="
              reportAuswertungAntraegeFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAuswertungAntraegeRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungAntraegeSort,
  ReportFormat,
} from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAuswertungAntraegeForm from "@/components/forms/report/ReportAuswertungAntraegeForm.vue";
import { useReportAuswertungAntraegeApi } from "@/composables/api/report/useReportAuswertungAntraegeApi";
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
  t("domain.report.auswertungAntraege.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAuswertungAntraegeRequest> = {
  parameters: {
    fag: false,
    offen: false,
    relevant: false,
    sort: ReportAuswertungAntraegeSort.FOERDERBEREICH_PROJEKTNUMMER,
    type: ReportFormat.PDF,
  },
};

const reportAuswertungAntraegeApi = useReportAuswertungAntraegeApi();

const reportAuswertungAntraegeFormContext = computed(
  () => reportAuswertungAntraegeApi.context.data.value
);

type ReportAuswertungAntraegeFormRef = InstanceType<
  typeof ReportAuswertungAntraegeForm
>;

const reportAuswertungAntraegeFormRef =
  useTemplateRef<ReportAuswertungAntraegeFormRef>(
    "reportAuswertungAntraegeForm"
  );
</script>
