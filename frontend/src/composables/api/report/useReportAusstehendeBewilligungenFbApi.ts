import type {
  GetReportAusstehendeBewilligungenFbRequest,
  ReportAusstehendeBewilligungenFbFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAusstehendeBewilligungenFbControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAusstehendeBewilligungenFbOpts,
  useContext: useGetReportAusstehendeBewilligungenFbFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAusstehendeBewilligungenFbControllerApi,
    GetReportAusstehendeBewilligungenFbRequest,
    ReportAusstehendeBewilligungenFbFormContext
  >(ReportAusstehendeBewilligungenFbControllerApi, {
    getOpts: (api, req) =>
      api.getReportAusstehendeBewilligungenFbRequestOpts(req),

    context: (api) => api.getReportAusstehendeBewilligungenFbFormContext(),
  })
);

export function useReportAusstehendeBewilligungenFbApi(): ReportApiComposables<
  GetReportAusstehendeBewilligungenFbRequest,
  ReportAusstehendeBewilligungenFbFormContext
> {
  return {
    getOpts: useGetReportAusstehendeBewilligungenFbOpts(),
    context: useGetReportAusstehendeBewilligungenFbFormContext(),
  };
}
