package de.muenchen.oss.foerdermittel.backend.report.projektuebersicht.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReportProjektuebersichtDTO(@NotBlank String projnr, @NotNull Boolean notiz) {
}
