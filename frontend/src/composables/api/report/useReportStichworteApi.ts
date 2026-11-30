import type {
  GetReportStichworteRequest,
  ReportStichworteFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportStichworteControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportStichworteOpts,
  useContext: useGetReportStichworteFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportStichworteControllerApi,
    GetReportStichworteRequest,
    ReportStichworteFormContext
  >(ReportStichworteControllerApi, {
    getOpts: (api, req) => api.getReportStichworteRequestOpts(req),
    context: (api) => api.getReportStichworteFormContext(),
  })
);

export function useReportStichworteApi(): ReportApiComposables<
  GetReportStichworteRequest,
  ReportStichworteFormContext
> {
  return {
    getOpts: useGetReportStichworteOpts(),
    context: useGetReportStichworteFormContext(),
  };
}
