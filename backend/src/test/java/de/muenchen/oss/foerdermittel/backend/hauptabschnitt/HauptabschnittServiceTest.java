package de.muenchen.oss.foerdermittel.backend.hauptabschnitt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittCreateDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittMapper;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittResponseDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittUpdateDTO;
import java.util.Arrays;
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
class HauptabschnittServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private HauptabschnittRepository hauptabschnittRepository;

    @Mock
    private HauptabschnittMapper hauptabschnittMapper;

    @InjectMocks
    private HauptabschnittService unitUnderTest;

    @Nested
    class GetHauptabschnitte {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Hauptabschnitt entity1 = new Hauptabschnitt("K", "Test 1");
            final Hauptabschnitt entity2 = new Hauptabschnitt("L", "Test 2");
            final List<Hauptabschnitt> entities = Arrays.asList(entity1, entity2);
            final Page<Hauptabschnitt> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(hauptabschnittRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Hauptabschnitt> result = unitUnderTest.getHauptabschnitte(pageable);

            // Then
            verify(hauptabschnittRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class GetHauptabschnitt {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final String ha = "H4";
            final Hauptabschnitt expectedEntity = new Hauptabschnitt(ha, BEZEICHNUNG);

            when(hauptabschnittRepository.findById(ha)).thenReturn(Optional.of(expectedEntity));

            // When
            final Hauptabschnitt result = unitUnderTest.getHauptabschnitt(ha);

            // Then
            verify(hauptabschnittRepository, times(1)).findById(ha);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String ha = "99";

            when(hauptabschnittRepository.findById(ha)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getHauptabschnitt(ha));

            // Then
            verify(hauptabschnittRepository, times(1)).findById(ha);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Hauptabschnitt.class.getSimpleName(), ha));
        }
    }

    @Nested
    class CreateHauptabschnitt {
        @Test
        void givenHauptabschnitt_thenInsertEntityAndReturnResponse() {
            // Given
            final HauptabschnittCreateDTO createDTO = new HauptabschnittCreateDTO("K", BEZEICHNUNG);
            final Hauptabschnitt entityToInsert = new Hauptabschnitt("K", BEZEICHNUNG);
            final Hauptabschnitt savedEntity = new Hauptabschnitt("K", BEZEICHNUNG);
            final HauptabschnittResponseDTO expectedResponse = new HauptabschnittResponseDTO("K", "K", BEZEICHNUNG);
            when(hauptabschnittMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(hauptabschnittRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(hauptabschnittMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final HauptabschnittResponseDTO result = unitUnderTest.createHauptabschnitt(createDTO);

            // Then
            verify(hauptabschnittMapper, times(1)).toEntity(createDTO);
            verify(hauptabschnittRepository, times(1)).insert(entityToInsert);
            verify(hauptabschnittMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateHauptabschnitt {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "K";
            final HauptabschnittUpdateDTO updateDTO = new HauptabschnittUpdateDTO("updated");
            final Hauptabschnitt entityToUpdate = new Hauptabschnitt(null, "updated");
            final Hauptabschnitt foundEntity = new Hauptabschnitt(id, BEZEICHNUNG);
            final Hauptabschnitt savedEntity = new Hauptabschnitt(id, "updated");
            final HauptabschnittResponseDTO expectedResponse = new HauptabschnittResponseDTO(id, id, "updated");
            when(hauptabschnittRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(hauptabschnittMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(hauptabschnittRepository.update(foundEntity)).thenReturn(savedEntity);
            when(hauptabschnittMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final HauptabschnittResponseDTO result = unitUnderTest.updateHauptabschnitt(updateDTO, id);

            // Then
            verify(hauptabschnittRepository, times(1)).findById(id);
            verify(hauptabschnittMapper, times(1)).toEntity(updateDTO);
            verify(hauptabschnittMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(hauptabschnittRepository, times(1)).update(foundEntity);
            verify(hauptabschnittMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            final HauptabschnittUpdateDTO updateDTO = new HauptabschnittUpdateDTO(BEZEICHNUNG);
            when(hauptabschnittRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateHauptabschnitt(updateDTO, id));

            // Then
            verify(hauptabschnittRepository, times(1)).findById(id);
            verify(hauptabschnittRepository, never()).update(any());
            verifyNoInteractions(hauptabschnittMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Hauptabschnitt.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteHauptabschnitt {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "K";
            when(hauptabschnittRepository.findById(id)).thenReturn(Optional.of(new Hauptabschnitt()));
            Mockito.doNothing().when(hauptabschnittRepository).deleteById(id);

            // When
            unitUnderTest.deleteHauptabschnitt(id);

            // Then
            verify(hauptabschnittRepository, times(1)).findById(id);
            verify(hauptabschnittRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(hauptabschnittRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteHauptabschnitt(id));

            // Then
            verify(hauptabschnittRepository, times(1)).findById(id);
            verify(hauptabschnittRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Hauptabschnitt.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetHauptabschnittFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<String> allHas = List.of("L", "K", "M");
            when(hauptabschnittRepository.findAllHas()).thenReturn(allHas);

            // When
            final HauptabschnittFormContext formContext = unitUnderTest.getHauptabschnittFormContext();

            // Then
            verify(hauptabschnittRepository, times(1)).findAllHas();
            assertThat(formContext.has()).isEqualTo(allHas);
        }

    }

    @Nested
    class GetHauptabschnittFormContextDTOs {

        @Test
        void givenEntitiesExists_thenReturnCorrectList() {
            // Given
            final List<Hauptabschnitt> allHas = List.of(new Hauptabschnitt("L", "Test"), new Hauptabschnitt("K", "Test 2"), new Hauptabschnitt("M", "Test 3"));
            final List<HauptabschnittFormContextDTO> mappedHas = List.of(new HauptabschnittFormContextDTO("L", "Test"),
                    new HauptabschnittFormContextDTO("K", "Test 2"), new HauptabschnittFormContextDTO("M", "Test 3"));
            when(hauptabschnittRepository.findAll()).thenReturn(allHas);
            when(hauptabschnittMapper.toFormContext(allHas)).thenReturn(mappedHas);

            // When
            final List<HauptabschnittFormContextDTO> result = unitUnderTest.getHauptabschnittFormContextDTOs();

            // Then
            verify(hauptabschnittRepository, times(1)).findAll();
            assertThat(result)
                    .hasSize(3)
                    .extracting(
                            HauptabschnittFormContextDTO::ha,
                            HauptabschnittFormContextDTO::bezeichnung)
                    .containsExactly(
                            tuple("L", "Test"),
                            tuple("K", "Test 2"),
                            tuple("M", "Test 3"));
        }

    }
}
