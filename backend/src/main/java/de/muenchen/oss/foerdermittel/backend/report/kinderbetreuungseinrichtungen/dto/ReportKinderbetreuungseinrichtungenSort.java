package de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungseinrichtungen.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportKinderbetreuungseinrichtungenSort {
    FOERDERBEREICH_PROJEKTNUMMER("order by p_fob_fb asc, p_projnr asc"),
    FOERDERBEREICH_STRASSE("order by p_fob_fb asc, p_pstrasse asc"),
    FOERDERBEREICH_ANTRAGSDATUM("order by p_fob_fb asc, a1_antragsdatum desc");

    private final String orderBy;
}
