import type {
  CreateStadtbezirkRequest,
  DeleteStadtbezirkRequest,
  GetStadtbezirkeRequest,
  PagedModelStadtbezirkResponseDTO,
  StadtbezirkFormContext,
  StadtbezirkResponseDTO,
  UpdateStadtbezirkRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { StadtbezirkControllerApi } from "@/apis/generated/foerdermittel-backend";
import {
  createAPIComposables,
  requireComposables,
} from "@/utils/composable-helper";

export const {
  useCreate: useCreateStadtbezirk,
  useUpdate: useUpdateStadtbezirk,
  useGetAll: useGetStadtbezirke,
  useDelete: useDeleteStadtbezirk,
  useContext: useGetStadtbezirkFormContext,
} = requireComposables(
  createAPIComposables<
    StadtbezirkControllerApi,
    CreateStadtbezirkRequest,
    UpdateStadtbezirkRequest,
    never,
    DeleteStadtbezirkRequest,
    GetStadtbezirkeRequest,
    StadtbezirkResponseDTO,
    PagedModelStadtbezirkResponseDTO,
    StadtbezirkFormContext
  >(StadtbezirkControllerApi, {
    create: (api, req) => api.createStadtbezirk(req),
    update: (api, req) => api.updateStadtbezirk(req),
    getAll: (api, req) => api.getStadtbezirke(req),
    delete: (api, req) => api.deleteStadtbezirk(req),
    context: (api) => api.getStadtbezirkFormContext(),
  })
);

export function useStadtbezirkApi(): ApiComposables<
  StadtbezirkResponseDTO,
  StadtbezirkFormContext,
  CreateStadtbezirkRequest,
  StadtbezirkResponseDTO,
  UpdateStadtbezirkRequest,
  StadtbezirkResponseDTO,
  DeleteStadtbezirkRequest
> {
  return {
    getAll: useGetStadtbezirke(),
    context: useGetStadtbezirkFormContext(),
    create: useCreateStadtbezirk(),
    update: useUpdateStadtbezirk(),
    delete: useDeleteStadtbezirk(),
  };
}
