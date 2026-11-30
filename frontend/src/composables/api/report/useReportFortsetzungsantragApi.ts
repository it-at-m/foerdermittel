import type {
  GetReportFortsetzungsantragRequest,
  ReportFortsetzungsantragFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportFortsetzungsantragControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportFortsetzungsantragOpts,
  useContext: useGetReportFortsetzungsantragFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportFortsetzungsantragControllerApi,
    GetReportFortsetzungsantragRequest,
    ReportFortsetzungsantragFormContext
  >(ReportFortsetzungsantragControllerApi, {
    getOpts: (api, req) => api.getReportFortsetzungsantragRequestOpts(req),
    context: (api) => api.getReportFortsetzungsantragFormContext(),
  })
);

export function useReportFortsetzungsantragApi(): ReportApiComposables<
  GetReportFortsetzungsantragRequest,
  ReportFortsetzungsantragFormContext
> {
  return {
    getOpts: useGetReportFortsetzungsantragOpts(),
    context: useGetReportFortsetzungsantragFormContext(),
  };
}
