package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste;

import static de.muenchen.oss.foerdermittel.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import de.muenchen.oss.foerdermittel.backend.TestSecurityConfiguration;
import de.muenchen.oss.foerdermittel.backend.TestUtils;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkRepository;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteAssignmentResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteResponseDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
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
class StadtbezirkslisteIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Container
    @ServiceConnection
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    private static final String EXISTING_ID = "SL1";
    private static final String NON_EXISTING_ID = "ABC";

    @Autowired
    private ListennameRepository listennameRepository;

    @Autowired
    private StadtbezirkRepository stadtbezirkRepository;

    @Autowired
    private StadtbezirkslisteRepository stadtbezirkslisteRepository;

    @BeforeEach
    public void setUp() {
        listennameRepository.deleteAll();

        final Listenname exampleEntity = new Listenname("SL1", "test", List.of());
        listennameRepository.save(exampleEntity);
    }

    @Nested
    class GetStadtbezirkslisten {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/stadtbezirkslisten")
                            .queryParam("page", "0")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer sachbearbeitung")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath("$.content")
                    .value(new ParameterizedTypeReference<List<StadtbezirkslisteResponseDTO>>() {
                    }, content -> assertThat(content.size()).isEqualTo(1));
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.OK),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.OK),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/stadtbezirkslisten")
                            .queryParam("page", "0")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }

    }

    @Nested
    class CreateStadtbezirksliste {

        @Test
        void givenAssignments_thenPersistLinkedAssignmentsAndReturnDistrictName() {
            final BigDecimal districtId = BigDecimal.valueOf(94);
            final Stadtbezirk district = stadtbezirkRepository.findById(districtId)
                    .orElseGet(() -> stadtbezirkRepository.save(new Stadtbezirk(districtId, "Testbezirk 94")));
            final ListennameCreateDTO request = new ListennameCreateDTO(NON_EXISTING_ID, "Test", List.of(
                    new StadtbezirkslisteAssignmentResponseDTO(districtId, "Ignored", "Assignment")));

            restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody(StadtbezirkslisteResponseDTO.class)
                    .value(response -> assertThat(response.assignedStadtbezirke()).containsExactly(
                            new StadtbezirkslisteAssignmentResponseDTO(districtId, district.getBezeichnung(), "Assignment")));

            assertThat(stadtbezirkslisteRepository.findById(new StadtbezirkslistePrimaryKey(NON_EXISTING_ID, districtId))).get()
                    .extracting(Stadtbezirksliste::getBezeichnung).isEqualTo("Assignment");
        }

        @Test
        void givenUnknownDistrict_thenReturnNotFoundWithoutCreatingListenname() {
            final ListennameCreateDTO request = new ListennameCreateDTO(NON_EXISTING_ID, "Test", List.of(
                    new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.valueOf(999), null, "Assignment")));

            restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(request)
                    .exchange()
                    .expectStatus().isNotFound();

            assertThat(listennameRepository.findById(NON_EXISTING_ID)).isEmpty();
        }

        @Test
        void givenEntityNotExists_thenEntityIsSaved() {
            final ListennameCreateDTO requestDTO = new ListennameCreateDTO(NON_EXISTING_ID, "Test", List.of());

            final StadtbezirkslisteResponseDTO responseDTO = restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(StadtbezirkslisteResponseDTO.class)
                    .value(response -> {
                        assertThat(response).isNotNull();
                        assertThat(response.kurzbez()).isEqualTo(requestDTO.kurzbez());
                        assertThat(response.bezeichnung()).isEqualTo(requestDTO.bezeichnung());
                    })
                    .returnResult()
                    .getResponseBody();

            assertThat(responseDTO).isNotNull();
            final Optional<Listenname> entity = listennameRepository.findById(responseDTO.id());
            assertThat(entity).isPresent();
            assertThat(entity.get().getKurzbez()).isEqualTo(requestDTO.kurzbez());
            assertThat(entity.get().getBezeichnung()).isEqualTo(requestDTO.bezeichnung());
        }

        @Test
        void givenEntityAlreadyExists_thenReturnConflict() {
            final ListennameCreateDTO requestDTO = new ListennameCreateDTO(EXISTING_ID, "Test", List.of());

            restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT);
        }

        private static Stream<Arguments> invalidInputRequests() {
            return Stream.of(
                    arguments(
                            "listenname too long",
                            new ListennameCreateDTO("SL00", "Test", List.of())),
                    arguments(
                            "listenname too short",
                            new ListennameCreateDTO("", "Test", List.of())),
                    arguments(
                            "bezeichnung too short",
                            new ListennameCreateDTO("SL1", "", List.of())),
                    arguments(
                            "bezeichnung too long",
                            new ListennameCreateDTO("SL1", "a".repeat(201), List.of())));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidInputRequests")
        void givenInvalidInput_thenReturnBadRequest(
                final String description,
                final ListennameCreateDTO requestDTO) {

            restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.CREATED),
                    Arguments.of("sachbearbeitung", HttpStatus.FORBIDDEN),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.FORBIDDEN),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            final ListennameCreateDTO requestDTO = new ListennameCreateDTO(NON_EXISTING_ID, "Test", List.of());

            restTestClient.post()
                    .uri("/stadtbezirkslisten")
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }

    }

    @Nested
    class UpdateStadtbezirksliste {

        @Test
        void givenUnknownDistrict_thenReturnNotFoundWithoutUpdatingListenname() {
            final ListennameUpdateDTO request = new ListennameUpdateDTO("Changed", List.of(
                    new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.valueOf(999), null, "Assignment")));

            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(request)
                    .exchange()
                    .expectStatus().isNotFound();

            assertThat(listennameRepository.findById(EXISTING_ID)).get()
                    .extracting(Listenname::getBezeichnung).isEqualTo("test");
        }

        @Test
        void givenAssignmentsChanged_thenPersistAddedUpdatedAndRemovedAssignments() {
            final BigDecimal first = BigDecimal.valueOf(91);
            final BigDecimal second = BigDecimal.valueOf(92);
            final BigDecimal third = BigDecimal.valueOf(93);
            for (final BigDecimal id : List.of(first, second, third)) {
                if (!stadtbezirkRepository.existsById(id)) {
                    stadtbezirkRepository.save(new Stadtbezirk(id, "Testbezirk " + id));
                }
            }

            final ListennameUpdateDTO initial = new ListennameUpdateDTO("Initial", List.of(
                    new StadtbezirkslisteAssignmentResponseDTO(first, null, "First"),
                    new StadtbezirkslisteAssignmentResponseDTO(second, null, "Old")));
            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(initial)
                    .exchange()
                    .expectStatus().isOk();

            final ListennameUpdateDTO updated = new ListennameUpdateDTO("Updated", List.of(
                    new StadtbezirkslisteAssignmentResponseDTO(second, null, "Changed"),
                    new StadtbezirkslisteAssignmentResponseDTO(third, null, "New")));
            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(updated)
                    .exchange()
                    .expectStatus().isOk();

            assertThat(listennameRepository.findById(EXISTING_ID)).get()
                    .extracting(Listenname::getBezeichnung).isEqualTo("Updated");
            assertThat(stadtbezirkslisteRepository.findById(new StadtbezirkslistePrimaryKey(EXISTING_ID, first))).isEmpty();
            assertThat(stadtbezirkslisteRepository.findById(new StadtbezirkslistePrimaryKey(EXISTING_ID, second))).get()
                    .extracting(Stadtbezirksliste::getBezeichnung).isEqualTo("Changed");
            assertThat(stadtbezirkslisteRepository.findById(new StadtbezirkslistePrimaryKey(EXISTING_ID, third))).get()
                    .extracting(Stadtbezirksliste::getBezeichnung).isEqualTo("New");
        }

        @Test
        void givenEntityExists_thenEntityIsUpdated() {
            final ListennameUpdateDTO requestDTO = new ListennameUpdateDTO("Test aktualisiert", List.of());

            final StadtbezirkslisteResponseDTO responseDTO = restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(StadtbezirkslisteResponseDTO.class)
                    .value(theEntityResponseDTO -> {
                        assertNotNull(theEntityResponseDTO);
                        assertThat(theEntityResponseDTO.id()).isEqualTo(EXISTING_ID);
                        assertThat(theEntityResponseDTO.bezeichnung()).isEqualTo(requestDTO.bezeichnung());
                    })
                    .returnResult()
                    .getResponseBody();

            assertThat(responseDTO).isNotNull();
            final Optional<Listenname> entity = listennameRepository.findById(EXISTING_ID);
            assertThat(entity).isPresent();
            assertThat(entity.get().getBezeichnung()).isEqualTo(requestDTO.bezeichnung());
        }

        @Test
        void givenEntityNotExists_thenReturnNotFound() {
            final ListennameUpdateDTO requestDTO = new ListennameUpdateDTO("Test aktualisiert", List.of());

            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", NON_EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isNotFound();
        }

        private static Stream<Arguments> invalidInputRequests() {
            return Stream.of(
                    arguments(
                            "bezeichnung too short",
                            new ListennameUpdateDTO("", List.of())),
                    arguments(
                            "bezeichnung too long",
                            new ListennameUpdateDTO("a".repeat(201), List.of())));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidInputRequests")
        void givenInvalidInput_thenReturnBadRequest(
                final String description,
                final ListennameUpdateDTO requestDTO) {
            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.FORBIDDEN),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.FORBIDDEN),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            final ListennameUpdateDTO requestDTO = new ListennameUpdateDTO("Test aktualisiert", List.of());

            restTestClient.put()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .body(requestDTO)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }

    }

    @Nested
    class DeleteStadtbezirksliste {

        @Test
        void givenEntityIdExists_thenEntityIsDeleted() {
            restTestClient.delete()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isOk();

            assertThat(listennameRepository.findById(EXISTING_ID)).isEmpty();
        }

        @Test
        void givenEntityIdNotExists_thenReturnNotFound() {
            restTestClient.delete()
                    .uri("/stadtbezirkslisten/{id}", NON_EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isNotFound();
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.FORBIDDEN),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.FORBIDDEN),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            restTestClient.delete()
                    .uri("/stadtbezirkslisten/{id}", EXISTING_ID)
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }

    }

    @Nested
    class GetStadtbezirkslisteFormContext {

        @Test
        void givenNoEntitiesExist_thenReturnEmptyFormContext() {
            // Given
            listennameRepository.deleteAll();

            // When
            final StadtbezirkslisteFormContext result = restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/stadtbezirkslisten/form-context")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(StadtbezirkslisteFormContext.class)
                    .returnResult()
                    .getResponseBody();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.stadtbezirkslistenIds()).isEmpty();
        }

        @Test
        void givenEntitiesExist_thenReturnCorrectFormContext() {
            // When
            final StadtbezirkslisteFormContext result = restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/stadtbezirkslisten/form-context")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer admin")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON)
                    .expectBody(StadtbezirkslisteFormContext.class)
                    .returnResult()
                    .getResponseBody();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.stadtbezirkslistenIds()).hasSize(1);
            assertThat(result.stadtbezirkslistenIds().getFirst()).isEqualToNormalizingUnicode(EXISTING_ID);
        }

        private static Stream<Arguments> authorizationMappings() {
            return Stream.of(
                    Arguments.of("admin", HttpStatus.OK),
                    Arguments.of("sachbearbeitung", HttpStatus.FORBIDDEN),
                    Arguments.of("sachbearbeitunghaushalt", HttpStatus.FORBIDDEN),
                    Arguments.of("no-role", HttpStatus.FORBIDDEN));
        }

        @ParameterizedTest(name = "Authorization: Role ''{0}'' -> {1}")
        @MethodSource("authorizationMappings")
        void givenRole_thenReturnStatus(final String role, final HttpStatus httpStatus) {
            restTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/stadtbezirkslisten/form-context")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", role))
                    .exchange()
                    .expectStatus().isEqualTo(httpStatus);
        }
    }

}
