package de.muenchen.oss.foerdermittel.backend.report.annahmeanordnungsap.formcontext;

import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReportAnnahmeAnordnungSapFormContext(@NotNull List<ProjektBasicFormContextDTO> projekte) {
    public ReportAnnahmeAnordnungSapFormContext {
        projekte = List.copyOf(projekte);
    }
}
