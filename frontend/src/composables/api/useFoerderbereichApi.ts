import type {
  CreateFoerderbereichRequest,
  DeleteFoerderbereichRequest,
  FoerderbereichFormContext,
  FoerderbereichResponseDTO,
  GetFoerderbereicheRequest,
  PagedModelFoerderbereichResponseDTO,
  UpdateFoerderbereichRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { FoerderbereichControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateFoerderbereich,
  useUpdate: useUpdateFoerderbereich,
  useGetAll: useGetFoerderbereiche,
  useDelete: useDeleteFoerderbereich,
  useContext: useGetFoerderbereichFormContext,
} = createAPIComposables<
  FoerderbereichControllerApi,
  CreateFoerderbereichRequest,
  UpdateFoerderbereichRequest,
  never,
  DeleteFoerderbereichRequest,
  GetFoerderbereicheRequest,
  FoerderbereichResponseDTO,
  PagedModelFoerderbereichResponseDTO,
  FoerderbereichFormContext
>(FoerderbereichControllerApi, {
  create: (api, req) => api.createFoerderbereich(req),
  update: (api, req) => api.updateFoerderbereich(req),
  getAll: (api, req) => api.getFoerderbereiche(req),
  delete: (api, req) => api.deleteFoerderbereich(req),
  context: (api) => api.getFoerderbereichFormContext(),
});

export function useFoerderbereichApi(): ApiComposables<
  FoerderbereichResponseDTO,
  FoerderbereichFormContext,
  CreateFoerderbereichRequest,
  FoerderbereichResponseDTO,
  UpdateFoerderbereichRequest,
  FoerderbereichResponseDTO,
  DeleteFoerderbereichRequest
> {
  return {
    getAll: useGetFoerderbereiche?.(),
    context: useGetFoerderbereichFormContext?.(),
    create: useCreateFoerderbereich?.(),
    update: useUpdateFoerderbereich?.(),
    delete: useDeleteFoerderbereich?.(),
  };
}
