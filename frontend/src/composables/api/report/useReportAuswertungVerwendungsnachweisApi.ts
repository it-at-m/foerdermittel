import type {
  GetReportAuswertungVerwendungsnachweisRequest,
  ReportAuswertungVerwendungsnachweisFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportAuswertungVerwendungsnachweisControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportAuswertungVerwendungsnachweisOpts,
  useContext: useGetReportAuswertungVerwendungsnachweisFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportAuswertungVerwendungsnachweisControllerApi,
    GetReportAuswertungVerwendungsnachweisRequest,
    ReportAuswertungVerwendungsnachweisFormContext
  >(ReportAuswertungVerwendungsnachweisControllerApi, {
    getOpts: (api, req) =>
      api.getReportAuswertungVerwendungsnachweisRequestOpts(req),

    context: (api) => api.getReportAuswertungVerwendungsnachweisFormContext(),
  })
);

export function useReportAuswertungVerwendungsnachweisApi(): ReportApiComposables<
  GetReportAuswertungVerwendungsnachweisRequest,
  ReportAuswertungVerwendungsnachweisFormContext
> {
  return {
    getOpts: useGetReportAuswertungVerwendungsnachweisOpts(),
    context: useGetReportAuswertungVerwendungsnachweisFormContext(),
  };
}
