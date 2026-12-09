package de.muenchen.oss.foerdermittel.backend.report.projektuebersicht.formcontext;

import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReportProjektuebersichtFormContext(@NotNull List<ProjektBasicFormContextDTO> projekte) {
    public ReportProjektuebersichtFormContext {
        projekte = List.copyOf(projekte);
    }
}
