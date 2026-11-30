package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Kostenrichtwert;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Zuwendungsart;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungResponseDTO(
        @NotNull String id,
        @NotNull BigDecimal antId,
        LocalDate antragsdatum,
        @NotNull Antragstyp antragstyp,
        @NotNull BigDecimal zwfkosten,
        @NotNull BigDecimal asuZ,
        @NotNull BigDecimal asuD,
        @NotNull BigDecimal asuK,
        @NotNull BigDecimal geskosten,
        LocalDate unbeddat,
        @NotNull String projnr,
        @NotNull String pname,
        @NotNull String pstrasse,
        @NotNull BigDecimal fobFb,
        @NotNull BigDecimal afsatz,
        @NotNull BigDecimal bfsatz,
        @NotNull BigDecimal bzwfkosten,
        @NotNull BigDecimal bzuwendungZ,
        @NotNull BigDecimal bzuwendungD,
        @NotNull BigDecimal bzuwendungK,
        @NotNull BigDecimal geszuwendungen,
        @NotNull BigDecimal geskonnex,
        @NotNull String baktenzeichen,
        String notizen,
        LocalDate bdatum,
        @NotNull Zuwendungsart bzuwart,
        @NotNull Kostenrichtwert krw) {
}
