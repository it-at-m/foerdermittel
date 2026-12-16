package de.muenchen.oss.foerdermittel.backend.antrag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Antragstyp {
    A("Änderungsantrag"),
    E("Erstantrag"),
    F("Fortsetzungsantrag"),
    U("Unbedenklichkeitsantrag"),
    V("Schlussantrag (VN)");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }
}
