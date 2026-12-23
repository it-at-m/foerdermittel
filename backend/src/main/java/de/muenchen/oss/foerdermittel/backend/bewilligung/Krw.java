package de.muenchen.oss.foerdermittel.backend.bewilligung;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Krw {

    Z("ZTK"),
    H("Höchstwert"),
    P("Pauschale oder Festbetrag");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }
}
