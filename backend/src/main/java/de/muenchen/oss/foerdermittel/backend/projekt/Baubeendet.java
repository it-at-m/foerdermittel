package de.muenchen.oss.foerdermittel.backend.projekt;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Baubeendet {

    E("endgültig"),
    V("vorläufig");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }

}