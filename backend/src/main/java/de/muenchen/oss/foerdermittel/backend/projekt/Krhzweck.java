package de.muenchen.oss.foerdermittel.backend.projekt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Krhzweck {

    J("Jahreskrankenhausprogramm J"),
    S("Jahreskrankenhausprogramm S"),
    R("Jahreskrankenhausprogramm R");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }

}
