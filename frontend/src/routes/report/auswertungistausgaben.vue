<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportAuswertungIstausgabenApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportAuswertungIstausgabenFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-auswertung-istausgaben-form
            ref="reportAuswertungIstausgabenForm"
            :model-value="item"
            :report-auswertung-istausgaben-form-context="
              reportAuswertungIstausgabenFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAuswertungIstausgabenRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { ReportAuswertungIstausgabenSort } from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAuswertungIstausgabenForm from "@/components/forms/report/ReportAuswertungIstausgabenForm.vue";
import { useReportAuswertungIstausgabenApi } from "@/composables/api/report/useReportAuswertungIstausgabenApi";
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
  t("domain.report.auswertungIstausgaben.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAuswertungIstausgabenRequest> = {
  parameters: {
    jahr: new Date().getFullYear(),
    offen: false,
    fag: false,
    sort: ReportAuswertungIstausgabenSort.STRASSE_PROJEKTNUMMER,
  },
};

const reportAuswertungIstausgabenApi = useReportAuswertungIstausgabenApi();

const reportAuswertungIstausgabenFormContext = computed(
  () => reportAuswertungIstausgabenApi.context.data.value
);

type ReportAuswertungIstausgabenFormRef = InstanceType<
  typeof ReportAuswertungIstausgabenForm
>;

const reportAuswertungIstausgabenFormRef =
  useTemplateRef<ReportAuswertungIstausgabenFormRef>(
    "reportAuswertungIstausgabenForm"
  );
</script>
