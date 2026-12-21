package de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungprojekt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReportBewilligungAuszahlungProjektDTO(@NotBlank String projnr, @NotNull Boolean erfolgt) {
}
