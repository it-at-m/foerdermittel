import type {
  CreateUnterabschnittRequest,
  DeleteUnterabschnittRequest,
  GetUnterabschnitteRequest,
  PagedModelUnterabschnittResponseDTO,
  UnterabschnittFormContext,
  UnterabschnittResponseDTO,
  UpdateUnterabschnittRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { UnterabschnittControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateUnterabschnitt,
  useUpdate: useUpdateUnterabschnitt,
  useGetAll: useGetUnterabschnitte,
  useDelete: useDeleteUnterabschnitt,
  useContext: useGetUnterabschnittFormContext,
} = createAPIComposables<
  UnterabschnittControllerApi,
  CreateUnterabschnittRequest,
  UpdateUnterabschnittRequest,
  never,
  DeleteUnterabschnittRequest,
  GetUnterabschnitteRequest,
  UnterabschnittResponseDTO,
  PagedModelUnterabschnittResponseDTO,
  UnterabschnittFormContext
>(UnterabschnittControllerApi, {
  create: (api, req) => api.createUnterabschnitt(req),
  update: (api, req) => api.updateUnterabschnitt(req),
  getAll: (api, req) => api.getUnterabschnitte(req),
  delete: (api, req) => api.deleteUnterabschnitt(req),
  context: (api) => api.getUnterabschnittFormContext(),
});

export function useUnterabschnittApi(): ApiComposables<
  UnterabschnittResponseDTO,
  UnterabschnittFormContext,
  CreateUnterabschnittRequest,
  UnterabschnittResponseDTO,
  UpdateUnterabschnittRequest,
  UnterabschnittResponseDTO,
  DeleteUnterabschnittRequest
> {
  return {
    getAll: useGetUnterabschnitte?.(),
    context: useGetUnterabschnittFormContext?.(),
    create: useCreateUnterabschnitt?.(),
    update: useUpdateUnterabschnitt?.(),
    delete: useDeleteUnterabschnitt?.(),
  };
}
