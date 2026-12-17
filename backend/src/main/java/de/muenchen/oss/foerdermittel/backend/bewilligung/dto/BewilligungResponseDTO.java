package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Bzuwart;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Krw;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
        BigDecimal bzuwendungZ,
        BigDecimal bzuwendungD,
        BigDecimal bzuwendungK,
        @NotNull BigDecimal geszuwendungen,
        @NotNull BigDecimal geskonnex,
        String baktenzeichen,
        String notizen,
        LocalDate bdatum,
        Bzuwart bzuwart,
        Krw krw,
        @NotNull LocalDateTime anlagedatum,
        @NotNull String anlagevon,
        LocalDateTime aenderungsdatum,
        String aenderungvon) {
}
