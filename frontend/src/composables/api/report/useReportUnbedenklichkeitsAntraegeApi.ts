import type {
  GetReportUnbedenklichkeitsAntraegeRequest,
  ReportUnbedenklichkeitsAntraegeFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportUnbedenklichkeitsAntraegeControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportUnbedenklichkeitsAntraegeOpts,
  useContext: useGetReportUnbedenklichkeitsAntraegeFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportUnbedenklichkeitsAntraegeControllerApi,
    GetReportUnbedenklichkeitsAntraegeRequest,
    ReportUnbedenklichkeitsAntraegeFormContext
  >(ReportUnbedenklichkeitsAntraegeControllerApi, {
    getOpts: (api, req) =>
      api.getReportUnbedenklichkeitsAntraegeRequestOpts(req),

    context: (api) => api.getReportUnbedenklichkeitsAntraegeFormContext(),
  })
);

export function useReportUnbedenklichkeitsAntraegeApi(): ReportApiComposables<
  GetReportUnbedenklichkeitsAntraegeRequest,
  ReportUnbedenklichkeitsAntraegeFormContext
> {
  return {
    getOpts: useGetReportUnbedenklichkeitsAntraegeOpts(),
    context: useGetReportUnbedenklichkeitsAntraegeFormContext(),
  };
}
