package de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungIstausgabenSort {
    STRASSE_PROJEKTNUMMER("order by pstrasse asc, projnr asc"),
    FOERDERBEREICH_STRASSE("order by fob_fb asc, pstrasse asc"),
    PROJEKTNUMMER("order by projnr asc");

    private final String orderBy;
}
