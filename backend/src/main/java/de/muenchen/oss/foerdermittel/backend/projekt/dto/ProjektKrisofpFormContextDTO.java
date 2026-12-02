package de.muenchen.oss.foerdermittel.backend.projekt.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import jakarta.validation.constraints.NotNull;

public record ProjektKrisofpFormContextDTO(
        @NotNull String jahr,
        @NotNull String pstrasse,
        @NotNull String pname,
        @NotNull Krisofp krisofp) {
}
