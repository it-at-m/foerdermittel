package de.muenchen.oss.foerdermittel.backend.report.auswertungtermine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportAuswertungTermineSort {
    PROJEKTNUMMER("order by pro_projnr asc"),
    TERMINE("order by termin asc");

    private final String orderBy;
}
