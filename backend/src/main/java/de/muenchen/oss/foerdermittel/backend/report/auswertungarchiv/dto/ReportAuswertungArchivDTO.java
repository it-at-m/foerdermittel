package de.muenchen.oss.foerdermittel.backend.report.auswertungarchiv.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReportAuswertungArchivDTO(

        String bez,
        String fb,
        String ua,
        String kurz,
        @Size(max = 30) String pstrasse,
        @Size(max = 30) String pname,
        @Size(max = 7) String projnr,
        Krisofp krisofp,
        @NotNull Boolean film,
        @NotNull Boolean filmohne,
        @NotNull Boolean offen,
        LocalDate planab,
        LocalDate spseit,
        @NotNull Boolean op,
        @NotNull Boolean mp,

        @NotNull ReportAuswertungArchivSort sort)

{
}
