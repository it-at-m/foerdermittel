package de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public record ReportAuswertungVerwendungsnachweisDTO(

        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahr,
        @Min(1) @Max(12) @Digits(integer = 2, fraction = 0) Integer monat,
        String sbl,
        @Pattern(regexp = "^\\d*$") String bez,
        @Pattern(regexp = "^\\d*$") String fb,
        String ua,
        String krh,
        String pname,
        String pstrasse,
        String kurz,
        Boolean ohneschluss,
        Boolean notizen,
        Boolean fag,
        Boolean win,
        Krisofp krisofp,
        @Pattern(regexp = "^\\d*$") String sgt,
        @Pattern(regexp = "^\\d*$") String bpg,
        @NotNull ReportFormat type,
        ReportAuswertungVerwendungsnachweisSort sort

) {
}
