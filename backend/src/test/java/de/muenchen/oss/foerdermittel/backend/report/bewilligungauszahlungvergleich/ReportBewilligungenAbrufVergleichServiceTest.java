package de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich;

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
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.report.GeneratedReport;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.ReportService;
import de.muenchen.oss.foerdermittel.backend.report.ReportType;
import de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich.dto.ReportBewilligungAuszahlungVergleichDTO;
import de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich.dto.ReportBewilligungAuszahlungVergleichMapper;
import de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich.formcontext.ReportBewilligungAuszahlungVergleichFormContext;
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
class ReportBewilligungenAbrufVergleichServiceTest {

    static final String SORT = "order by v_projnr asc, v_bdatum asc";
    static final ReportType REPORTTYPE = ReportType.FMW_BEWILL3;

    @Mock
    private StadtbezirkService stadtbezirkService;

    @Mock
    private FoerderbereichService foerderbereichService;

    @Mock
    private ListennameStadtbezirkslisteService listennameStadtbezirkslisteService;

    @Mock
    private ProjektService projektService;

    @Mock
    private ReportService reportService;

    @Mock
    private ReportBewilligungAuszahlungVergleichMapper reportBewilligungAuszahlungVergleichMapper;

    @Mock
    private ReportSearchParameterValidator searchParameterValidator;

    @Mock
    private KurzbezeichnungService kurzbezeichnungService;

    @Mock
    private UnterabschnittService unterabschnittService;

    @InjectMocks
    private ReportBewilligungAuszahlungVergleichService reportBewilligungAuszahlungVergleichService;

    @Nested
    class GenerateReportBewilligungAuszahlungVergleich {

        private ReportBewilligungAuszahlungVergleichDTO createProjektParameters() {
            final ReportBewilligungAuszahlungVergleichDTO parameters = mock(ReportBewilligungAuszahlungVergleichDTO.class);

            when(parameters.fb()).thenReturn(null);
            when(parameters.sbl()).thenReturn(null);
            when(parameters.bez()).thenReturn(null);
            when(parameters.ua()).thenReturn(null);
            when(parameters.kurz()).thenReturn(null);

            return parameters;
        }

        @Test
        void givenNoFilters_thenShouldGenerateCorrectGeneratedReport() {
            // Given
            final ReportBewilligungAuszahlungVergleichDTO parameters = createProjektParameters();
            final Map<String, Object> jasperParameters = new HashMap<>();
            final GeneratedReport expectedReport = mock(GeneratedReport.class);

            when(parameters.type()).thenReturn(ReportFormat.PDF);

            when(reportBewilligungAuszahlungVergleichMapper.toJasperParameters(parameters))
                    .thenReturn(jasperParameters);

            when(reportService.generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT))
                    .thenReturn(expectedReport);

            // When
            final GeneratedReport generatedReport = reportBewilligungAuszahlungVergleichService.generateReportBewilligungAuszahlungVergleich(parameters);

            // Then
            verify(reportBewilligungAuszahlungVergleichMapper)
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
            final ReportBewilligungAuszahlungVergleichDTO parameters = createProjektParameters();
            when(parameters.type()).thenReturn(ReportFormat.PDF);
            final Map<String, Object> jasperParameters = new HashMap<>();
            final GeneratedReport expectedReport = mock(GeneratedReport.class);

            when(reportBewilligungAuszahlungVergleichMapper.toJasperParameters(parameters))
                    .thenReturn(jasperParameters);

            when(reportService.generateReport(
                    jasperParameters,
                    REPORTTYPE,
                    ReportFormat.PDF,
                    SORT))
                    .thenReturn(expectedReport);

            // When
            final GeneratedReport actualReport = reportBewilligungAuszahlungVergleichService.generateReportBewilligungAuszahlungVergleich(parameters);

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
            final ReportBewilligungAuszahlungVergleichDTO parameters = createProjektParameters();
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
                    () -> reportBewilligungAuszahlungVergleichService
                            .generateReportBewilligungAuszahlungVergleich(parameters));

