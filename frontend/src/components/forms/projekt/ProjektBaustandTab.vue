<template>
  <v-row />
</template>

<script setup lang="ts">
import type {
  ProjektFormContext,
  ProjektResponseDTO,
} from "@/apis/generated/foerdermittel-backend";
import type { InputDisplayMode } from "@/types/InputDisplayMode";
import type { DeepReadonly } from "vue";

defineModel<Partial<ProjektResponseDTO>>({ required: true });
defineProps<{
  projektFormContext: DeepReadonly<ProjektFormContext>;
  displayMode: InputDisplayMode;
}>();
</script>
