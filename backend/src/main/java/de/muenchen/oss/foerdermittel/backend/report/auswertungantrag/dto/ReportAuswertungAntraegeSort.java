package de.muenchen.oss.foerdermittel.backend.report.auswertungantrag.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungAntraegeSort {
    FOERDERBEREICH_PROJEKTNUMMER("order by v_fob_fb asc, v_pro_projnr asc, V_ANTRAGSDATUM asc"),
    FOERDERBEREICH_STRASSE("order by v_fob_fb asc, v_pstrasse asc, v_pro_projnr asc, V_ANTRAGSDATUM asc"),
    PROJEKTSTRASSE_PROJEKTNUMMER("order by v_pstrasse asc, v_pro_projnr asc, V_ANTRAGSDATUM asc"),
    PROJEKTNUMMER("order by v_pro_projnr asc, V_ANTRAGSDATUM asc");

    private final String orderBy;
}
