package de.muenchen.oss.foerdermittel.backend.report.auswertungprojekt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungProjekteSort {
    STADTBEZIRK_STRASSE("order by v_bez_stadtbezirk asc, v_pstrasse asc"),
    PROJEKTNUMMER("order by v_projnr asc"),
    STRASSE_PROJEKTNUMMER("order by v_pstrasse asc, v_projnr asc"),
    FOERDERBEREICH_STRASSE("order by v_fob_fb asc, v_pstrasse asc"),
    FOERDERBEREICH_PROJEKTNUMMER("order by v_fob_fb asc, v_projnr asc");

    private final String orderBy;
}
