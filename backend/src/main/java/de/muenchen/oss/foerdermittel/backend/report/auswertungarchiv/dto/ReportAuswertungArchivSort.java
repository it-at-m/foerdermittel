package de.muenchen.oss.foerdermittel.backend.report.auswertungarchiv.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungArchivSort {
    STRASSE_PROJEKTNUMMER("ORDER BY pstrasse ASC, projnr ASC"),
    FOERDERBEREICH_STRASSE("ORDER BY fb ASC, pstrasse ASC"),
    PROJEKTNUMMER("ORDER BY projnr ASC"),
    NOTIZ("ORDER BY s.notizen ASC");

    private final String orderBy;
}
