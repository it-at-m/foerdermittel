import type {
  GetReportVorzeitigerBaubeginnRequest,
  ReportVorzeitigerBaubeginnFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportVorzeitigerBaubeginnControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportVorzeitigerBaubeginnOpts,
  useContext: useGetReportVorzeitigerBaubeginnFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportVorzeitigerBaubeginnControllerApi,
    GetReportVorzeitigerBaubeginnRequest,
    ReportVorzeitigerBaubeginnFormContext
  >(ReportVorzeitigerBaubeginnControllerApi, {
    getOpts: (api, req) => api.getReportVorzeitigerBaubeginnRequestOpts(req),

    context: (api) => api.getReportVorzeitigerBaubeginnFormContext(),
  })
);

export function useReportVorzeitigerBaubeginnApi(): ReportApiComposables<
  GetReportVorzeitigerBaubeginnRequest,
  ReportVorzeitigerBaubeginnFormContext
> {
  return {
    getOpts: useGetReportVorzeitigerBaubeginnOpts(),
    context: useGetReportVorzeitigerBaubeginnFormContext(),
  };
}
