import type {
  GetReportAusstehendeBewilligungenRequest,
  ReportAusstehendeBewilligungenFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAusstehendeBewilligungenControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAusstehendeBewilligungenOpts,
  useContext: useGetReportAusstehendeBewilligungenFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAusstehendeBewilligungenControllerApi,
    GetReportAusstehendeBewilligungenRequest,
    ReportAusstehendeBewilligungenFormContext
  >(ReportAusstehendeBewilligungenControllerApi, {
    getOpts: (api, req) =>
      api.getReportAusstehendeBewilligungenRequestOpts(req),

    context: (api) => api.getReportAusstehendeBewilligungenFormContext(),
  })
);

export function useReportAusstehendeBewilligungenApi(): ReportApiComposables<
  GetReportAusstehendeBewilligungenRequest,
  ReportAusstehendeBewilligungenFormContext
> {
  return {
    getOpts: useGetReportAusstehendeBewilligungenOpts(),
    context: useGetReportAusstehendeBewilligungenFormContext(),
  };
}
