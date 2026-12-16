package de.muenchen.oss.foerdermittel.backend.report.projekteubersichtms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportProjektuebersichtMsSort {
    PROJEKTNUMMER("order by v_projnr asc"),
    STRASSEPROJNR("order by v_pstrasse asc, v_projnr asc"),
    FBPROJNR("order by v_fob_fb asc, v_projnr asc");

    private final String orderBy;
}
