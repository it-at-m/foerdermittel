package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.report.GeneratedReport;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.ReportService;
import de.muenchen.oss.foerdermittel.backend.report.ReportType;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.dto.ReportAusstehendeBewilligungenFbDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.dto.ReportAusstehendeBewilligungenFbMapper;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.formcontext.ReportAusstehendeBewilligungenFbFormContext;
import de.muenchen.oss.foerdermittel.backend.report.validation.CommonSearchParameters;
import de.muenchen.oss.foerdermittel.backend.report.validation.ReportSearchParameterValidator;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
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
public class ReportAusstehendeBewilligungenFbService {

    /* default */
    static final String SORT = "order by v_fob_fb asc, v_pro_projnr asc, V_ANTRAGSDATUM asc";

    private final FoerderbereichService foerderbereichService;
    private final StadtbezirkService stadtbezirkService;
    private final KurzbezeichnungService kurzbezeichnungService;
    private final UnterabschnittService unterabschnittService;

    private final ReportAusstehendeBewilligungenFbMapper reportMapper;
    private final ReportService reportService;
    private final ProjektService projektService;

    private final ReportSearchParameterValidator reportSearchParameterValidator;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public GeneratedReport generateReportAusstehendeBewilligungenFb(
            final ReportAusstehendeBewilligungenFbDTO parameters) {

        reportSearchParameterValidator.validateCommonSearchParameters(
                new CommonSearchParameters(
                        parameters.fb(),
                        null,
                        parameters.bez(),
                        parameters.ua(),
                        null,
                        parameters.kurz(),
                        null));

        return reportService.generateReport(
                reportMapper.toJasperParameters(parameters),
                ReportType.FMW_BEWILL5,
                ReportFormat.PDF,
                SORT);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public ReportAusstehendeBewilligungenFbFormContext getReportAusstehendeBewilligungenFbFormContext() {
        log.info("Get ReportAusstehendeBewilligungenFb form context");

        return new ReportAusstehendeBewilligungenFbFormContext(
                stadtbezirkService.getStadtbezirkFormContextDTOs(),
                foerderbereichService.getFoerderbereichFormContextDTOs(),
                unterabschnittService.getUnterabschnittFormContextDTOs(),
                kurzbezeichnungService.getKurzbezeichnungFormContextDTOs(),
                projektService.getProjektBasicFormContextDTOs(),
                //getProjektBasicFormContextDTOs getReportAuswertungAntragFormContextDTOs
                List.of(Krisofp.values()));

    }
}
