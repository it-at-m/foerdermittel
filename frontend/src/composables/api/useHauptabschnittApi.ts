import type {
  CreateHauptabschnittRequest,
  DeleteHauptabschnittRequest,
  GetHauptabschnitteRequest,
  HauptabschnittFormContext,
  HauptabschnittResponseDTO,
  PagedModelHauptabschnittResponseDTO,
  UpdateHauptabschnittRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { HauptabschnittControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateHauptabschnitt,
  useUpdate: useUpdateHauptabschnitt,
  useGetAll: useGetHauptabschnitte,
  useDelete: useDeleteHauptabschnitt,
  useContext: useGetHauptabschnittFormContext,
} = createAPIComposables<
  HauptabschnittControllerApi,
  CreateHauptabschnittRequest,
  UpdateHauptabschnittRequest,
  never,
  DeleteHauptabschnittRequest,
  GetHauptabschnitteRequest,
  HauptabschnittResponseDTO,
  PagedModelHauptabschnittResponseDTO,
  HauptabschnittFormContext
>(HauptabschnittControllerApi, {
  create: (api, req) => api.createHauptabschnitt(req),
  update: (api, req) => api.updateHauptabschnitt(req),
  getAll: (api, req) => api.getHauptabschnitte(req),
  delete: (api, req) => api.deleteHauptabschnitt(req),
  context: (api) => api.getHauptabschnittFormContext(),
});

export function useHauptabschnittApi(): ApiComposables<
  HauptabschnittResponseDTO,
  HauptabschnittFormContext,
  CreateHauptabschnittRequest,
  HauptabschnittResponseDTO,
  UpdateHauptabschnittRequest,
  HauptabschnittResponseDTO,
  DeleteHauptabschnittRequest
> {
  return {
    getAll: useGetHauptabschnitte?.(),
    context: useGetHauptabschnittFormContext?.(),
    create: useCreateHauptabschnitt?.(),
    update: useUpdateHauptabschnitt?.(),
    delete: useDeleteHauptabschnitt?.(),
  };
}
