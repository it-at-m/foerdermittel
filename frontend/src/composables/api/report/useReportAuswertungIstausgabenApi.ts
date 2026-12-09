import type {
  GetReportAuswertungIstausgabenRequest,
  ReportAuswertungIstausgabenFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAuswertungIstausgabenControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAuswertungIstausgabenOpts,
  useContext: useGetReportAuswertungIstausgabenFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAuswertungIstausgabenControllerApi,
    GetReportAuswertungIstausgabenRequest,
    ReportAuswertungIstausgabenFormContext
  >(ReportAuswertungIstausgabenControllerApi, {
    getOpts: (api, req) => api.getReportAuswertungIstausgabenRequestOpts(req),

    context: (api) => api.getReportAuswertungIstausgabenFormContext(),
  })
);

export function useReportAuswertungIstausgabenApi(): ReportApiComposables<
  GetReportAuswertungIstausgabenRequest,
  ReportAuswertungIstausgabenFormContext
> {
  return {
    getOpts: useGetReportAuswertungIstausgabenOpts(),
    context: useGetReportAuswertungIstausgabenFormContext(),
  };
}
