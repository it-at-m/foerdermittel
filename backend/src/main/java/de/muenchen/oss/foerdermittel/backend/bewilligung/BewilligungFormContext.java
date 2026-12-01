package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektFormContext;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.report.auswertungantrag.formcontext.ReportAuswertungAntraegeFormContext;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record BewilligungFormContext(
        @NotNull List<BigDecimal> bewilligungen,
        List<ProjektFormContextDTO> projekte,
        List<AntragProjektFormContextDTO> antraege,
        List<Krw> krws,
        List <Bzuwart> bzuwarts) {
    public BewilligungFormContext {
        bewilligungen = List.copyOf(bewilligungen);
        projekte = List.copyOf(projekte);
        antraege = List.copyOf(antraege);
        krws = List.copyOf(krws);
        bzuwarts = List.copyOf(bzuwarts);

    }
}
