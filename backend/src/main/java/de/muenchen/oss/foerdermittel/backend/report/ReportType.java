package de.muenchen.oss.foerdermittel.backend.report;

import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReportType {
    FMW_ABLAGEINDEX(Set.of(ReportFormat.PDF)),
    FMW_BEWILL4(Set.of(ReportFormat.PDF, ReportFormat.EXCEL)),
    FMW_STAEDTEBAU(Set.of(ReportFormat.PDF)),
    FMW_EUINFORMATIONEN(Set.of(ReportFormat.PDF)),
    FMW_HAUSHALT1(Set.of(ReportFormat.PDF, ReportFormat.PDF_FLAT, ReportFormat.EXCEL)),
    FMW_PROJEKTE(Set.of(ReportFormat.PDF, ReportFormat.EXCEL)),
    FMW_PROJEKTE3(Set.of(ReportFormat.PDF)),
    FMW_PROJEKTE4(Set.of(ReportFormat.PDF, ReportFormat.EXCEL)),
    FMW_PROJEKTE1(Set.of(ReportFormat.PDF)),
    FMW_ANNAHMESAP(Set.of(ReportFormat.PDF)),
    FMW_ANTRAEGE1(Set.of(ReportFormat.PDF, ReportFormat.PDF_FLAT, ReportFormat.EXCEL)),
    FMW_ABRUFE1(Set.of(ReportFormat.PDF, ReportFormat.PDF_FLAT, ReportFormat.EXCEL)),
    FMW_ARCHIV(Set.of(ReportFormat.PDF)),
    FMW_ISTAUSGABEN(Set.of(ReportFormat.PDF)),
    FMW_BEWILL1(Set.of(ReportFormat.PDF, ReportFormat.PDF_FLAT, ReportFormat.EXCEL)),
    FMW_BEWILL5(Set.of(ReportFormat.PDF)),
    FMW_ANTRAEGE3(Set.of(ReportFormat.PDF)),
    FMW_TERMINE(Set.of(ReportFormat.PDF)),
    FMW_VN(Set.of(ReportFormat.PDF, ReportFormat.PDF_FLAT)),
    FMW_ANTRAEGE4(Set.of(ReportFormat.PDF)),
    FMW_BEWILL3(Set.of(ReportFormat.PDF, ReportFormat.EXCEL)),
    FMW_ANTRAEGE2(Set.of(ReportFormat.PDF));

    private final Set<ReportFormat> supportedFormats;

    public String getFileName() {
        return this.name();
    }

    public boolean supportsFormat(final ReportFormat format) {
        return supportedFormats.contains(format);
    }
}
