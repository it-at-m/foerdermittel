<template>
  <v-dialog
    :model-value="showDialog"
    v-bind="
      dialogMode === 'write'
        ? {
            maxWidth: dialogWidth,
            ...(dialogHeight !== undefined ? { height: dialogHeight } : {}),
          }
        : {}
    "
  >
    <confirm-card
      v-if="dialogMode === 'write'"
      :disable-confirm="!isFormSlotValid || !isDirty"
      :loading="loading"
      :title="dialogTitle"
      @cancel="requestCloseDialog"
      @confirm="saveItem"
    >
      <slot
        :input-display-mode="
          isEditing ? InputDisplayMode.EDIT : InputDisplayMode.CREATE
        "
        :item="activeItem"
        name="form"
        :update-validity="updateFormValidity"
      />
    </confirm-card>

    <confirm-card
      v-else-if="dialogMode === 'delete'"
      :confirm-icon="mdiTrashCan"
      :confirm-text="t('common.action.delete')"
      :loading="loading"
      :text="t('common.message.confirmDelete', [domainSingular])"
      :title="t('common.generics.delete', [domainSingular])"
      @cancel="closeDialog"
      @confirm="deleteItem"
    />
  </v-dialog>

  <unsaved-changes-dialog
    :loading="loading"
    :model-value="showUnsavedChangesDialog"
    @cancel="discardDialogChanges"
    @confirm="continueEditing"
  />

  <v-card class="d-flex flex-column fill-height w-100">
    <v-card-title class="pa-0">
      <v-row
        align-content="center"
        class="mb-4"
        justify="center"
      >
        <v-col class="d-flex align-center justify-end">
          <v-btn
            v-if="enableActions"
            :append-icon="mdiPlus"
            class="text-body-large"
            color="accent"
            :disabled="loading"
            :text="t('common.action.create')"
            variant="flat"
            @click="openCreate"
          />
        </v-col>
      </v-row>
    </v-card-title>
    <v-card-text class="d-flex flex-column flex-grow-1 pa-0 overflow-hidden">
      <filter-panel
        v-if="$slots['filter-form']"
        ref="filterPanelRef"
        class="flex-grow-0"
        :filter-default="filterDefault"
        :loading="loading"
      >
        <template #form="{ filter, updateValidity }">
          <slot
            :filter="filter"
            name="filter-form"
            :update-validity="updateValidity"
          />
        </template>
      </filter-panel>
      <div class="d-flex flex-column flex-grow-1 overflow-x-hidden">
        <v-data-table-server
          v-if="!$slots['filter-form'] || filterPanelFormRef"
          v-model:expanded="expanded"
          v-model:items-per-page="itemsPerPage"
          v-model:page="page"
          v-model:sort-by="sortBy"
          class="flex-grow-1 w-100"
          expand-strategy="single"
          fixed-header
          :headers="tableHeadersWithActions"
          :items="getAllData?.content"
          :items-length="getAllData?.page?.totalElements ?? 0"
          :loading="loading"
          :row-props="{
            class: expandable ? 'cursor-pointer hover-row' : 'cursor-auto',
          }"
          :search="search"
          :show-expand="expandable"
          @click:row="onRowClick"
          @update:options="refetchEntities"
        >
          <template #loading>
            <p>{{ t("common.message.loading", [domainPlural]) }}</p>
          </template>
          <template #no-data>
            <p>{{ t("common.message.noData", [domainPlural]) }}</p>
          </template>
          <!-- Static actions for edit and delete -->
          <template #[`item.actions`]="{ item }">
            <v-icon-btn
              class="mr-1"
              :icon="mdiPencil"
              @click.stop="openEdit(item)"
            />
            <v-icon-btn
              :icon="mdiDelete"
              @click.stop="openDelete(item)"
            />
          </template>
          <!-- Slot for rendering the expansion panel -->
          <template
            v-if="expandable"
            #expanded="{ item }"
          >
            <div class="pa-10">
              <slot
                :input-display-mode="InputDisplayMode.READ"
                :item="item"
                name="form"
                :update-validity="undefined"
              />
            </div>
          </template>
          <!-- Allow custom slots for other table columns -->
          <template
            v-for="(_, slotName) in $slots"
            :key="slotName"
            #[slotName]="slotProps"
          >
            <slot
              :name="slotName"
              v-bind="slotProps || {}"
            />
          </template>
        </v-data-table-server>
      </div>
    </v-card-text>
  </v-card>
