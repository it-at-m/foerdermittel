import type {
    BewilligungFormContext,
    BewilligungResponseDTO,
    CreateBewilligungRequest,
    DeleteBewilligungRequest,
    GetBewilligungenRequest,
    PagedModelBewilligungResponseDTO,
    UpdateBewilligungRequest,
} from "@/apis/generated/foerdermittel-backend";
import type { ApiComposables } from "@/utils/composable-helper";

import { BewilligungControllerApi } from "@/apis/generated/foerdermittel-backend";
import { createAPIComposables } from "@/utils/composable-helper";

export const {
    useCreate: useCreateBewilligung,
    useUpdate: useUpdateBewilligung,
    useGetAll: useGetBewilligung,
    useDelete: useDeleteBewilligung,
    useContext: useGetBewilligungFormContext,
} = createAPIComposables<
    BewilligungControllerApi,
    CreateBewilligungRequest,
    UpdateBewilligungRequest,
    never,
    DeleteBewilligungRequest,
    GetBewilligungenRequest,
    BewilligungResponseDTO,
    PagedModelBewilligungResponseDTO,
    BewilligungFormContext
>(BewilligungControllerApi, {
    create: (api, req) => api.createBewilligung(req),
    update: (api, req) => api.updateBewilligung(req),
    getAll: (api, req) => api.getBewilligungen(req),
    delete: (api, req) => api.deleteBewilligung(req),
    context: (api) => api.getBewilligungFormContext(),
});

export function useBewilligungApi(): ApiComposables<
    BewilligungResponseDTO,
    BewilligungFormContext,
    CreateBewilligungRequest,
    BewilligungResponseDTO,
    UpdateBewilligungRequest,
    BewilligungResponseDTO,
    DeleteBewilligungRequest
> {
    return {
        getAll: useGetBewilligung?.(),
        context: useGetBewilligungFormContext?.(),
        create: useCreateBewilligung?.(),
        update: useUpdateBewilligung?.(),
        delete: useDeleteBewilligung?.(),
    };
}
