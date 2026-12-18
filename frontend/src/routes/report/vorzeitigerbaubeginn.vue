<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :loading="baseViewLoading"
        :api="reportVorzeitigerBaubeginnApi"
        :form-ref="reportVorzeitigerBaubeginnFormRef"
      >
        <template #form="{ item, updateValidity }">
          <report-vorzeitiger-baubeginn-form
            ref="reportVorzeitigerBaubeginnForm"
            :model-value="item"
            :report-vorzeitiger-baubeginn-form-context="
              reportVorzeitigerBaubeginnFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportVorzeitigerBaubeginnRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportVorzeitigerBaubeginnForm from "@/components/forms/report/ReportVorzeitigerBaubeginnForm.vue";
import { useReportVorzeitigerBaubeginnApi } from "@/composables/api/report/useReportVorzeitigerBaubeginnApi";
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
  t("domain.report.vorzeitigerBaubeginn.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportVorzeitigerBaubeginnRequest> = {
  parameters: {
    fag: false,
    notiz: false,
  },
};

const reportVorzeitigerBaubeginnApi = useReportVorzeitigerBaubeginnApi();

const reportVorzeitigerBaubeginnFormContext = computed(
  () => reportVorzeitigerBaubeginnApi.context.data.value
);

type ReportVorzeitigerBaubeginnFormRef = InstanceType<
  typeof ReportVorzeitigerBaubeginnForm
>;

const reportVorzeitigerBaubeginnFormRef =
  useTemplateRef<ReportVorzeitigerBaubeginnFormRef>(
    "reportVorzeitigerBaubeginnForm"
  );
</script>
