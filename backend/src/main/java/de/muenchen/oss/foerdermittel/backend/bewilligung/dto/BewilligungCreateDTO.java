package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Bzuwart;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Krw;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungCreateDTO(
        @NotNull Long antId,
        @NotNull String projnr,
        @Digits(integer = 6, fraction = 2) BigDecimal afsatz,
        @Digits(integer = 6, fraction = 2) BigDecimal bfsatz,
        @Digits(integer = 10, fraction = 0) BigDecimal bzwfkosten,
        @NotNull @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungZ,
        @NotNull @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungD,
        @NotNull @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungK,
        @Digits(integer = 10, fraction = 0) BigDecimal geszuwendungen,
        @Digits(integer = 10, fraction = 0) BigDecimal geskonnex,
        @Size(max = 20) String baktenzeichen,
        @Size(max = 4000) String notizen,
        @NotNull LocalDate bdatum,
        @NotNull Bzuwart bzuwart,
        @NotNull Krw krw) {
}
