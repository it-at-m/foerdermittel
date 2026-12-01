import type {
  CreateKrankenhausRequest,
  DeleteKrankenhausRequest,
  GetKrankenhaeuserRequest,
  KrankenhausFormContext,
  KrankenhausResponseDTO,
  PagedModelKrankenhausResponseDTO,
  UpdateKrankenhausRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { KrankenhausControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateKrankenhaus,
  useUpdate: useUpdateKrankenhaus,
  useGetAll: useGetKrankenhaeuser,
  useDelete: useDeleteKrankenhaus,
  useContext: useGetKrankenhausFormContext,
} = createAPIComposables<
  KrankenhausControllerApi,
  CreateKrankenhausRequest,
  UpdateKrankenhausRequest,
  never,
  DeleteKrankenhausRequest,
  GetKrankenhaeuserRequest,
  KrankenhausResponseDTO,
  PagedModelKrankenhausResponseDTO,
  KrankenhausFormContext
>(KrankenhausControllerApi, {
  create: (api, req) => api.createKrankenhaus(req),
  update: (api, req) => api.updateKrankenhaus(req),
  getAll: (api, req) => api.getKrankenhaeuser(req),
  delete: (api, req) => api.deleteKrankenhaus(req),
  context: (api) => api.getKrankenhausFormContext(),
});

export function useKrankenhausApi(): ApiComposables<
  KrankenhausResponseDTO,
  KrankenhausFormContext,
  CreateKrankenhausRequest,
  KrankenhausResponseDTO,
  UpdateKrankenhausRequest,
  KrankenhausResponseDTO,
  DeleteKrankenhausRequest
> {
  return {
    getAll: useGetKrankenhaeuser?.(),
    context: useGetKrankenhausFormContext?.(),
    create: useCreateKrankenhaus?.(),
    update: useUpdateKrankenhaus?.(),
    delete: useDeleteKrankenhaus?.(),
  };
}