            // Then
            assertThat(thrown).isSameAs(exception);
            verify(searchParameterValidator)
                    .validateCommonSearchParameters(
                            new CommonSearchParameters(
                                    "123", null, null, null, null, null, null));
            verifyNoInteractions(reportBewilligungAuszahlungVergleichMapper, reportService);
        }

        @Test
        void givenEmptyFilters_thenShouldValidateCommonParametersWithoutValues() {
            // Given
            final ReportBewilligungAuszahlungVergleichDTO parameters = createProjektParameters();

            when(parameters.type()).thenReturn(ReportFormat.PDF);

            when(parameters.fb()).thenReturn("");
            when(parameters.sbl()).thenReturn("");
            when(parameters.bez()).thenReturn("");
            when(parameters.ua()).thenReturn("");
            when(parameters.kurz()).thenReturn("");

            when(reportBewilligungAuszahlungVergleichMapper.toJasperParameters(parameters))
                    .thenReturn(new HashMap<>());

            // When
            reportBewilligungAuszahlungVergleichService.generateReportBewilligungAuszahlungVergleich(parameters);

            // Then
            verify(searchParameterValidator).validateCommonSearchParameters(
                    new CommonSearchParameters(
                            "", "", "", "", null, "", null));
        }

    }

    @Nested
    class GetReportBewilligungAuszahlungVergleichFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<ProjektBasicFormContextDTO> projektContext = List.of(mock(ProjektBasicFormContextDTO.class));

            final List<FoerderbereichFormContextDTO> foerderbereichContext = List.of(mock(FoerderbereichFormContextDTO.class));

            final List<ListennameStadtbezirkslisteFormContextDTO> listennameContext = List.of(mock(ListennameStadtbezirkslisteFormContextDTO.class));

            final List<StadtbezirkFormContextDTO> stadtbezirkContext = List.of(mock(StadtbezirkFormContextDTO.class));

            final List<UnterabschnittFormContextDTO> unterabschnittContext = List.of(mock(UnterabschnittFormContextDTO.class));

            final List<KurzbezeichnungFormContextDTO> kurzbezeichnungContext = List.of(mock(KurzbezeichnungFormContextDTO.class));

            when(projektService.getProjektBasicFormContextDTOs())
                    .thenReturn(projektContext);

            when(foerderbereichService.getFoerderbereichFormContextDTOs())
                    .thenReturn(foerderbereichContext);

            when(listennameStadtbezirkslisteService
                    .getlistennameStadtbezirkslisteFormContextDTOs())
                    .thenReturn(listennameContext);

            when(stadtbezirkService.getStadtbezirkFormContextDTOs())
                    .thenReturn(stadtbezirkContext);

            when(unterabschnittService.getUnterabschnittFormContextDTOs())
                    .thenReturn(unterabschnittContext);

            when(kurzbezeichnungService.getKurzbezeichnungFormContextDTOs())
                    .thenReturn(kurzbezeichnungContext);

            // When
            final ReportBewilligungAuszahlungVergleichFormContext formContext = reportBewilligungAuszahlungVergleichService
                    .getReportBewilligungAuszahlungVergleichFormContext();

            // Then
            verify(projektService).getProjektBasicFormContextDTOs();
            verify(foerderbereichService).getFoerderbereichFormContextDTOs();

            verify(listennameStadtbezirkslisteService)
                    .getlistennameStadtbezirkslisteFormContextDTOs();

            verify(stadtbezirkService).getStadtbezirkFormContextDTOs();
            verify(unterabschnittService).getUnterabschnittFormContextDTOs();
            verify(kurzbezeichnungService).getKurzbezeichnungFormContextDTOs();

            assertThat(formContext).isNotNull();
        }
    }
}
