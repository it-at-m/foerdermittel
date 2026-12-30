package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Bzuwart;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Krw;
import de.muenchen.oss.foerdermittel.backend.validation.NotNullIfField;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BewilligungCreateDTO(
        @NotNullIfField(field = "projnr", message = "antId requires projnr") Long antId,
        @NotNull String projnr,
        @NotNullIfField(field = "afsatz", message = "afsatz requires antId") @DecimalMin("0") @DecimalMax(
            "100"
        ) @Digits(integer = 3, fraction = 2) BigDecimal afsatz,
        @NotNullIfField(field = "bfsatz", message = "bfsatz requires antId") @DecimalMin("0") @DecimalMax(
            "100"
        ) @Digits(integer = 3, fraction = 2) BigDecimal bfsatz,
        @NotNullIfField(field = "bzwfkosten", message = "bzwfkosten requires antId") @PositiveOrZero @Digits(integer = 10, fraction = 0) BigDecimal bzwfkosten,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungZ,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungD,
        @Digits(integer = 10, fraction = 0) BigDecimal bzuwendungK,
        @NotNullIfField(field = "geszuwendungen", message = "geszuwendungen requires antId") @PositiveOrZero @Digits(
                integer = 10, fraction = 0
        ) BigDecimal geszuwendungen,
        @NotNullIfField(field = "geskonnex", message = "geskonnex requires antId") @PositiveOrZero @Digits(integer = 10, fraction = 0) BigDecimal geskonnex,
        @Size(max = 20) String baktenzeichen,
        @Size(max = 4000) String notizen,
        @NotNullIfField(
                field = "bzuwendungZ",
                message = "bdatum requires a corresponding bzuwendung"
        ) LocalDate bdatum,
        Bzuwart bzuwart,
        Krw krw) {
}
