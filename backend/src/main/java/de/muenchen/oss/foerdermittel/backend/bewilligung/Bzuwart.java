package de.muenchen.oss.foerdermittel.backend.bewilligung;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Bzuwart {

    G("Gesamtzuwendung"),
    R("Restzuwendung"),
    T("Teilzuwendung"),
    V("Mittelverfall");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }
}
