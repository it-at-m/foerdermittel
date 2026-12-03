package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Bzuwart;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Krw;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungCreateDTO(
        @NotBlank Long antId,
        @NotBlank String projnr,
        @Digits(integer = 6, fraction = 2) BigDecimal afsatz,
        @Digits(integer = 6, fraction = 2) BigDecimal bfsatz,
        @Digits(integer = 10, fraction = 0) BigDecimal bzwfkosten,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungZ,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungD,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungK,
        @Digits(integer = 10, fraction = 0) BigDecimal geszuwendungen,
        @Digits(integer = 10, fraction = 0) BigDecimal geskonnex,
        @Max(20) String baktenzeichen,
        @Max(4000) String notizen,
        LocalDate bdatum,
        Bzuwart bzuwart,
        Krw krw) {
}
