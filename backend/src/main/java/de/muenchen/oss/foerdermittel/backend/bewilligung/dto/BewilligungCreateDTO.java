package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Bzuwart;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Krw;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungCreateDTO(
        @NotNull Long antId,
        @NotNull String projnr,
        @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal afsatz,
        @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal bfsatz,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 0) BigDecimal bzwfkosten,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungZ,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungD,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungK,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 0) BigDecimal geszuwendungen,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 0) BigDecimal geskonnex,
        @Size(max = 20) String baktenzeichen,
        @Size(max = 4000) String notizen,
        LocalDate bdatum,
        Bzuwart bzuwart,
        Krw krw) {
}
