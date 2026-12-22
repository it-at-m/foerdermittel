import type {
  GetReportBewilligungAuszahlungVergleichRequest,
  ReportBewilligungAuszahlungVergleichFormContext,
} from "@/apis/generated/foerdermittel-backend";
import type { ReportApiComposables } from "@/utils/composable-helper";

import { ReportBewilligungAuszahlungVergleichControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createReportAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useGetOpts: useGetReportBewilligungAuszahlungVergleichOpts,
  useContext: useGetReportBewilligungAuszahlungVergleichFormContext,
} = requireComposables(
  createReportAPIComposables<
    ReportBewilligungAuszahlungVergleichControllerApi,
    GetReportBewilligungAuszahlungVergleichRequest,
    ReportBewilligungAuszahlungVergleichFormContext
  >(ReportBewilligungAuszahlungVergleichControllerApi, {
    getOpts: (api, req) =>
      api.getReportBewilligungAuszahlungVergleichRequestOpts(req),
    context: (api) => api.getReportBewilligungAuszahlungVergleichFormContext(),
  })
);

export function useReportBewilligungAuszahlungVergleichApi(): ReportApiComposables<
  GetReportBewilligungAuszahlungVergleichRequest,
  ReportBewilligungAuszahlungVergleichFormContext
> {
  return {
    getOpts: useGetReportBewilligungAuszahlungVergleichOpts(),
    context: useGetReportBewilligungAuszahlungVergleichFormContext(),
  };
}
