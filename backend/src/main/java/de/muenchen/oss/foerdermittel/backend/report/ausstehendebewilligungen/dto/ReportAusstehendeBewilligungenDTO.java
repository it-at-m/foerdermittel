package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.validation.LargerThanField;
import de.muenchen.oss.foerdermittel.backend.validation.SmallerThanField;
import de.muenchen.oss.foerdermittel.backend.validation.ValidateFieldRelations;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@ValidateFieldRelations
public record ReportAusstehendeBewilligungenDTO(

        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) @SmallerThanField(field = "jahrBis") Integer jahrVon,
        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) @LargerThanField(field = "jahrVon") Integer jahrBis,
        String sbl,
        String bez,
        String fb,
        String ua,
        String kurz,
        @Size(max = 30) String pstrasse,
        @Size(max = 30) String pname,
        @Size(max = 7) String projnr,
        @NotNull Boolean fag,
        @NotNull Boolean notiz,
        Krisofp krisofp,
        Antragstyp antragstyp)

{
}
