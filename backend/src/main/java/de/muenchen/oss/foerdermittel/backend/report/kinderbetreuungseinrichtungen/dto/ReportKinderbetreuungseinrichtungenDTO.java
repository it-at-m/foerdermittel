package de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungseinrichtungen.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.validation.ValidateFieldRelations;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@ValidateFieldRelations
public record ReportKinderbetreuungseinrichtungenDTO(
        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahr,
        String sbl,
        String bez,
        String fb,
        String ua,
        String kurz,
        @Size(max = 30) String pstrasse,
        @Size(max = 30) String pname,
        Krisofp krisofp,
        @NotNull Boolean offen,
        @NotNull ReportKinderbetreuungseinrichtungenSort sort,
        @NotNull ReportFormat type) {
}
