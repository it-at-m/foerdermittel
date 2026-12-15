<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :loading="baseViewLoading"
        :api="reportAusstehendeBewilligungenFbApi"
        :form-ref="reportAusstehendeBewilligungenFbFormRef"
      >
        <template #form="{ item, updateValidity }">
          <report-ausstehende-bewilligungen-fb-form
            ref="reportAusstehendeBewilligungenFbForm"
            :model-value="item"
            :report-ausstehende-bewilligungen-fb-form-context="
              reportAusstehendeBewilligungenFbFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAusstehendeBewilligungenFbRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import reportausstehendeBewilligungenFbform from "@/components/forms/report/ReportAusstehendeBewilligungenFbForm.vue";
import { useReportAusstehendeBewilligungenFbApi } from "@/composables/api/report/useReportAusstehendeBewilligungenFbApi";
import { Role } from "@/types/Role";
import ReportAusstehendeBewilligungenFbForm from "@/components/forms/report/ReportAusstehendeBewilligungenFbForm.vue";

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
  t("domain.report.ausstehendeBewilligungenFb.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAusstehendeBewilligungenFbRequest> =
  {
    parameters: {
      fag: true,
      notiz: false,
      offen: true,
    },
  };

const reportAusstehendeBewilligungenFbApi =
  useReportAusstehendeBewilligungenFbApi();

const reportAusstehendeBewilligungenFbFormContext = computed(
  () => reportAusstehendeBewilligungenFbApi.context.data.value
);

type ReportAusstehendeBewilligungenFbFormRef = InstanceType<
  typeof reportausstehendeBewilligungenFbform
>;

const reportAusstehendeBewilligungenFbFormRef =
  useTemplateRef<ReportAusstehendeBewilligungenFbFormRef>(
    "reportAusstehendeBewilligungenFbForm"
  );
</script>
