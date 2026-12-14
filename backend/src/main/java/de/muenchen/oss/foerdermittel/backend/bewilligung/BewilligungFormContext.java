package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;

import java.util.List;

public record BewilligungFormContext(
        List<BewilligungResponseDTO> bewilligungen,
        List<AntragBasicFormContextDTO> antraege,
        List<Krw> krws,
        List<Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        bewilligungen = List.copyOf(bewilligungen);
        antraege = List.copyOf(antraege);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
