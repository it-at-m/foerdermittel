import type {
  CreateStichwortbereichRequest,
  DeleteStichwortbereichRequest,
  GetStichwortbereicheRequest,
  PagedModelStichwortbereichResponseDTO,
  StichwortbereichFormContext,
  StichwortbereichResponseDTO,
  UpdateStichwortbereichRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { StichwortbereichControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateStichwortbereich,
  useUpdate: useUpdateStichwortbereich,
  useGetAll: useGetStichwortbereiche,
  useDelete: useDeleteStichwortbereich,
  useContext: useGetStichwortbereichFormContext,
} = createAPIComposables<
  StichwortbereichControllerApi,
  CreateStichwortbereichRequest,
  UpdateStichwortbereichRequest,
  never,
  DeleteStichwortbereichRequest,
  GetStichwortbereicheRequest,
  StichwortbereichResponseDTO,
  PagedModelStichwortbereichResponseDTO,
  StichwortbereichFormContext
>(StichwortbereichControllerApi, {
  create: (api, req) => api.createStichwortbereich(req),
  update: (api, req) => api.updateStichwortbereich(req),
  getAll: (api, req) => api.getStichwortbereiche(req),
  delete: (api, req) => api.deleteStichwortbereich(req),
  context: (api) => api.getStichwortbereichFormContext(),
});

export function useStichwortbereichApi(): ApiComposables<
  StichwortbereichResponseDTO,
  StichwortbereichFormContext,
  CreateStichwortbereichRequest,
  StichwortbereichResponseDTO,
  UpdateStichwortbereichRequest,
  StichwortbereichResponseDTO,
  DeleteStichwortbereichRequest
> {
  return {
    getAll: useGetStichwortbereiche?.(),
    context: useGetStichwortbereichFormContext?.(),
    create: useCreateStichwortbereich?.(),
    update: useUpdateStichwortbereich?.(),
    delete: useDeleteStichwortbereich?.(),
  };
}
