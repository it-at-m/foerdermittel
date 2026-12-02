import type {
  ArchivFormContext,
  ArchivResponseDTO,
  CreateArchivRequest,
  DeleteArchivRequest,
  GetArchiveintraegeRequest,
  PagedModelArchivResponseDTO,
  UpdateArchivRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { ArchivControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateArchiv,
  useUpdate: useUpdateArchiv,
  useGetAll: useGetArchiv,
  useDelete: useDeleteArchiv,
  useContext: useGetArchivFormContext,
} = createAPIComposables<
  ArchivControllerApi,
  CreateArchivRequest,
  UpdateArchivRequest,
  never,
  DeleteArchivRequest,
  GetArchiveintraegeRequest,
  ArchivResponseDTO,
  PagedModelArchivResponseDTO,
  ArchivFormContext
>(ArchivControllerApi, {
  create: (api, req) => api.createArchiv(req),
  update: (api, req) => api.updateArchiv(req),
  getAll: (api, req) => api.getArchiveintraege(req),
  delete: (api, req) => api.deleteArchiv(req),
  context: (api) => api.getArchivFormContext(),
});

export function useArchivApi(): ApiComposables<
  ArchivResponseDTO,
  ArchivFormContext,
  CreateArchivRequest,
  ArchivResponseDTO,
  UpdateArchivRequest,
  ArchivResponseDTO,
  DeleteArchivRequest
> {
  return {
    getAll: useGetArchiv?.(),
    context: useGetArchivFormContext?.(),
    create: useCreateArchiv?.(),
    update: useUpdateArchiv?.(),
    delete: useDeleteArchiv?.(),
  };
}
