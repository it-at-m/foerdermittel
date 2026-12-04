package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungAntragFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;

import java.util.List;

public record BewilligungFormContext(
        List<BewilligungFormContextDTO> bewilligungen,
        List<ProjektFormContextDTO> projekte,
        List<BewilligungAntragFormContextDTO> antraege,
        List<Krw> krws,
        List<Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        bewilligungen = List.copyOf(bewilligungen);
        projekte = List.copyOf(projekte);
        antraege = List.copyOf(antraege);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
