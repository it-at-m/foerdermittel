package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;

public record BewilligungAntragFormContextDTO(
        Long antId,
        String projnr,
        String pname,
        Antragstyp antragstyp) {
}
