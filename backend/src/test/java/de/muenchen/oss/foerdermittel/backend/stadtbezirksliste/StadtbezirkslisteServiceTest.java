package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteAssignmentResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteResponseDTO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class StadtbezirkslisteServiceTest {

    private static final String KURZBEZ = "ABC";
    private static final String BEZEICHNUNG = "Test Liste";

    @Mock
    private ListennameRepository listennameRepository;

    @Mock
    private StadtbezirkslisteRepository stadtbezirkslisteRepository;

    @Mock
    private ListennameStadtbezirkslisteMapper listennameStadtbezirkslisteMapper;

    @InjectMocks
    private ListennameStadtbezirkslisteService unitUnderTest;

    @Nested
    class GetListennamen {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final Pageable pageable = PageRequest.of(0, 10);
            final Listenname entity = new Listenname(KURZBEZ, BEZEICHNUNG, List.of());
            final Page<Listenname> expectedPage = new PageImpl<>(List.of(entity));

            when(listennameRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Listenname> result = unitUnderTest.getListennamen(pageable);

            // Then
            verify(listennameRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class GetStadtbezirksListeFormContext {

        @Test
        void givenKurzbezeichnungenExists_thenReturnFormContext() {
            // Given
            final List<String> kurzbezeichnungen = List.of("ABC", "DEF");
            when(listennameRepository.findAllKurzBezn()).thenReturn(kurzbezeichnungen);

            // When
            final StadtbezirkslisteFormContext result = unitUnderTest.getStadtbezirksListeFormContext();

            // Then
            verify(listennameRepository, times(1)).findAllKurzBezn();
            assertThat(result.stadtbezirkslistenIds()).isEqualTo(kurzbezeichnungen);
        }
    }

    @Nested
    class CreateListenname {

        @Test
        void givenCreateDTO_thenInsertEntityAndReturnResponseDTO() {
            // Given
            final StadtbezirkslisteAssignmentResponseDTO assignmentDTO = new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.ONE, "Bezirk", "Test");
            final ListennameCreateDTO createDTO = new ListennameCreateDTO(KURZBEZ, BEZEICHNUNG, List.of(assignmentDTO));
            final Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Bezirk", new ArrayList<>());
            final Stadtbezirksliste assignment = new Stadtbezirksliste(null, null, stadtbezirk, "Test");
            final Listenname entity = new Listenname(KURZBEZ, BEZEICHNUNG, new ArrayList<>(List.of(assignment)));
            final Listenname savedEntity = new Listenname(KURZBEZ, BEZEICHNUNG, List.of(assignment));
            final StadtbezirkslisteResponseDTO expected = new StadtbezirkslisteResponseDTO(KURZBEZ, KURZBEZ, BEZEICHNUNG, List.of(assignmentDTO));

            when(listennameStadtbezirkslisteMapper.toEntity(createDTO)).thenReturn(entity);
            when(listennameRepository.insert(entity)).thenAnswer(_ -> {
                assertThat(assignment.getListenName()).isSameAs(entity);
                assertThat(assignment.getId()).isEqualTo(new StadtbezirkslistePrimaryKey(KURZBEZ, BigDecimal.ONE));
                return savedEntity;
            });
            when(listennameStadtbezirkslisteMapper.toDTO(savedEntity)).thenReturn(expected);

            // When
            final StadtbezirkslisteResponseDTO result = unitUnderTest.createListenname(createDTO);

            // Then
            verify(listennameStadtbezirkslisteMapper).toEntity(createDTO);
            verify(listennameRepository, times(1)).insert(entity);
            verify(listennameStadtbezirkslisteMapper).toDTO(savedEntity);
            assertThat(result).isSameAs(expected);
        }
    }

    @Nested
    class UpdateListenname {

        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponseDTO() {
            // Given
            final Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Bezirk", new ArrayList<>());
            final Stadtbezirksliste oldAssignment = new Stadtbezirksliste(null, null, stadtbezirk, "old");
            final Listenname foundEntity = new Listenname(KURZBEZ, "old", new ArrayList<>(List.of(oldAssignment)));
            final Stadtbezirksliste newAssignment = new Stadtbezirksliste(null, null, stadtbezirk, "new");
            final StadtbezirkslisteAssignmentResponseDTO assignmentDTO = new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.ONE, "Bezirk", "new");
            final ListennameUpdateDTO updateDTO = new ListennameUpdateDTO(BEZEICHNUNG, List.of(assignmentDTO));
            final Listenname updateEntity = new Listenname(null, BEZEICHNUNG, List.of(newAssignment));
            final Listenname savedEntity = new Listenname(KURZBEZ, BEZEICHNUNG, List.of(newAssignment));
            final StadtbezirkslisteResponseDTO expected = new StadtbezirkslisteResponseDTO(KURZBEZ, KURZBEZ, BEZEICHNUNG, List.of(assignmentDTO));

            when(listennameRepository.findById(KURZBEZ))
                    .thenReturn(Optional.of(foundEntity));
            when(listennameStadtbezirkslisteMapper.toEntity(updateDTO)).thenReturn(updateEntity);
            when(listennameRepository.update(foundEntity))
                    .thenReturn(savedEntity);
            when(listennameStadtbezirkslisteMapper.toDTO(savedEntity)).thenReturn(expected);

            // When
            final StadtbezirkslisteResponseDTO result = unitUnderTest.updateListenname(updateDTO, KURZBEZ);

            // Then
            verify(listennameRepository, times(1)).findById(KURZBEZ);
            verify(listennameStadtbezirkslisteMapper).toEntity(updateDTO);
            verify(listennameStadtbezirkslisteMapper).update(updateEntity, foundEntity);
            verify(listennameRepository, times(1)).update(foundEntity);
            verify(listennameStadtbezirkslisteMapper).toDTO(savedEntity);
            assertThat(result).isSameAs(expected);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final ListennameUpdateDTO updateDTO = new ListennameUpdateDTO(BEZEICHNUNG, List.of());

            when(listennameRepository.findById(KURZBEZ))
                    .thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.updateListenname(updateDTO, KURZBEZ));

            // Then
            verify(listennameRepository, times(1)).findById(KURZBEZ);
            verify(listennameRepository, never()).update(any(Listenname.class));
            verifyNoInteractions(listennameStadtbezirkslisteMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Listenname.class.getSimpleName(), KURZBEZ));
        }
    }

    @Nested
    class DeleteListenname {

        @Test
        void givenKurzbezExists_thenDeleteEntity() {
            // Given
            Listenname listenname = new Listenname();

            when(stadtbezirkslisteRepository.existsByListenNameKurzbez(KURZBEZ))
                    .thenReturn(false);

            when(listennameRepository.findById(KURZBEZ))
                    .thenReturn(Optional.of(listenname));

            // When
            unitUnderTest.deleteListenname(KURZBEZ);

            // Then
            verify(stadtbezirkslisteRepository)
                    .existsByListenNameKurzbez(KURZBEZ);

            verify(listennameRepository)
                    .findById(KURZBEZ);

            verify(listennameRepository)
                    .delete(listenname);
        }

        @Test
        void givenKurzbezNotExists_thenThrowNotFoundException() {
            // Given
            when(listennameRepository.findById(KURZBEZ))
                    .thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.deleteListenname(KURZBEZ));

            // Then
            verify(listennameRepository, times(1)).findById(KURZBEZ);
            verify(listennameRepository, never()).deleteById(KURZBEZ);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Listenname.class.getSimpleName(), KURZBEZ));
        }
    }

    @Nested
    class GetListennameStadtbezirkslisteFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Listenname entity1 = new Listenname("ABC", "Liste A", List.of());
            final Listenname entity2 = new Listenname("DEF", "Liste B", List.of());
            final List<Listenname> entities = List.of(entity1, entity2);

            final List<ListennameStadtbezirkslisteFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(ListennameStadtbezirkslisteFormContextDTO.class),
                    Mockito.mock(ListennameStadtbezirkslisteFormContextDTO.class));

            when(listennameRepository.findAllByOrderByKurzbezAsc()).thenReturn(entities);
            when(listennameStadtbezirkslisteMapper.toFormContext(entities))
                    .thenReturn(expectedDTOs);

            // When
            final List<ListennameStadtbezirkslisteFormContextDTO> result = unitUnderTest.getlistennameStadtbezirkslisteFormContextDTOs();

            // Then
            verify(listennameRepository, times(1)).findAllByOrderByKurzbezAsc();
            verify(listennameStadtbezirkslisteMapper, times(1))
                    .toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByListenname {

        @Test
        void givenListennameExists_thenDoesNotThrowException() {
            // Given
            when(listennameRepository.existsById(KURZBEZ)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByListenname(KURZBEZ));

            verify(listennameRepository, times(1)).existsById(KURZBEZ);
        }

        @Test
        void givenListennameNotExists_thenThrowNotFoundException() {
            // Given
            when(listennameRepository.existsById(KURZBEZ)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByListenname(KURZBEZ));

            verify(listennameRepository, times(1)).existsById(KURZBEZ);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Listenname.class.getSimpleName(),
                            KURZBEZ));
        }
    }
}
