import type {
  GetReportKinderbetreuungseinrichtungenRequest,
  ReportKinderbetreuungseinrichtungenFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportKinderbetreuungseinrichtungenControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportKinderbetreuungseinrichtungenOpts,
  useContext: useGetReportKinderbetreuungseinrichtungenFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportKinderbetreuungseinrichtungenControllerApi,
    GetReportKinderbetreuungseinrichtungenRequest,
    ReportKinderbetreuungseinrichtungenFormContext
  >(ReportKinderbetreuungseinrichtungenControllerApi, {
    getOpts: (api, req) =>
      api.getReportKinderbetreuungseinrichtungenRequestOpts(req),

    context: (api) => api.getReportKinderbetreuungseinrichtungenFormContext(),
  })
);

export function useReportKinderbetreuungseinrichtungenApi(): ReportApiComposables<
  GetReportKinderbetreuungseinrichtungenRequest,
  ReportKinderbetreuungseinrichtungenFormContext
> {
  return {
    getOpts: useGetReportKinderbetreuungseinrichtungenOpts(),
    context: useGetReportKinderbetreuungseinrichtungenFormContext(),
  };
}
