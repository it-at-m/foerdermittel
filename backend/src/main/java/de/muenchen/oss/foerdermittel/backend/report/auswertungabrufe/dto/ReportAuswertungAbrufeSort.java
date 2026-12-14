package de.muenchen.oss.foerdermittel.backend.report.auswertungabrufe.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungAbrufeSort {
    FOERDERBEREICH_PROJEKTNUMMER_ADATUM("order by v_fob_fb asc, v_projnr asc, v_abruf_datum asc"),
    FOERDERBEREICH_EDATUM("order by v_fob_fb asc, v_erh_datum asc"),
    FOERDERBEREICH_ADATUM("order by v_fob_fb asc, v_abruf_datum asc "),
    FOERDERBEREICH_PROJEKTSTRASSE_ADATUM("order by v_fob_fb asc, v_pstrasse asc, v_abruf_datum asc"),
    PROJEKTNUMMER_ADATUM("order by v_projnr asc, v_abruf_datum asc"),
    EDATUM("order by v_erh_datum asc"),
    ADATUM("order by v_abruf_datum asc"),
    PROJEKTSTRASSE("order by v_pstrasse asc, v_abruf_datum asc");

    private final String orderBy;
}
