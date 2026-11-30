package de.muenchen.oss.foerdermittel.backend.bewilligung;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Kostenrichtwert {

    Z("ZTK"),
    H("Höchstwert"),
    P("Pauschale oder Festbetrag");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }
}
