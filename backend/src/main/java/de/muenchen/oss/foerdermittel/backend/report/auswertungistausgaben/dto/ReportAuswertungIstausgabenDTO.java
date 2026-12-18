package de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportAuswertungIstausgabenDTO(

        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahr,
        String sbl,
        String bez,
        String fb,
        String ua,
        String kurz,
        @Size(max = 30) String pstrasse,
        @Size(max = 30) String pname,
        @Size(max = 7) String projnr,
        Krisofp krisofp,
        String krh,
        @NotNull Boolean fag,
        @NotNull Boolean offen,

        @NotNull ReportAuswertungIstausgabenSort sort)

{
}
