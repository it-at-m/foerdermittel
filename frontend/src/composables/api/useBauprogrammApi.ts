import type {
  BauprogrammFormContext,
  BauprogrammResponseDTO,
  CreateBauprogrammRequest,
  DeleteBauprogrammRequest,
  GetBauprogrammeRequest,
  PagedModelBauprogrammResponseDTO,
  UpdateBauprogrammRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { BauprogrammControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateBauprogramm,
  useUpdate: useUpdateBauprogramm,
  useGetAll: useGetBauprogramme,
  useDelete: useDeleteBauprogramm,
  useContext: useGetBauprogrammFormContext,
} = createAPIComposables<
  BauprogrammControllerApi,
  CreateBauprogrammRequest,
  UpdateBauprogrammRequest,
  never,
  DeleteBauprogrammRequest,
  GetBauprogrammeRequest,
  BauprogrammResponseDTO,
  PagedModelBauprogrammResponseDTO,
  BauprogrammFormContext
>(BauprogrammControllerApi, {
  create: (api, req) => api.createBauprogramm(req),
  update: (api, req) => api.updateBauprogramm(req),
  getAll: (api, req) => api.getBauprogramme(req),
  delete: (api, req) => api.deleteBauprogramm(req),
  context: (api) => api.getBauprogrammFormContext(),
});

export function useBauprogrammApi(): ApiComposables<
  BauprogrammResponseDTO,
  BauprogrammFormContext,
  CreateBauprogrammRequest,
  BauprogrammResponseDTO,
  UpdateBauprogrammRequest,
  BauprogrammResponseDTO,
  DeleteBauprogrammRequest
> {
  return {
    getAll: useGetBauprogramme?.(),
    context: useGetBauprogrammFormContext?.(),
    create: useCreateBauprogramm?.(),
    update: useUpdateBauprogramm?.(),
    delete: useDeleteBauprogramm?.(),
  };
}
