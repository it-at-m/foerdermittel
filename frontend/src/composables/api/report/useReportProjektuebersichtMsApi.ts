import type {
  GetReportProjektuebersichtMsRequest,
  ReportProjektuebersichtMsFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportProjektuebersichtMsControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportProjektuebersichtMsOpts,
  useContext: useGetReportProjektuebersichtMsFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportProjektuebersichtMsControllerApi,
    GetReportProjektuebersichtMsRequest,
    ReportProjektuebersichtMsFormContext
  >(ReportProjektuebersichtMsControllerApi, {
    getOpts: (api, req) => api.getReportProjektuebersichtMsRequestOpts(req),
    context: (api) => api.getReportProjektuebersichtMsFormContext(),
  })
);

export function useReportProjektuebersichtMsApi(): ReportApiComposables<
  GetReportProjektuebersichtMsRequest,
  ReportProjektuebersichtMsFormContext
> {
  return {
    getOpts: useGetReportProjektuebersichtMsOpts(),
    context: useGetReportProjektuebersichtMsFormContext(),
  };
}
