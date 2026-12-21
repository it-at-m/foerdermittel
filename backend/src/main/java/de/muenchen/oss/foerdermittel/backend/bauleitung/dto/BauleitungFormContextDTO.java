package de.muenchen.oss.foerdermittel.backend.bauleitung.dto;

import jakarta.validation.constraints.NotNull;

public record BauleitungFormContextDTO(
        @NotNull String bauleitung,
        @NotNull String bezeichnung) {
}
