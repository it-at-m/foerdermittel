<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :api="reportKinderbetreuungseinrichtungenApi"
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :form-ref="reportKinderbetreuungseinrichtungenFormRef"
        :loading="baseViewLoading"
      >
        <template #form="{ item, updateValidity }">
          <report-kinderbetreuungseinrichtungen-form
            ref="reportKinderbetreuungseinrichtungenForm"
            :model-value="item"
            :report-kinderbetreuungseinrichtungen-form-context="
              reportKinderbetreuungseinrichtungenFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportKinderbetreuungseinrichtungenRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import {
  ReportFormat,
  ReportKinderbetreuungseinrichtungenSort,
} from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportKinderbetreuungseinrichtungenForm from "@/components/forms/report/ReportKinderbetreuungseinrichtungenForm.vue";
import { useReportKinderbetreuungseinrichtungenApi } from "@/composables/api/report/useReportKinderbetreuungseinrichtungenApi";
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
  t("domain.report.kinderbetreuungseinrichtungen.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportKinderbetreuungseinrichtungenRequest> =
  {
    parameters: {
      offen: false,
      sort: ReportKinderbetreuungseinrichtungenSort.FOERDERBEREICH_PROJEKTNUMMER,
      type: ReportFormat.PDF,
    },
  };

const reportKinderbetreuungseinrichtungenApi =
  useReportKinderbetreuungseinrichtungenApi();

const reportKinderbetreuungseinrichtungenFormContext = computed(
  () => reportKinderbetreuungseinrichtungenApi.context.data.value
);

type ReportKinderbetreuungseinrichtungenFormRef = InstanceType<
  typeof ReportKinderbetreuungseinrichtungenForm
>;

const reportKinderbetreuungseinrichtungenFormRef =
  useTemplateRef<ReportKinderbetreuungseinrichtungenFormRef>(
    "reportKinderbetreuungseinrichtungenForm"
  );
</script>
