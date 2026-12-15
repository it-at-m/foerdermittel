package de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammService;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.report.GeneratedReport;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.ReportService;
import de.muenchen.oss.foerdermittel.backend.report.ReportType;
import de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege.dto.ReportUnbedenklichkeitsAntraegeDTO;
import de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege.dto.ReportUnbedenklichkeitsAntraegeMapper;
import de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege.formcontext.ReportUnbedenklichkeitsAntraegeFormContext;
import de.muenchen.oss.foerdermittel.backend.report.validation.CommonSearchParameters;
import de.muenchen.oss.foerdermittel.backend.report.validation.ReportSearchParameterValidator;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.ListennameStadtbezirkslisteService;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ReportUnbedenklichkeitsAntraegeService {

    /* default */ static final String SORT = "order by v_fob_fb asc, v_pro_projnr asc";

    private final FoerderbereichService foerderbereichService;
    private final ListennameStadtbezirkslisteService listennameStadtbezirkslisteService;
    private final StadtbezirkService stadtbezirkService;
    private final KurzbezeichnungService kurzbezeichnungService;
    private final UnterabschnittService unterabschnittService;
    private final ReportUnbedenklichkeitsAntraegeMapper reportMapper;
    private final ReportService reportService;
    private final ProjektService projektService;

    private final ReportSearchParameterValidator reportSearchParameterValidator;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public GeneratedReport generateReportUnbedenklichkeitsAntraege(
            final ReportUnbedenklichkeitsAntraegeDTO parameters) {

        reportSearchParameterValidator.validateCommonSearchParameters(
                new CommonSearchParameters(
                        parameters.fb(),
                        parameters.sbl(),
                        parameters.bez(),
                        parameters.ua(),
                        null,
                        parameters.kurz(),
                        null));

        return reportService.generateReport(
                reportMapper.toJasperParameters(parameters),
                ReportType.FMW_ANTRAEGE2,
                ReportFormat.PDF,
                SORT);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public ReportUnbedenklichkeitsAntraegeFormContext getReportUnbedenklichkeitsAntraegeFormContext() {
        log.info("Get ReportUnbedenklichkeitsAntraege form context");

        return new ReportUnbedenklichkeitsAntraegeFormContext(
                listennameStadtbezirkslisteService.getlistennameStadtbezirkslisteFormContextDTOs(),
                stadtbezirkService.getStadtbezirkFormContextDTOs(),
                foerderbereichService.getFoerderbereichFormContextDTOs(),
                unterabschnittService.getUnterabschnittFormContextDTOs(),
                kurzbezeichnungService.getKurzbezeichnungFormContextDTOs(),
                projektService.getProjektBasicFormContextDTOs());

    }
}
