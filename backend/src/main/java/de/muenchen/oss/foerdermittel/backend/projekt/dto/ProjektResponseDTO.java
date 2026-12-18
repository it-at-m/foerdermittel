package de.muenchen.oss.foerdermittel.backend.projekt.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Baubeendet;
import de.muenchen.oss.foerdermittel.backend.projekt.Krhzweck;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.projekt.Psbauref;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjektResponseDTO(
        // Required fields
        @NotNull String id,
        @NotNull String projnr,
        @NotNull String uasUa,
        @NotNull Integer jahr,
        @NotNull Integer lfdnr1,
        @NotNull Integer lfdnr2,
        @NotNull BigDecimal fobFb,
        @NotNull String kurKurzbez,

        // Optional general information
        BigDecimal bezStadtbezirk,
        String krnKrhname,
        BigDecimal sgtSiedlungsgebiet,
        String pname,
        String pstrasse,
        String projart,
        Boolean refinanzierbar,
        Boolean kauf,
        String notizen,
        BigDecimal bpgBauprogramm,
        Krisofp krisofp,
        Krhzweck krhzweck,
        BigDecimal kripplatz,
        BigDecimal kigaplatz,
        BigDecimal hortplatz,

        // Baustand information
        String bauleitung,
        String bauleitungkontakt,
        LocalDate bauvergabe1,
        LocalDate baubeginn,
        LocalDate baumitteilung,
        LocalDate bauende,
        Baubeendet baubeendet,
        String psbaubuch,
        Psbauref psbauref,
        String psbaunr) {
}
