package de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungVerwendungsnachweisSort {
    FOERDERBEREICH_PROJEKTNUMMER("order by v_fob_fb asc, v_projnr asc"),
    FOERDERBEREICH_STRASSE("order by v_fob_fb asc, v_pstrasse asc"),
    PROJEKTSTRASSE_PROJEKTNUMMER("order by v_pstrasse asc, v_projnr asc"),
    PROJEKTNUMMER("order by v_projnr asc");

    private final String orderBy;
}
