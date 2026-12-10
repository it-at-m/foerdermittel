package de.muenchen.oss.foerdermittel.backend.antrag.dao;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AntragDAO(
        Long antId,
        @NotNull Antragstyp antragstyp,
        @NotNull LocalDate antragsdatum,
        @NotNull BigDecimal geskosten,
        @NotNull BigDecimal zwfkosten,
        @NotNull BigDecimal asuZ,
        @NotNull BigDecimal asuD,
        @NotNull BigDecimal asuK,
        @NotNull String projnr,
        @NotNull String pname,
        @NotNull String pstrasse,
        @NotNull BigDecimal fobFb) {
}
