package de.muenchen.oss.foerdermittel.backend.traeger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerCreateDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerMapper;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerResponseDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerUpdateDTO;
import java.math.BigDecimal;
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
class TraegerServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private TraegerRepository traegerRepository;

    @Mock
    private TraegerMapper traegerMapper;

    @InjectMocks
    private TraegerService unitUnderTest;

    @Nested
    class GetTraeger {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Traeger entity1 = new Traeger(BigDecimal.valueOf(1), "Test 1");
            final Traeger entity2 = new Traeger(BigDecimal.valueOf(2), "Test 2");
            final List<Traeger> entities = Arrays.asList(entity1, entity2);
            final Page<Traeger> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(traegerRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Traeger> result = unitUnderTest.getTraeger(pageable);

            // Then
            verify(traegerRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateTraeger {
        @Test
        void givenTraeger_thenInsertEntityAndReturnResponse() {
            // Given
            final TraegerCreateDTO createDTO = new TraegerCreateDTO(1, BEZEICHNUNG);
            final Traeger entityToInsert = new Traeger(BigDecimal.valueOf(1), BEZEICHNUNG);
            final Traeger savedEntity = new Traeger(BigDecimal.valueOf(1), BEZEICHNUNG);
            final TraegerResponseDTO expectedResponse = new TraegerResponseDTO("1", 1, BEZEICHNUNG);
            when(traegerMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(traegerRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(traegerMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final TraegerResponseDTO result = unitUnderTest.createTraeger(createDTO);

            // Then
            verify(traegerMapper, times(1)).toEntity(createDTO);
            verify(traegerRepository, times(1)).insert(entityToInsert);
            verify(traegerMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateTraeger {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final TraegerUpdateDTO updateDTO = new TraegerUpdateDTO("updated");
            final Traeger entityToUpdate = new Traeger(null, "updated");
            final Traeger foundEntity = new Traeger(id, BEZEICHNUNG);
            final Traeger savedEntity = new Traeger(id, "updated");
            final TraegerResponseDTO expectedResponse = new TraegerResponseDTO("1", 1, "updated");
            when(traegerRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(traegerMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(traegerRepository.update(foundEntity)).thenReturn(savedEntity);
            when(traegerMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final TraegerResponseDTO result = unitUnderTest.updateTraeger(updateDTO, id);

            // Then
            verify(traegerRepository, times(1)).findById(id);
            verify(traegerMapper, times(1)).toEntity(updateDTO);
            verify(traegerMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(traegerRepository, times(1)).update(foundEntity);
            verify(traegerMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final TraegerUpdateDTO updateDTO = new TraegerUpdateDTO(BEZEICHNUNG);
            when(traegerRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateTraeger(updateDTO, id));

            // Then
            verify(traegerRepository, times(1)).findById(id);
            verify(traegerRepository, never()).update(any());
            verifyNoInteractions(traegerMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Traeger.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteTraeger {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final Traeger existingTraeger = new Traeger(id, "delete");
            when(traegerRepository.findById(id)).thenReturn(Optional.of(existingTraeger));
            Mockito.doNothing().when(traegerRepository).deleteById(id);

            // When
            unitUnderTest.deleteTraeger(id);

            // Then
            verify(traegerRepository, times(1)).findById(id);
            verify(traegerRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(traegerRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteTraeger(id));

            // Then
            verify(traegerRepository, times(1)).findById(id);
            verify(traegerRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Traeger.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetTraegerFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allTraeger = List.of(BigDecimal.valueOf(2), BigDecimal.valueOf(3), BigDecimal.valueOf(4));
            when(traegerRepository.findAllKurzformen()).thenReturn(allTraeger);

            // When
            final TraegerFormContext formContext = unitUnderTest.getTraegerFormContext();

            // Then
            verify(traegerRepository, times(1)).findAllKurzformen();
            assertThat(formContext.kurzformen()).isEqualTo(allTraeger);
        }

    }

    @Nested
    class GetTraegerFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Traeger entity1 = new Traeger(BigDecimal.ONE, "Test 1");
            final Traeger entity2 = new Traeger(BigDecimal.TWO, "Test 2");
            final List<Traeger> entities = List.of(entity1, entity2);

            final List<TraegerFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(TraegerFormContextDTO.class),
                    Mockito.mock(TraegerFormContextDTO.class));

            when(traegerRepository.findAllByOrderByKurzformAsc()).thenReturn(entities);
            when(traegerMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<TraegerFormContextDTO> result = unitUnderTest.getTraegerFormContextDTOs();

            // Then
            verify(traegerRepository).findAllByOrderByKurzformAsc();
            verify(traegerMapper).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByTraeger {
        @Test
        void givenKurzformNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal kurzform = BigDecimal.ONE;

            when(traegerRepository.existsById(kurzform)).thenReturn(false);

            // When / Then
            final NotFoundException exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByTraeger(kurzform));

            verify(traegerRepository).existsById(kurzform);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Traeger.class.getSimpleName(),
                            kurzform));
        }
    }
}
