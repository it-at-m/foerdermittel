import type {
  GetReportAuswertungAntraegeRequest,
  ReportAuswertungAntraegeFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAuswertungAntraegeControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAuswertungAntraegeOpts,
  useContext: useGetReportAuswertungAntraegeFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAuswertungAntraegeControllerApi,
    GetReportAuswertungAntraegeRequest,
    ReportAuswertungAntraegeFormContext
  >(ReportAuswertungAntraegeControllerApi, {
    getOpts: (api, req) => api.getReportAuswertungAntraegeRequestOpts(req),

    context: (api) => api.getReportAuswertungAntraegeFormContext(),
  })
);

export function useReportAuswertungAntraegeApi(): ReportApiComposables<
  GetReportAuswertungAntraegeRequest,
  ReportAuswertungAntraegeFormContext
> {
  return {
    getOpts: useGetReportAuswertungAntraegeOpts(),
    context: useGetReportAuswertungAntraegeFormContext(),
  };
}
