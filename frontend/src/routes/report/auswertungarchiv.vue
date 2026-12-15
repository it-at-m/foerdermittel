<template>
  <base-view :title="title">
    <template #default="{ baseViewLoading }">
      <report-card
        :empty-form-template="EMPTY_FORM_TEMPLATE"
        :loading="baseViewLoading"
        :api="reportAuswertungArchivApi"
        :form-ref="reportAuswertungArchivFormRef"
      >
        <template #form="{ item, updateValidity }">
          <report-auswertung-archiv-form
            ref="reportAuswertungArchivForm"
            :model-value="item"
            :report-auswertung-archiv-form-context="
              reportAuswertungArchivFormContext
            "
            @is-valid="updateValidity"
          />
        </template>
      </report-card>
    </template>
  </base-view>
</template>

<script setup lang="ts">
import type { GetReportAuswertungArchivRequest } from "@/apis/generated/foerdermittel-backend";

import { computed, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import { ReportAuswertungArchivSort } from "@/apis/generated/foerdermittel-backend";
import BaseView from "@/components/common/BaseView.vue";
import ReportCard from "@/components/common/ReportCard.vue";
import ReportAuswertungArchivForm from "@/components/forms/report/ReportAuswertungArchivForm.vue";
import { useReportAuswertungArchivApi } from "@/composables/api/report/useReportAuswertungArchivApi";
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
  t("domain.report.auswertungArchiv.modelName", 1),
]);

const EMPTY_FORM_TEMPLATE: Partial<GetReportAuswertungArchivRequest> = {
  parameters: {
    film: false,
    filmohne: false,
    mp: false,
    offen: false,
    op: false,
    sort: ReportAuswertungArchivSort.STRASSE_PROJEKTNUMMER,
  },
};

const reportAuswertungArchivApi = useReportAuswertungArchivApi();

const reportAuswertungArchivFormContext = computed(
  () => reportAuswertungArchivApi.context.data.value
);

type ReportAuswertungArchivFormRef = InstanceType<
  typeof ReportAuswertungArchivForm
>;

const reportAuswertungArchivFormRef =
  useTemplateRef<ReportAuswertungArchivFormRef>("reportAuswertungArchivForm");
</script>
