<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :loading="baseViewLoading"
        :api="reportUnbedenklichkeitsAntraegeApi"
        :form-ref="reportUnbedenklichkeitsAntraegeFormRef"
      >
        <template #form="{ item, updateValidity }">
          <report-unbedenklichkeits-antraege-form
            ref="reportUnbedenklichkeitsAntraegeForm"
            :model-value="item"
            :reportauswertungantraegeformcontext="
              reportUnbedenklichkeitsAntraegeFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportUnbedenklichkeitsAntraegeRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportUnbedenklichkeitsAntraegeForm from "@/components/forms/report/ReportUnbedenklichkeitsAntraegeForm.vue";
import { useReportUnbedenklichkeitsAntraegeApi } from "@/composables/api/report/useReportUnbedenklichkeitsAntraegeApi";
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
  t("domain.report.unbedenklichkeitsAntraege.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportUnbedenklichkeitsAntraegeRequest> =
  {
    parameters: {
      notiz: true,
      fag: false,
      offen: true,
      frist: false,
      unbed: true,
    },
  };

const reportUnbedenklichkeitsAntraegeApi =
  useReportUnbedenklichkeitsAntraegeApi();

const reportUnbedenklichkeitsAntraegeFormContext = computed(
  () => reportUnbedenklichkeitsAntraegeApi.context.data.value
);

type ReportUnbedenklichkeitsAntraegeFormRef = InstanceType<
  typeof ReportUnbedenklichkeitsAntraegeForm
>;

const reportUnbedenklichkeitsAntraegeFormRef =
  useTemplateRef<ReportUnbedenklichkeitsAntraegeFormRef>(
    "reportUnbedenklichkeitsAntraegeForm"
  );
</script>
