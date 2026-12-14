package de.muenchen.oss.foerdermittel.backend.report.auswertungbewilligung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungBewilligungenSort {
    FOERDERBEREICH_PROJEKTNUMMER_BEWILLIGTAM("order by v_fob_fb asc, v_projnr asc, v_bdatum asc"),
    FOERDERBEREICH_STRASSE_PROJEKTNUMMER("order by v_fob_fb asc, v_pstrasse asc, v_projnr asc, v_bdatum asc"),
    PROJEKTNUMMER_BEWILLIGTAM("order by v_projnr asc, v_bdatum asc"),
    PROJEKTSTRASSE_PROJEKTNUMMER_BEWILLIGTAM("order by v_pstrasse asc, v_projnr asc, v_bdatum asc"),
    BEWILLIGTAM("order by v_bdatum asc");

    private final String orderBy;
}
