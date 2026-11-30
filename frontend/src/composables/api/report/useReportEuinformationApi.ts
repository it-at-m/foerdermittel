import type {
  GetReportEuinformationenRequest,
  ReportEuinformationFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportEuinformationControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportEuinformationOpts,
  useContext: useGetReportEuinformationFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportEuinformationControllerApi,
    GetReportEuinformationenRequest,
    ReportEuinformationFormContext
  >(ReportEuinformationControllerApi, {
    getOpts: (api, req) => api.getReportEuinformationenRequestOpts(req),
    context: (api) => api.getReportEuinformationenFormContext(),
  })
);

export function useReportEuinformationApi(): ReportApiComposables<
  GetReportEuinformationenRequest,
  ReportEuinformationFormContext
> {
  return {
    getOpts: useGetReportEuinformationOpts(),
    context: useGetReportEuinformationFormContext(),
  };
}
