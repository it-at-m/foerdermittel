package de.muenchen.oss.foerdermittel.backend.projekt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Antragstyp {

    E("Erstantrag"),
    V("Schlussantrag (VN)"),
    A("Änderungsantrag"),
    F("Fortsetzungsantrag"),
    U("Unbedenklichkeitsantrag");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }
}
