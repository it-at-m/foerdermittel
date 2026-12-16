package de.muenchen.oss.foerdermittel.backend.report.euinformation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(enumAsRef = true)
public enum ReportEuinformationSort {
    PUBLIKATION("order by v_pub_kurzform asc, v_inhalt asc"),
    JAHR("order by v_Jahr asc, v_pub_kurzform asc, v_inhalt asc"),
    REFERAT("order by V_REFBEZ asc, v_pub_kurzform asc, v_inhalt asc"),
    REFERAT_JAHR("order by V_REFBEZ asc, v_Jahr asc, v_pub_kurzform asc, v_inhalt asc");

    private final String orderBy;
}
