package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.projekt.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.report.GeneratedReport;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.ReportService;
import de.muenchen.oss.foerdermittel.backend.report.ReportType;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenMapper;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.formcontext.ReportAusstehendeBewilligungenFormContext;
import de.muenchen.oss.foerdermittel.backend.report.util.ReportControllerUtil;
import de.muenchen.oss.foerdermittel.backend.report.validation.CommonSearchParameters;
import de.muenchen.oss.foerdermittel.backend.report.validation.ReportSearchParameterValidator;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.ListennameStadtbezirkslisteService;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ReportAusstehendeBewilligungenService {

    /* default */
    static final String SORT = "order by v_fob_fb asc, v_pro_projnr asc";

    private final FoerderbereichService foerderbereichService;
    private final ListennameStadtbezirkslisteService listennameStadtbezirkslisteService;
    private final StadtbezirkService stadtbezirkService;
    private final KurzbezeichnungService kurzbezeichnungService;
    private final UnterabschnittService unterabschnittService;
    private final ReportAusstehendeBewilligungenMapper reportMapper;
    private final ReportService reportService;
    private final ProjektService projektService;

    private final ReportSearchParameterValidator reportSearchParameterValidator;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public GeneratedReport generateReportAusstehendeBewilligungen(
            final ReportAusstehendeBewilligungenDTO parameters) {

        reportSearchParameterValidator.validateCommonSearchParameters(
                new CommonSearchParameters(
                        ReportControllerUtil.toTrimmedStringOrNull(parameters.fb()),
                        ReportControllerUtil.toTrimmedStringOrNull(parameters.sbl()),
                        ReportControllerUtil.toTrimmedStringOrNull(parameters.bez()),
                        ReportControllerUtil.toTrimmedStringOrNull(parameters.ua()),
                        null,
                        ReportControllerUtil.toTrimmedStringOrNull(parameters.kurz()),
                        null));

        return reportService.generateReport(
                reportMapper.toJasperParameters(parameters),
                ReportType.FMW_ANTRAEGE3,
                ReportFormat.PDF,
                SORT);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public ReportAusstehendeBewilligungenFormContext getReportAusstehendeBewilligungenFormContext() {
        log.info("Get ReportAusstehendeBewilligungen form context");

        return new ReportAusstehendeBewilligungenFormContext(
                listennameStadtbezirkslisteService.getlistennameStadtbezirkslisteFormContextDTOs(),
                stadtbezirkService.getStadtbezirkFormContextDTOs(),
                foerderbereichService.getFoerderbereichFormContextDTOs(),
                unterabschnittService.getUnterabschnittFormContextDTOs(),
                kurzbezeichnungService.getKurzbezeichnungFormContextDTOs(),
                projektService.getReportAuswertungArchivFormContextDTOs(),
                List.of(Krisofp.values()),
                List.of(Antragstyp.values()));

    }
}
