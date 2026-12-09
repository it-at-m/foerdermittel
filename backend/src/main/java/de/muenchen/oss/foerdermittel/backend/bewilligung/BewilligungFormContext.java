package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungFormContextDTO;

import java.util.List;

public record BewilligungFormContext(
        List<BewilligungFormContextDTO> bewilligungen,
        List<Krw> krws,
        List<Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        bewilligungen = List.copyOf(bewilligungen);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
