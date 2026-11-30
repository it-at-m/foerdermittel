import type {
  CreateSiedlungsgebietRequest,
  DeleteSiedlungsgebietRequest,
  GetSiedlungsgebieteRequest,
  PagedModelSiedlungsgebietResponseDTO,
  SiedlungsgebietFormContext,
  SiedlungsgebietResponseDTO,
  UpdateSiedlungsgebietRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { SiedlungsgebietControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateSiedlungsgebiet,
  useUpdate: useUpdateSiedlungsgebiet,
  useGetAll: useGetSiedlungsgebiete,
  useDelete: useDeleteSiedlungsgebiet,
  useContext: useGetSiedlungsgebietFormContext,
} = createAPIComposables<
  SiedlungsgebietControllerApi,
  CreateSiedlungsgebietRequest,
  UpdateSiedlungsgebietRequest,
  never,
  DeleteSiedlungsgebietRequest,
  GetSiedlungsgebieteRequest,
  SiedlungsgebietResponseDTO,
  PagedModelSiedlungsgebietResponseDTO,
  SiedlungsgebietFormContext
>(SiedlungsgebietControllerApi, {
  create: (api, req) => api.createSiedlungsgebiet(req),
  update: (api, req) => api.updateSiedlungsgebiet(req),
  getAll: (api, req) => api.getSiedlungsgebiete(req),
  delete: (api, req) => api.deleteSiedlungsgebiet(req),
  context: (api) => api.getSiedlungsgebietFormContext(),
});

export function useSiedlungsgebietApi(): ApiComposables<
  SiedlungsgebietResponseDTO,
  SiedlungsgebietFormContext,
  CreateSiedlungsgebietRequest,
  SiedlungsgebietResponseDTO,
  UpdateSiedlungsgebietRequest,
  SiedlungsgebietResponseDTO,
  DeleteSiedlungsgebietRequest
> {
  return {
    getAll: useGetSiedlungsgebiete?.(),
    context: useGetSiedlungsgebietFormContext?.(),
    create: useCreateSiedlungsgebiet?.(),
    update: useUpdateSiedlungsgebiet?.(),
    delete: useDeleteSiedlungsgebiet?.(),
  };
}
