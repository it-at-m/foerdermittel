package de.muenchen.oss.foerdermittel.backend.report.auswertungprojekt.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportAuswertungProjekteDTO(
        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahr,

        String bez,
        String fb,
        String ua,
        String kurz,

        @Size(max = 30) String pstrasse,

        @Size(max = 30) String pname,

        String sgt,
        String sbl,
        String bpg,
        Krisofp krisofp,

        @NotNull Boolean kauf,
        @NotNull Boolean offen,
        @NotNull Boolean relevant,

        @NotNull ReportAuswertungProjekteSort sort,

        @NotNull ReportFormat type) {
}
