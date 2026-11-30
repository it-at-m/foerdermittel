package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Kostenrichtwert;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Zuwendungsart;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungCreateDTO(
        @NotBlank BigDecimal antId,
        @NotBlank String projnr,
        @Digits(integer = 6, fraction = 2) BigDecimal afsatz,
        @Digits(integer = 6, fraction = 2) BigDecimal bfsatz,
        @Digits(integer = 10, fraction = 0) BigDecimal bzwfkosten,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungZ,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungD,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungK,
        @Digits(integer = 10, fraction = 0) BigDecimal geszuwendungen,
        @Digits(integer = 10, fraction = 0) BigDecimal geskonnex,
        String baktenzeichen,
        String notizen,
        LocalDate bdatum,
        Zuwendungsart bzuwart,
        Kostenrichtwert krw) {
}
