package de.muenchen.oss.foerdermittel.backend.projekt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum Psbauref {

    GI("Abteilung GI im Baureferat"),
    GN("Abteilung GN im Baureferat"),
    HB("Abteilung HB im Baureferat"),
    HI("Abteilung HI im Baureferat"),
    HM("Abteilung HM im Baureferat");

    private final String bezeichnung;

    public String getKurzform() {
        return name();
    }

}
