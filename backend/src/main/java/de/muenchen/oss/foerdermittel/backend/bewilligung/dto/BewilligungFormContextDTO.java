package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;

public record BewilligungFormContextDTO(
        Long antId,
        String projnr,
        String pname,
        String pstrasse,
        Antragstyp antragstyp) {
}
