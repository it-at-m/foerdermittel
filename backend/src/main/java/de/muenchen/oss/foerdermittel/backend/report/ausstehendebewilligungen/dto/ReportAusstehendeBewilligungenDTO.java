package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.auswertungarchiv.dto.ReportAuswertungArchivSort;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReportAusstehendeBewilligungenDTO(

        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahrVon,
        @Min(1970) @Max(2100) @Digits(integer = 4, fraction = 0) Integer jahrBis,
        String sbl,
        String bez,
        String fb,
        String ua,
        String kurz,
        @Size(max = 30) String pstrasse,
        @Size(max = 30) String pname,
        @Size(max = 7) String projnr,
        boolean fag,
        boolean notiz,
        Krisofp krisofp,
        Antragstyp antragstyp)

{
}
