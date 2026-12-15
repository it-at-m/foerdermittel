
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import static de.muenchen.oss.foerdermittel.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import de.muenchen.oss.foerdermittel.backend.TestSecurityConfiguration;
import de.muenchen.oss.foerdermittel.backend.TestUtils;
import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.antrag.AntragRepository;
import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammRepository;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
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
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektResponseDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.SiedlungsgebietRepository;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkRepository;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.core.ParameterizedTypeReference;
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
public class BewilligungIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private AntragRepository antragRepository;

    @Autowired
    private FoerderbereichRepository foerderbereichRepository;

    @Autowired
    private StadtbezirkRepository stadtbezirkRepository;

    @Autowired
    private ProjektRepository projektRepository;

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

    @Autowired
    private BewilligungRepository bewilligungRepository;

    @Container
    @ServiceConnection
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    private static final String EXISTING_PROJNR = "3325101";
    private static final String NON_EXISTING_PROJNR = "9999999";
    private static final long NON_EXISTING_ID = Long.MAX_VALUE;
    private static final LocalDate DATUM = LocalDate.of(2025, 1, 22);

    @BeforeEach
    void setUp() {
        bewilligungRepository.deleteAll();
        antragRepository.deleteAll();

        createExistingProject();
    }

    private void createExistingProject() {
        final Foerderbereich foerderbereich = new Foerderbereich(
                BigDecimal.valueOf(99), "Test", false, false, false, false);
        foerderbereichRepository.save(foerderbereich);

        final Stadtbezirk stadtbezirk = new Stadtbezirk(
                BigDecimal.valueOf(99), "Test Stadtbezirk 1");
        stadtbezirkRepository.save(stadtbezirk);

        final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("ha", "bz2");
        hauptabschnittRepository.save(hauptabschnitt);

        final Unterabschnitt unterabschnitt = new Unterabschnitt("L", "Test", hauptabschnitt);
        unterabschnittRepository.save(unterabschnitt);

        final Kurzbezeichnung kurzbezeichnung = new Kurzbezeichnung("KB1", "Test");
        kurzbezeichnungRepository.save(kurzbezeichnung);

        final Siedlungsgebiet siedlungsgebiet = new Siedlungsgebiet(new BigDecimal(1), "Test");
        siedlungsgebietRepository.save(siedlungsgebiet);

        final Bauprogramm bauprogramm = new Bauprogramm(new BigDecimal(1), "Test");
        bauprogrammRepository.save(bauprogramm);

        final Projekt projekt = new Projekt();
        projekt.setProjnr(EXISTING_PROJNR);
        projekt.setJahr("23");
        projekt.setFobFb(foerderbereich);
        projekt.setLfdnr1("1");
        projekt.setLfdnr2("1");
        projekt.setPname("Test");
        projekt.setPstrasse("Straße 1");
        projekt.setBezStadtbezirk(stadtbezirk);
        projekt.setUasUa(unterabschnitt);
        projekt.setKurKurzbez(kurzbezeichnung);
        projekt.setKrisofp(Krisofp.K);
        projekt.setKauf(false);
        projekt.setRefinanzierbar(true);

        ReflectionTestUtils.setField(projekt, AuditableEntity_.ANLAGEVON, "test");
        ReflectionTestUtils.setField(projekt, AuditableEntity_.ANLAGEDATUM, LocalDateTime.now());

        projektRepository.save(projekt);
    }

    private Antrag createExistingAntrag() {
        final Antrag antrag = new Antrag();
        antrag.setProjekt(projektRepository.findById(EXISTING_PROJNR).orElseThrow());
        antrag.setAntragstyp(Antragstyp.E);
        antrag.setAntragsdatum(DATUM);
        antrag.setGeskosten(BigDecimal.valueOf(500_000));
        antrag.setZwfkosten(BigDecimal.valueOf(250_000));
        antrag.setVorzbeg(false);
        antrag.setAsuZ(BigDecimal.valueOf(250_000));
        antrag.setAsuD(BigDecimal.ZERO);
        antrag.setAsuK(BigDecimal.ZERO);
        antrag.setBvorSuZ(BigDecimal.ZERO);
        antrag.setBvorSuD(BigDecimal.ZERO);
        antrag.setBvorSuK(BigDecimal.ZERO);

        ReflectionTestUtils.setField(antrag, AuditableEntity_.ANLAGEVON, "test");
        ReflectionTestUtils.setField(antrag, AuditableEntity_.ANLAGEDATUM, LocalDateTime.now());

        return antragRepository.save(antrag);
    }

    private static BewilligungCreateDTO createRequest(final Long antId) {
        return new BewilligungCreateDTO(
                antId,
                EXISTING_PROJNR,
                BigDecimal.ONE,
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(20_000),
                BigDecimal.valueOf(100_000),
                BigDecimal.valueOf(10_000),
                "00001",
                "Test",
                LocalDate.of(2026, 12, 23),
                Bzuwart.T,
                Krw.H);
    }

    private static BewilligungUpdateDTO updateRequest() {
        return new BewilligungUpdateDTO(
                BigDecimal.ONE,
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(20_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(20_000),
                BigDecimal.valueOf(100_000),
                BigDecimal.valueOf(10_000),
                "00001",
                "Geändert",
                LocalDate.of(2026, 12, 25),
                Bzuwart.T,
                Krw.H);
    }

    private RestTestClient.ResponseSpec post(final BewilligungCreateDTO request) {
        return restTestClient.post()
                .uri("/bewilligungen")
                .header(HttpHeaders.AUTHORIZATION, "Bearer sachbearbeitung")
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange();
    }

    private BewilligungResponseDTO createExistingBewilligung(final Long antId) {
        return post(createRequest(antId))
                .expectStatus()
                .isCreated()
                .expectBody(BewilligungResponseDTO.class)
                .returnResult()
                .getResponseBody();
    }

    @Nested
    class GetBewilligungen {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            final Antrag antrag = createExistingAntrag();
            createExistingBewilligung(antrag.getId());

            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/bewilligungen").queryParam("page", "0").build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer sachbearbeitung")
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath("$.content")
                    .value(new ParameterizedTypeReference<List<BewilligungResponseDTO>>() {
                    }, content -> assertThat(content).hasSize(1));
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    arguments("admin", HttpStatus.OK),
                    arguments("sachbearbeitung", HttpStatus.OK),
                    arguments("sachbearbeitunghaushalt", HttpStatus.OK),
                    arguments("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/bewilligungen").queryParam("page", "0").build())
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }
    }

    @Nested
    class GetBewilligungFormContext {

        @Test
        void givenNoEntitiesExist_thenReturnEmptyFormContext() {
            final BewilligungFormContext result = restTestClient.get()
                    .uri("/bewilligungen/form-context")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(BewilligungFormContext.class)
                    .returnResult()
                    .getResponseBody();

            assertThat(result).isNotNull();
            assertThat(result.antraege()).isEmpty();
            assertThat(result.bewilligungen()).isEmpty();
        }

        @Test
        void givenEntitiesExist_thenReturnCorrectFormContext() {
            final Antrag antrag = createExistingAntrag();
            final BewilligungResponseDTO bewilligung =
                    createExistingBewilligung(antrag.getId());

            final BewilligungFormContext result = restTestClient.get()
                    .uri("/bewilligungen/form-context")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(BewilligungFormContext.class)
                    .returnResult()
                    .getResponseBody();

            assertThat(result).isNotNull();

            assertThat(result.antraege()).hasSize(1);
            assertThat(result.antraege().getFirst().antId()).isEqualTo(antrag.getId());
            assertThat(result.antraege().getFirst().projnr()).isEqualTo(EXISTING_PROJNR);

            assertThat(result.bewilligungen()).hasSize(1);
            assertThat(result.bewilligungen().getFirst().id()).isEqualTo(bewilligung.id());
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    arguments("admin", HttpStatus.OK),
                    arguments("sachbearbeitung", HttpStatus.FORBIDDEN),
                    arguments("sachbearbeitunghaushalt", HttpStatus.FORBIDDEN),
                    arguments("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            restTestClient.get()
                    .uri("/bewilligungen/form-context")
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }
    }

    @Nested
    class CreateBewilligung {

        @Test
        void givenValidBewilligung_thenCreateWithAntragAndAuditFields() {
            final Antrag antrag = createExistingAntrag();

            final BewilligungResponseDTO result = createExistingBewilligung(antrag.getId());

            assertThat(result).isNotNull();
            assertThat(result.id()).isNotNull();
            assertThat(result.antId()).isEqualByComparingTo(BigDecimal.valueOf(antrag.getId()));
            assertThat(result.projnr()).isEqualTo(EXISTING_PROJNR);
            assertThat(result.pname()).isEqualTo("Test");
            assertThat(result.anlagevon()).isEqualTo("sachbearbeitung");
            assertThat(result.anlagedatum()).isNotNull();
            assertThat(result.aenderungsdatum()).isNull();
        }

        @Test
        void givenNonExistingAntrag_thenReturnNotFound() {
            post(createRequest(NON_EXISTING_ID))
                    .expectStatus()
                    .isNotFound();
        }

        @Test
        void givenNonExistingProjekt_thenReturnNotFound() {
            final Antrag antrag = createExistingAntrag();
            final BewilligungCreateDTO request = new BewilligungCreateDTO(
                    antrag.getId(),
                    NON_EXISTING_PROJNR,
                    BigDecimal.ONE,
                    BigDecimal.valueOf(2),
                    BigDecimal.valueOf(10_000),
                    BigDecimal.valueOf(10_000),
                    BigDecimal.valueOf(10_000),
                    BigDecimal.valueOf(20_000),
                    BigDecimal.valueOf(100_000),
                    BigDecimal.valueOf(10_000),
                    "00001",
                    "Test",
                    LocalDate.of(2026, 12, 23),
                    Bzuwart.T,
                    Krw.H);

            post(request).expectStatus().isNotFound();
        }

        @Test
        void givenSecondBewilligungForSameAntrag_thenReturnConflict() {
            final Antrag antrag = createExistingAntrag();
            createExistingBewilligung(antrag.getId());

            post(createRequest(antrag.getId()))
                    .expectStatus()
                    .isEqualTo(HttpStatus.CONFLICT);
        }
    }

    @Nested
    class UpdateBewilligung {

        @Test
        void givenValidUpdate_thenUpdateAndSetAuditFields() {
            final Antrag antrag = createExistingAntrag();
            final BewilligungResponseDTO existing = createExistingBewilligung(antrag.getId());

            final BewilligungResponseDTO result = restTestClient.put()
                    .uri("/bewilligungen/{id}", existing.id())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(updateRequest())
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectBody(BewilligungResponseDTO.class)
                    .returnResult()
                    .getResponseBody();

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(existing.id());
            assertThat(result.antId()).isEqualByComparingTo(BigDecimal.valueOf(antrag.getId()));
            assertThat(result.projnr()).isEqualTo(EXISTING_PROJNR);
            assertThat(result.notizen()).isEqualTo("Geändert");
            assertThat(result.anlagevon()).isEqualTo("sachbearbeitung");
            assertThat(result.aenderungvon()).isEqualTo("admin");
            assertThat(result.aenderungsdatum()).isNotNull();
        }

        @Test
        void givenNonExistingId_thenReturnNotFound() {
            restTestClient.put()
                    .uri("/bewilligungen/{id}", NON_EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(updateRequest())
                    .exchange()
                    .expectStatus()
                    .isNotFound();
        }
    }

    @Nested
    class DeleteBewilligung {

        @Test
        void givenExistingBewilligung_thenDelete() {
            final Antrag antrag = createExistingAntrag();
            final BewilligungResponseDTO bewilligung = createExistingBewilligung(antrag.getId());

            restTestClient.delete()
                    .uri("/bewilligungen/{id}", bewilligung.id())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer sachbearbeitung")
                    .exchange()
                    .expectStatus()
                    .isOk();

            assertThat(bewilligungRepository.findById(Long.valueOf(bewilligung.id()))).isEmpty();
        }

        @Test
        void givenNonExistingId_thenReturnNotFound() {
            restTestClient.delete()
                    .uri("/bewilligungen/{id}", NON_EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer sachbearbeitung")
                    .exchange()
                    .expectStatus()
                    .isNotFound();
        }
    }
}
