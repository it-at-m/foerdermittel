package de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto;

public enum ReportAuswertungIstausgabenSort {

    STRASSE_PROJEKTNUMMER("order by pstrasse asc, projnr asc"),
    FOERDERBEREICH_STRASSE("order by fob_fb asc, pstrasse asc"),
    PROJEKTNUMMER("order by projnr asc");

    private final String orderBy;

    ReportAuswertungIstausgabenSort(final String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrderBy() {
        return orderBy;
    }
}
