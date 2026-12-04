package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungArchivFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.report.GeneratedReport;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.ReportService;
import de.muenchen.oss.foerdermittel.backend.report.ReportType;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenMapper;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.formcontext.ReportAusstehendeBewilligungenFormContext;
import de.muenchen.oss.foerdermittel.backend.report.validation.CommonSearchParameters;
import de.muenchen.oss.foerdermittel.backend.report.validation.ReportSearchParameterValidator;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.ListennameStadtbezirkslisteService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittService;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittFormContextDTO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportAusstehendeBewilligungenServiceTest {

    @Mock
    private ListennameStadtbezirkslisteService listennameStadtbezirkslisteService;

    @Mock
    private StadtbezirkService stadtbezirkService;

    @Mock
    private FoerderbereichService foerderbereichService;

    @Mock
    private ProjektService projektService;

    @Mock
    private ReportService reportService;

    @Mock
    private ReportAusstehendeBewilligungenMapper reportAusstehendeBewilligungenMapper;

    @Mock
    private ReportSearchParameterValidator searchParameterValidator;

    @Mock
    private KurzbezeichnungService kurzbezeichnungService;

    @Mock
    private UnterabschnittService unterabschnittService;

    @InjectMocks
    private ReportAusstehendeBewilligungenService reportAusstehendeBewilligungenService;

    @Nested
    class GenerateReportAusstehendeBewilligungen {

        static final String SORT = "order by v_fob_fb asc, v_pro_projnr asc";
        static final ReportType REPORTTYPE = ReportType.FMW_ANTRAEGE3;

        private ReportAusstehendeBewilligungenDTO createProjektParameters() {
            final ReportAusstehendeBewilligungenDTO parameters = mock(ReportAusstehendeBewilligungenDTO.class);

            when(parameters.fb()).thenReturn(null);
            when(parameters.bez()).thenReturn(null);
            when(parameters.ua()).thenReturn(null);
            when(parameters.kurz()).thenReturn(null);

            return parameters;
        }

        @Test
        void givenNoFilters_thenShouldGenerateCorrectGeneratedReport() {
            // Given
            final ReportAusstehendeBewilligungenDTO parameters = createProjektParameters();
            final Map<String, Object> jasperParameters = new HashMap<>();
            final GeneratedReport expectedReport = mock(GeneratedReport.class);

            when(reportAusstehendeBewilligungenMapper.toJasperParameters(parameters))
                    .thenReturn(jasperParameters);

            when(reportService.generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT))
                    .thenReturn(expectedReport);

            // When
            final GeneratedReport generatedReport = reportAusstehendeBewilligungenService.generateReportAusstehendeBewilligungen(parameters);

            // Then
            verify(reportAusstehendeBewilligungenMapper)
                    .toJasperParameters(parameters);

            verify(reportService).generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT);

            verify(searchParameterValidator).validateCommonSearchParameters(
                    new CommonSearchParameters(
                            null, null, null, null, null, null, null));

            assertThat(generatedReport).isSameAs(expectedReport);
        }

        @Test
        void givenValidParameters_thenShouldDelegateReportGeneration() {
            // Given
            final ReportAusstehendeBewilligungenDTO parameters = createProjektParameters();
            final Map<String, Object> jasperParameters = new HashMap<>();
            final GeneratedReport expectedReport = mock(GeneratedReport.class);

            when(reportAusstehendeBewilligungenMapper.toJasperParameters(parameters))
                    .thenReturn(jasperParameters);

            when(reportService.generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT))
                    .thenReturn(expectedReport);

            // When
            final GeneratedReport actualReport = reportAusstehendeBewilligungenService.generateReportAusstehendeBewilligungen(parameters);

            // Then
            assertThat(actualReport).isSameAs(expectedReport);

            verify(searchParameterValidator).validateCommonSearchParameters(
                    new CommonSearchParameters(
                            null, null, null, null, null, null, null));

            verify(reportService).generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT);
        }

        @Test
        void givenInvalidSearchParameter_thenShouldPropagateValidationException() {
            // Given
            final ReportAusstehendeBewilligungenDTO parameters = createProjektParameters();
            when(parameters.fb()).thenReturn("123");

            final RuntimeException exception = new RuntimeException("Ungültiger Förderbereich");

            doThrow(exception)
                    .when(searchParameterValidator)
                    .validateCommonSearchParameters(
                            new CommonSearchParameters(
                                    "123", null, null, null, null, null, null));

            // When
            final RuntimeException thrown = Assertions.assertThrows(
                    RuntimeException.class,
                    () -> reportAusstehendeBewilligungenService
                            .generateReportAusstehendeBewilligungen(parameters));

            // Then
            assertThat(thrown).isSameAs(exception);
            verify(searchParameterValidator)
                    .validateCommonSearchParameters(
                            new CommonSearchParameters(
                                    "123", null, null, null, null, null, null));
            verifyNoInteractions(reportAusstehendeBewilligungenMapper, reportService);
        }

        @Test
        void givenEmptyFilters_thenShouldValidateCommonParametersWithoutValues() {
            // Given
            final ReportAusstehendeBewilligungenDTO parameters = createProjektParameters();
            when(parameters.fb()).thenReturn("");
            when(parameters.bez()).thenReturn("");
            when(parameters.ua()).thenReturn("");
            when(parameters.kurz()).thenReturn("");

            when(reportAusstehendeBewilligungenMapper.toJasperParameters(parameters))
                    .thenReturn(new HashMap<>());

            // When
            reportAusstehendeBewilligungenService.generateReportAusstehendeBewilligungen(parameters);

            // Then
            verify(searchParameterValidator).validateCommonSearchParameters(
                    new CommonSearchParameters(
                            null, null, null, null, null, null, null));
        }

    }

    @Nested
    class GetReportAusstehendeBewilligungenFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<ReportAuswertungArchivFormContextDTO> projektContext = List.of(mock(ReportAuswertungArchivFormContextDTO.class));

            final List<FoerderbereichFormContextDTO> foerderbereichContext = List.of(mock(FoerderbereichFormContextDTO.class));

            final List<StadtbezirkFormContextDTO> stadtbezirkContext = List.of(mock(StadtbezirkFormContextDTO.class));

            final List<ListennameStadtbezirkslisteFormContextDTO> listennameStadtbezirkslisteContext = List
                    .of(mock(ListennameStadtbezirkslisteFormContextDTO.class));

            final List<UnterabschnittFormContextDTO> unterabschnittContext = List.of(mock(UnterabschnittFormContextDTO.class));

            final List<KurzbezeichnungFormContextDTO> kurzbezeichnungContext = List.of(mock(KurzbezeichnungFormContextDTO.class));

            when(projektService.getReportAuswertungArchivFormContextDTOs())
                    .thenReturn(projektContext);

            when(foerderbereichService.getFoerderbereichFormContextDTOs())
                    .thenReturn(foerderbereichContext);

            when(stadtbezirkService.getStadtbezirkFormContextDTOs())
                    .thenReturn(stadtbezirkContext);

            when(listennameStadtbezirkslisteService.getlistennameStadtbezirkslisteFormContextDTOs())
                    .thenReturn(listennameStadtbezirkslisteContext);

            when(unterabschnittService.getUnterabschnittFormContextDTOs())
                    .thenReturn(unterabschnittContext);

            when(kurzbezeichnungService.getKurzbezeichnungFormContextDTOs())
                    .thenReturn(kurzbezeichnungContext);

            // When
            final ReportAusstehendeBewilligungenFormContext formContext = reportAusstehendeBewilligungenService.getReportAusstehendeBewilligungenFormContext();

            // Then
            verify(projektService).getReportAuswertungArchivFormContextDTOs();
            verify(foerderbereichService).getFoerderbereichFormContextDTOs();
            verify(stadtbezirkService).getStadtbezirkFormContextDTOs();
            verify(listennameStadtbezirkslisteService).getlistennameStadtbezirkslisteFormContextDTOs();
            verify(unterabschnittService).getUnterabschnittFormContextDTOs();
            verify(kurzbezeichnungService).getKurzbezeichnungFormContextDTOs();

            assertThat(formContext).isNotNull();
        }
    }
}
