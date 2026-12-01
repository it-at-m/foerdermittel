import type {
  GetReportAuswertungArchivRequest,
  ReportAuswertungArchivFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAuswertungArchivControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAuswertungArchivOpts,
  useContext: useGetReportAuswertungArchivFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAuswertungArchivControllerApi,
    GetReportAuswertungArchivRequest,
    ReportAuswertungArchivFormContext
  >(ReportAuswertungArchivControllerApi, {
    getOpts: (api, req) => api.getReportAuswertungArchivRequestOpts(req),

    context: (api) => api.getReportAuswertungArchivFormContext(),
  })
);

export function useReportAuswertungArchivApi(): ReportApiComposables<
  GetReportAuswertungArchivRequest,
  ReportAuswertungArchivFormContext
> {
  return {
    getOpts: useGetReportAuswertungArchivOpts(),
    context: useGetReportAuswertungArchivFormContext(),
  };
}
