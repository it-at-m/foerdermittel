package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb;

import static de.muenchen.oss.foerdermittel.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.TestSecurityConfiguration;
import de.muenchen.oss.foerdermittel.backend.TestUtils;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammRepository;
import de.muenchen.oss.foerdermittel.backend.common.AuditableEntity_;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichRepository;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.HauptabschnittRepository;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungRepository;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektRepository;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.formcontext.ReportAusstehendeBewilligungenFbFormContext;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.SiedlungsgebietRepository;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkRepository;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles(profiles = { SPRING_TEST_PROFILE })
@Import(TestSecurityConfiguration.class)
class ReportAusstehendeBewilligungenFbIntegrationTest {

    private static final String REPORT_PATH = "/report/ausstehendeBewilligungenFb/";
    private static final String FORM_CONTEXT_PATH = "/report/ausstehendeBewilligungenFb/form-context";

    private static final String VALID_SORT = "PROJEKTNUMMER";

    @Container
    @ServiceConnection
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(
                    TestUtils.getImageFromDockerCompose("postgres")));

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private ProjektRepository projektRepository;

    @Autowired
    private FoerderbereichRepository foerderbereichRepository;

    @Autowired
    private StadtbezirkRepository stadtbezirkRepository;

    @Autowired
    private UnterabschnittRepository unterabschnittRepository;

    @Autowired
    private HauptabschnittRepository hauptabschnittRepository;

    @Autowired
    private KurzbezeichnungRepository kurzbezeichnungRepository;

    @Autowired
    private SiedlungsgebietRepository siedlungsgebietRepository;

    @Autowired
    private BauprogrammRepository bauprogrammRepository;

    @Nested
    class GetReportAusstehendeBewilligungenFb {

        @Test
        void givenReversedYears_thenReturnBadRequest() {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder.path(REPORT_PATH)
                            .queryParam("jahrVon", 2025)
                            .queryParam("jahrBis", 2024)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange().expectStatus().isBadRequest();
        }

        @Test
        void givenMissingSort_thenReturnPdf() {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(REPORT_PATH)
                            .queryParam("fag", true)
                            .queryParam("notiz", true)
                            .queryParam("offen", true)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectHeader()
                    .contentType(MediaType.APPLICATION_PDF);
        }

        @Test
        void givenInvalidNumericSearchParameter_thenReturnBadRequest() {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(REPORT_PATH)
                            .queryParam("fb", "NOT_A_NUMBER")
                            .queryParam("sort", VALID_SORT)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus()
                    .isBadRequest();
        }

        @Test
        void givenTooLongProjectName_thenReturnBadRequest() {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(REPORT_PATH)
                            .queryParam("pname", "A".repeat(31))
                            .queryParam("sort", VALID_SORT)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus()
                    .isBadRequest();
        }

        @Test
        void givenValidParameters_thenReturnPdf() {
            createTestData();

            final byte[] responseBody = restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(REPORT_PATH)
                            .queryParam("sort", VALID_SORT)
                            .queryParam("fag", true)
                            .queryParam("notiz", true)
                            .queryParam("offen", false)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectHeader()
                    .contentType(MediaType.APPLICATION_PDF)
                    .expectBody(byte[].class)
                    .returnResult()
                    .getResponseBody();

            assertThat(responseBody).isNotNull();
            assertThat(responseBody.length).isGreaterThan(5);
            assertThat(responseBody[0]).isEqualTo((byte) '%');
            assertThat(responseBody[1]).isEqualTo((byte) 'P');
            assertThat(responseBody[2]).isEqualTo((byte) 'D');
            assertThat(responseBody[3]).isEqualTo((byte) 'F');
            assertThat(responseBody[4]).isEqualTo((byte) '-');
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnExpectedStatus(
                final String role,
                final HttpStatus httpStatus) {

            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(REPORT_PATH)
                            .queryParam("sort", VALID_SORT)
                            .queryParam("fag", true)
                            .queryParam("notiz", true)
                            .queryParam("offen", false)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + role)
                    .exchange()
                    .expectStatus()
                    .isEqualTo(httpStatus);
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.OK),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.OK),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }
    }

    @Nested
    class GetReportAusstehendeBewilligungenFbFormContext {

        @Test
        void givenRequest_thenReturnExpectedData() {
            createTestData();

            final ReportAusstehendeBewilligungenFbFormContext result = restTestClient.get()
                    .uri(FORM_CONTEXT_PATH)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectHeader()
                    .contentType(MediaType.APPLICATION_JSON)
                    .expectBody(ReportAusstehendeBewilligungenFbFormContext.class)
                    .returnResult()
                    .getResponseBody();

            assertThat(result).isNotNull();

            assertThat(result.bezs()).isNotEmpty();
            assertThat(result.fbs()).isNotEmpty();
            assertThat(result.uas()).isNotEmpty();
            assertThat(result.kurzs()).isNotEmpty();

            assertThat(result.projs())
                    .extracting(ProjektBasicFormContextDTO::projnr)
                    .contains("1234567");
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnExpectedStatus(
                final String role,
                final HttpStatus httpStatus) {

            restTestClient.get()
                    .uri(FORM_CONTEXT_PATH)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + role)
                    .exchange()
                    .expectStatus()
                    .isEqualTo(httpStatus);
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.OK),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.OK),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }
    }

    private void createTestData() {
        final Foerderbereich foerderbereich = new Foerderbereich(
                BigDecimal.valueOf(99),
                "Test",
                false,
                false,
                false,
                false);
        foerderbereichRepository.save(foerderbereich);

        final Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.valueOf(99), "Test");
        stadtbezirkRepository.save(stadtbezirk);

        final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("ha", "bz2");
        hauptabschnittRepository.save(hauptabschnitt);

        final Unterabschnitt unterabschnitt = new Unterabschnitt("L", "Test", hauptabschnitt);
        unterabschnittRepository.save(unterabschnitt);

        final Kurzbezeichnung kurzbezeichnung = new Kurzbezeichnung("KB1", "Test");
        kurzbezeichnungRepository.save(kurzbezeichnung);

        final Siedlungsgebiet siedlungsgebiet = new Siedlungsgebiet(BigDecimal.ONE, "Test");
        siedlungsgebietRepository.save(siedlungsgebiet);

        final Bauprogramm bauprogramm = new Bauprogramm(BigDecimal.ONE, "Test");
        bauprogrammRepository.save(bauprogramm);

        final Projekt projekt = new Projekt();
        projekt.setProjnr("1234567");
        projekt.setJahr("01");
        projekt.setLfdnr1("0");
        projekt.setLfdnr2("01");
        projekt.setPname("Test");
        projekt.setPstrasse("Teststrasse");
        projekt.setFobFb(foerderbereich);
        projekt.setBezStadtbezirk(stadtbezirk);
        projekt.setUasUa(unterabschnitt);
        projekt.setKurKurzbez(kurzbezeichnung);
        projekt.setSgtSiedlungsgebiet(siedlungsgebiet);
        projekt.setBpgBauprogramm(bauprogramm);
        projekt.setKrisofp(Krisofp.K);
        projekt.setKauf(false);
        projekt.setRefinanzierbar(true);

        ReflectionTestUtils.setField(projekt, AuditableEntity_.ANLAGEVON, "test");
        ReflectionTestUtils.setField(
                projekt, AuditableEntity_.ANLAGEDATUM, LocalDateTime.now());

        projektRepository.save(projekt);
    }
}
