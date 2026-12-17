package de.muenchen.oss.foerdermittel.backend.report.projekteubersichtms.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public record ReportProjektuebersichtMsDTO(

        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahr,
        String sbl,
        @Pattern(regexp = "^\\d*$") String bez,
        @Pattern(regexp = "^\\d*$") String fb,
        String ua,
        String kurz,
        @NotNull Boolean offen,
        @NotNull Boolean vn,
        Krisofp krisofp,
        @Pattern(regexp = "^\\d*$") String sgt,
        @Pattern(regexp = "^\\d*$") String bpg,
        @NotNull ReportFormat type,
        @NotNull ReportProjektuebersichtMsSort sort) {

}
