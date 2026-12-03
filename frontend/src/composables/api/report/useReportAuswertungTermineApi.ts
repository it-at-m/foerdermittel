import type {
  GetReportAuswertungTermineRequest,
  ReportAuswertungTermineFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAuswertungTermineControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAuswertungTermineOpts,
  useContext: useGetReportAuswertungTermineFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAuswertungTermineControllerApi,
    GetReportAuswertungTermineRequest,
    ReportAuswertungTermineFormContext
  >(ReportAuswertungTermineControllerApi, {
    getOpts: (api, req) => api.getReportAuswertungTermineRequestOpts(req),

    context: (api) => api.getReportAuswertungTermineFormContext(),
  })
);

export function useReportAuswertungTermineApi(): ReportApiComposables<
  GetReportAuswertungTermineRequest,
  ReportAuswertungTermineFormContext
> {
  return {
    getOpts: useGetReportAuswertungTermineOpts(),
    context: useGetReportAuswertungTermineFormContext(),
  };
}
