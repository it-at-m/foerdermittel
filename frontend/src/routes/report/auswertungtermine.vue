<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportAuswertungTermineApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportAuswertungTermineFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-auswertung-termine-form
            ref="reportAuswertungTermineForm"
            :model-value="item"
            :report-auswertung-termine-form-context="
              reportAuswertungTermineFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAuswertungTermineRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { ReportAuswertungTermineSort } from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAuswertungTermineForm from "@/components/forms/report/ReportAuswertungTermineForm.vue";
import { useReportAuswertungTermineApi } from "@/composables/api/report/useReportAuswertungTermineApi";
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
  t("domain.report.auswertungTermine.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAuswertungTermineRequest> = {
  parameters: {
    zukunft: false,
    ueb: false,
    sort: ReportAuswertungTermineSort.PROJEKTNUMMER,
  },
};

const reportAuswertungTermineApi = useReportAuswertungTermineApi();

const reportAuswertungTermineFormContext = computed(
  () => reportAuswertungTermineApi.context.data.value
);

type ReportAuswertungTermineFormRef = InstanceType<
  typeof ReportAuswertungTermineForm
>;

const reportAuswertungTermineFormRef =
  useTemplateRef<ReportAuswertungTermineFormRef>("reportAuswertungTermineForm");
</script>
