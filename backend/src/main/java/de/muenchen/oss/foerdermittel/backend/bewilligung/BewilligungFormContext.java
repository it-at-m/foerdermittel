package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragBasicFormContextDTO;
import java.util.List;

public record BewilligungFormContext(
        List<AntragBasicFormContextDTO> antraege,
        List<Krw> krws,
        List<Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        antraege = List.copyOf(antraege);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
