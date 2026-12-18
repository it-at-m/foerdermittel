<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportAusstehendeBewilligungenApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportAusstehendeBewilligungenFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-ausstehende-bewilligungen-form
            ref="reportAusstehendeBewilligungenForm"
            :model-value="item"
            :report-ausstehende-bewilligungen-form-context="
              reportAusstehendeBewilligungenFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAusstehendeBewilligungenRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAusstehendeBewilligungenForm from "@/components/forms/report/ReportAusstehendeBewilligungenForm.vue";
import { useReportAusstehendeBewilligungenApi } from "@/composables/api/report/useReportAusstehendeBewilligungenApi";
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
  t("domain.report.ausstehendeBewilligungen.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAusstehendeBewilligungenRequest> = {
  parameters: {
    fag: false,
    notiz: false,
  },
};

const reportAusstehendeBewilligungenApi =
  useReportAusstehendeBewilligungenApi();

const reportAusstehendeBewilligungenFormContext = computed(
  () => reportAusstehendeBewilligungenApi.context.data.value
);

type ReportAusstehendeBewilligungenFormRef = InstanceType<
  typeof ReportAusstehendeBewilligungenForm
>;

const reportAusstehendeBewilligungenFormRef =
  useTemplateRef<ReportAusstehendeBewilligungenFormRef>(
    "reportAusstehendeBewilligungenForm"
  );
</script>
