import type {
  BauleitungFormContext,
  BauleitungResponseDTO,
  CreateBauleitungRequest,
  DeleteBauleitungRequest,
  GetBauleitungenRequest,
  PagedModelBauleitungResponseDTO,
  UpdateBauleitungRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { BauleitungControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
  useCreate: useCreateBauleitung,
  useUpdate: useUpdateBauleitung,
  useGetAll: useGetBauleitungen,
  useDelete: useDeleteBauleitung,
  useContext: useGetBauleitungFormContext,
} = createAPIComposables<
  BauleitungControllerApi,
  CreateBauleitungRequest,
  UpdateBauleitungRequest,
  never,
  DeleteBauleitungRequest,
  GetBauleitungenRequest,
  BauleitungResponseDTO,
  PagedModelBauleitungResponseDTO,
  BauleitungFormContext
>(BauleitungControllerApi, {
  create: (api, req) => api.createBauleitung(req),
  update: (api, req) => api.updateBauleitung(req),
  getAll: (api, req) => api.getBauleitungen(req),
  delete: (api, req) => api.deleteBauleitung(req),
  context: (api) => api.getBauleitungFormContext(),
});

export function useBauleitungApi(): ApiComposables<
  BauleitungResponseDTO,
  BauleitungFormContext,
  CreateBauleitungRequest,
  BauleitungResponseDTO,
  UpdateBauleitungRequest,
  BauleitungResponseDTO,
  DeleteBauleitungRequest
> {
  return {
    getAll: useGetBauleitungen?.(),
    context: useGetBauleitungFormContext?.(),
    create: useCreateBauleitung?.(),
    update: useUpdateBauleitung?.(),
    delete: useDeleteBauleitung?.(),
  };
}
