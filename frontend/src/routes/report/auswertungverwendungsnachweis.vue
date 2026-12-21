<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportAuswertungVerwendungsnachweisApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportAuswertungVerwendungsnachweisFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-auswertung-verwendungsnachweis-form
            ref="reportVerwendungsnachweisForm"
            :model-value="item"
            :report-auswertung-verwendungsnachweis-form-context="
              reportAuswertungVerwendungsnachweisFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAuswertungVerwendungsnachweisRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportAuswertungVerwendungsnachweisSort,
  ReportFormat,
} from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAuswertungVerwendungsnachweisForm from "@/components/forms/report/ReportAuswertungVerwendungsnachweisForm.vue";
import { useReportAuswertungVerwendungsnachweisApi } from "@/composables/api/report/useReportAuswertungVerwendungsnachweisApi.ts";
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
  t("domain.report.auswertungVerwendungsnachweis.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAuswertungVerwendungsnachweisRequest> =
  {
    parameters: {
      fag: false,
      notizen: false,
      win: false,
      ohneschluss: false,
      sort: ReportAuswertungVerwendungsnachweisSort.FOERDERBEREICH_PROJEKTNUMMER,
      type: ReportFormat.PDF,
    },
  };

const reportAuswertungVerwendungsnachweisApi =
  useReportAuswertungVerwendungsnachweisApi();

const reportAuswertungVerwendungsnachweisFormContext = computed(
  () => reportAuswertungVerwendungsnachweisApi.context.data.value
);

type ReportAuswertungVerwendungsnachweisFormRef = InstanceType<
  typeof ReportAuswertungVerwendungsnachweisForm
>;

const reportAuswertungVerwendungsnachweisFormRef =
  useTemplateRef<ReportAuswertungVerwendungsnachweisFormRef>(
    "reportAuswertungVerwendungsnachweisForm"
  );
</script>
