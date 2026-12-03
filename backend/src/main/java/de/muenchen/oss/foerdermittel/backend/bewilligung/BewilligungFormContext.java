package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record BewilligungFormContext(
        List<ProjektFormContextDTO> projekte,
        List<AntragProjektFormContextDTO> antraege,
        List<Krw> krws,
        List<Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        projekte = List.copyOf(projekte);
        antraege = List.copyOf(antraege);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
