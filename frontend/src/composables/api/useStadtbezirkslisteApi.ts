import type {
  CreateListennameRequest,
  DeleteListennameRequest,
  GetStadtbezirklistenRequest,
  PagedModelStadtbezirkslisteResponseDTO,
  StadtbezirkslisteFormContext,
  StadtbezirkslisteResponseDTO,
  UpdateListennameRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { StadtbezirkslisteControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateListenname,
  useUpdate: useUpdateListenname,
  useGetAll: useGetStadtbezirkslisten,
  useDelete: useDeleteStadtbezirksliste,
  useContext: useGetStadtbezirkslisteFormContext,
} = createAPIComposables<
  StadtbezirkslisteControllerApi,
  CreateListennameRequest,
  UpdateListennameRequest,
  never,
  DeleteListennameRequest,
  GetStadtbezirklistenRequest,
  StadtbezirkslisteResponseDTO,
  PagedModelStadtbezirkslisteResponseDTO,
  StadtbezirkslisteFormContext
>(StadtbezirkslisteControllerApi, {
  create: (api, req) => api.createListenname(req),
  update: (api, req) => api.updateListenname(req),
  getAll: (api, req) => api.getStadtbezirklisten(req),
  delete: (api, req) => api.deleteListenname(req),
  context: (api) => api.getStadtbezirkslisteFormContext(),
});

export function useStadtbezirkslisteApi(): ApiComposables<
  StadtbezirkslisteResponseDTO,
  StadtbezirkslisteFormContext,
  CreateListennameRequest,
  StadtbezirkslisteResponseDTO,
  UpdateListennameRequest,
  StadtbezirkslisteResponseDTO,
  DeleteListennameRequest
> {
  return {
    getAll: useGetStadtbezirkslisten?.(),
    context: useGetStadtbezirkslisteFormContext?.(),
    create: useCreateListenname?.(),
    update: useUpdateListenname?.(),
    delete: useDeleteStadtbezirksliste?.(),
  };
}
