package de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungprojekt.formcontext;

import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReportBewilligungAuszahlungProjektFormContext(@NotNull List<ProjektBasicFormContextDTO> projekte) {
    public ReportBewilligungAuszahlungProjektFormContext {
        projekte = List.copyOf(projekte);
    }
}