</template>

<script
  setup
  lang="ts"
  generic="
    TGetResponse extends { id?: string },
    TContextResponse extends {},
    TCreateRequest extends {},
    TCreateResponse extends {},
    TUpdateRequest extends {},
    TUpdateResponse extends {},
    TDeleteRequest extends {}
  "
>
import type { ApiComposables } from "@/utils/composable-helper";
import type { Awaitable } from "@vueuse/core";
import type { DataTableHeader } from "vuetify/framework";

import { mdiDelete, mdiPencil, mdiPlus, mdiTrashCan } from "@mdi/js";
import { computed, onMounted, ref, useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import ConfirmCard from "@/components/common/ConfirmCard.vue";
import FilterPanel from "@/components/common/FilterPanel.vue";
import UnsavedChangesDialog from "@/components/common/UnsavedChangesDialog.vue";
import { useDirtyFlag } from "@/composables/useDirtyFlag";
import usePagination from "@/composables/usePagination";
import { STATUS_INDICATORS } from "@/constants";
import { useSnackbarStore } from "@/stores/snackbar";
import { DialogWidth } from "@/types/DialogWidth";
import { InputDisplayMode } from "@/types/InputDisplayMode";

const { t } = useI18n();

type DialogMode = "write" | "delete" | null;
const dialogMode = ref<DialogMode>(null);
const showDialog = computed(() => dialogMode.value !== null);

const {
  emptyItemTemplate,
  domainKey,
  loading: loadingProp = false,
  tableHeaders,
  api,
  enableActions = true,
  expandable = false,
  dialogWidth = DialogWidth.MEDIUM,
  dialogHeight,
  shouldLoadFormContext = false,
  handleCreate,
  handleUpdate,
  handleDelete,
  formRef,
} = defineProps<{
  emptyItemTemplate: TGetResponse;
  filterDefault?: Record<string, unknown>;
  domainKey: string;
  loading?: boolean;
  tableHeaders: Readonly<DataTableHeader<TGetResponse>>[];
  api: ApiComposables<
    TGetResponse,
    TContextResponse,
    TCreateRequest,
    TCreateResponse,
    TUpdateRequest,
    TUpdateResponse,
    TDeleteRequest
  >;
  enableActions?: boolean;
  expandable?: boolean;
  dialogWidth?: DialogWidth;
  dialogHeight?: string | number;
  shouldLoadFormContext?: boolean;
  handleCreate?: (item: TGetResponse) => Awaitable<boolean | void>;
  handleUpdate?: (item: TGetResponse) => Awaitable<boolean | void>;
  handleDelete?: (id: string) => Awaitable<boolean | void>;
  formRef?: { validate: () => unknown } | null | undefined;
}>();

const loading = computed(
  () =>
    loadingProp ||
    api.getAll?.loading.value ||
    api.context?.loading.value ||
    api.create?.loading.value ||
    api.update?.loading.value ||
    api.delete?.loading.value
);

const getAllData = computed(() => {
  return api.getAll?.data.value;
});

const { page, itemsPerPage, sortBy, pageable } = usePagination(
  computed(() => api.getAll?.data.value?.page?.totalPages)
);

type FilterPanelType = InstanceType<typeof FilterPanel>;
const filterPanelFormRef = useTemplateRef<FilterPanelType>("filterPanelRef");

const appliedFilter = computed(
  () => filterPanelFormRef.value?.appliedFilter ?? {}
);

const search = computed(() => filterPanelFormRef.value?.search ?? "");

const snackbarStore = useSnackbarStore();

const domainSingular = computed(() => t(domainKey));
const domainPlural = computed(() => t(domainKey, 2));

const dialogTitle = computed(() => {
  return isEditing.value
    ? t("common.generics.update", [domainSingular.value])
    : t("common.generics.create", [domainSingular.value]);
});

const tableHeadersWithActions = computed(() => [
  ...tableHeaders,
  enableActions
    ? ({
        title: t("common.word.action", { count: 2 }),
        value: "actions",
        width: "100",
        align: "center",
        cellProps: { class: "text-no-wrap" },
      } satisfies DataTableHeader<TGetResponse>)
    : {},
]);

const {
  currentValue: activeItem,
  isDirty,
  showUnsavedChangesDialog,
  reset,
  track,
  requestClose,
  continueEditing,
  continuePendingNavigation,
  discardChanges,
} = useDirtyFlag<TGetResponse>(
  emptyItemTemplate,
  computed(() => dialogMode.value === "write")
);
const isEditing = computed<boolean>(() => !!activeItem.value.id);

const isFormSlotValid = ref(false);

const expanded = ref<string[]>([]);

// --- Lifecycle Handlers ---

onMounted(async () => {
  await loadFormContext();
});

// --- Functions ---

const onRowClick = (event: MouseEvent, { item }: { item: TGetResponse }) => {
  if (expandable) {
    const target = event.target as HTMLElement;

    // Ignore clicks on action buttons and other interactive elements.
    if (target.closest("button, a, input, textarea, select, [role='button']")) {
      return;
    }

    // Ignore the built-in Vuetify expand button.
    if (target.closest(".v-data-table__expand-icon")) {
      return;
    }

    if (!item.id) return;

    if (expanded.value.includes(item.id)) {
      expanded.value = [];
    } else {
      expanded.value = [item.id];
    }
  }
};

const loadFormContext = async () => {
  if (shouldLoadFormContext) {
    await api.context?.call();
  }
};

const refetchEntities = async () => {
  await api.getAll?.call({
    ...appliedFilter.value,
    ...pageable.value,
  });
};

const updateFormValidity = (valid: boolean | null) => {
  isFormSlotValid.value = !!valid;
};

const openCreate = () => {
  expanded.value = [];
  track(emptyItemTemplate);
  isFormSlotValid.value = false;
  dialogMode.value = "write";
};

const openEdit = (item: TGetResponse) => {
  expanded.value = [];
  track(item);
  isFormSlotValid.value = false;
  dialogMode.value = "write";
};

const openDelete = (item: TGetResponse) => {
  reset(item);
  isFormSlotValid.value = false;
  dialogMode.value = "delete";
};

const onSuccess = async (msg: string) => {
  snackbarStore.push({
    text: msg,
    color: STATUS_INDICATORS.SUCCESS,
  });
  closeDialog();
  await refetchEntities();
  await loadFormContext();
};

const onFailure = async (msg: string) => {
  await loadFormContext();
  await formRef?.validate();
  snackbarStore.push({
    text: msg,
    color: STATUS_INDICATORS.ERROR,
  });
};

const saveItem = async () => {
  if (isEditing.value && activeItem.value.id) {
    const updateResult = await handleUpdate?.(activeItem.value);
    if (updateResult ?? !api.update?.error.value) {
      await onSuccess(t("common.message.updated", [t(domainKey)]));
    } else {
      await onFailure(t("common.message.updatedError", [t(domainKey)]));
    }
  } else {
    const createResult = await handleCreate?.(activeItem.value);
    if (createResult ?? !api.create?.error.value) {
      await onSuccess(t("common.message.created", [t(domainKey)]));
    } else {
      await onFailure(t("common.message.createdError", [t(domainKey)]));
    }
  }
};

const deleteItem = async () => {
  if (!activeItem.value.id) return;
  const deleteResult = await handleDelete?.(activeItem.value.id);
  if (deleteResult ?? !api.delete?.error.value) {
    await onSuccess(t("common.message.deleted", [t(domainKey)]));
  } else {
    await onFailure(t("common.message.deletedError", [t(domainKey)]));
  }
};

const closeDialog = () => {
  dialogMode.value = null;
  reset();
  continuePendingNavigation();
};

const requestCloseDialog = () => {
  requestClose(closeDialog);
};

const discardDialogChanges = () => {
  dialogMode.value = null;
  discardChanges();
};

</script>

<style scoped>
:deep(table) {
  table-layout: fixed;
}
:deep(.hover-row:hover) {
  background: rgba(var(--v-theme-on-surface), var(--v-hover-opacity));
}
</style>
