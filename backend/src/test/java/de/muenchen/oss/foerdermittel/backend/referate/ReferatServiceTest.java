package de.muenchen.oss.foerdermittel.backend.referate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.referat.Referat;
import de.muenchen.oss.foerdermittel.backend.referat.ReferatFormContext;
import de.muenchen.oss.foerdermittel.backend.referat.ReferatRepository;
import de.muenchen.oss.foerdermittel.backend.referat.ReferatService;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatCreateDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatMapper;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatResponseDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatUpdateDTO;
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
class ReferatServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private ReferatRepository referatRepository;

    @InjectMocks
    private ReferatService unitUnderTest;

    @Mock
    private ReferatMapper referatMapper;

    @Nested
    class GetReferate {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Referat entity1 = new Referat(BigDecimal.valueOf(1), "Test 1");
            final Referat entity2 = new Referat(BigDecimal.valueOf(2), "Test 2");
            final List<Referat> entities = Arrays.asList(entity1, entity2);
            final Page<Referat> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(referatRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Referat> result = unitUnderTest.getReferate(pageable);

            // Then
            verify(referatRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateReferat {
        @Test
        void givenReferat_thenInsertEntityAndReturnResponse() {
            // Given
            final ReferatCreateDTO createDTO = new ReferatCreateDTO(1, BEZEICHNUNG);
            final Referat entityToInsert = new Referat(BigDecimal.valueOf(1), BEZEICHNUNG);
            final Referat savedEntity = new Referat(BigDecimal.valueOf(1), BEZEICHNUNG);
            final ReferatResponseDTO expectedResponse = new ReferatResponseDTO("1", 1, BEZEICHNUNG);
            when(referatMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(referatRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(referatMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final ReferatResponseDTO result = unitUnderTest.createReferat(createDTO);

            // Then
            verify(referatMapper, times(1)).toEntity(createDTO);
            verify(referatRepository, times(1)).insert(entityToInsert);
            verify(referatMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateReferat {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final ReferatUpdateDTO updateDTO = new ReferatUpdateDTO("updated");
            final Referat entityToUpdate = new Referat(null, "updated");
            final Referat foundEntity = new Referat(id, BEZEICHNUNG);
            final Referat savedEntity = new Referat(id, "updated");
            final ReferatResponseDTO expectedResponse = new ReferatResponseDTO("1", 1, "updated");
            when(referatRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(referatMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(referatRepository.update(foundEntity)).thenReturn(savedEntity);
            when(referatMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final ReferatResponseDTO result = unitUnderTest.updateReferat(updateDTO, id);

            // Then
            verify(referatRepository, times(1)).findById(id);
            verify(referatMapper, times(1)).toEntity(updateDTO);
            verify(referatMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(referatRepository, times(1)).update(foundEntity);
            verify(referatMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final ReferatUpdateDTO updateDTO = new ReferatUpdateDTO(BEZEICHNUNG);
            when(referatRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateReferat(updateDTO, id));

            // Then
            verify(referatRepository, times(1)).findById(id);
            verify(referatRepository, never()).update(any());
            verifyNoInteractions(referatMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Referat.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteReferat {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(referatRepository.findById(id)).thenReturn(Optional.of(new Referat()));
            Mockito.doNothing().when(referatRepository).deleteById(id);

            // When
            unitUnderTest.deleteReferat(id);

            // Then
            verify(referatRepository, times(1)).findById(id);
            verify(referatRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(referatRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteReferat(id));

            // Then
            verify(referatRepository, times(1)).findById(id);
            verify(referatRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Referat.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetReferatFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allReferate = List.of(BigDecimal.valueOf(2), BigDecimal.valueOf(3), BigDecimal.valueOf(4));
            when(referatRepository.findAllRefNr()).thenReturn(allReferate);

            // When
            final ReferatFormContext formContext = unitUnderTest.getReferatFormContext();

            // Then
            verify(referatRepository, times(1)).findAllRefNr();
            assertThat(formContext.refNrs()).isEqualTo(allReferate);
        }

    }

    @Nested
    class GetReferatFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Referat entity1 = new Referat();
            final Referat entity2 = new Referat();
            final List<Referat> entities = List.of(entity1, entity2);

            final List<ReferatFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(ReferatFormContextDTO.class),
                    Mockito.mock(ReferatFormContextDTO.class));

            when(referatRepository.findAllByOrderByRefnrAsc()).thenReturn(entities);
            when(referatMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<ReferatFormContextDTO> result = unitUnderTest.getReferatFormContextDTOs();

            // Then
            verify(referatRepository, times(1)).findAllByOrderByRefnrAsc();
            verify(referatMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByReferat {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(referatRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByReferat(id));

            verify(referatRepository, times(1)).existsById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(referatRepository.existsById(id)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByReferat(id));

            verify(referatRepository, times(1)).existsById(id);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Referat.class.getSimpleName(),
                            id));
        }
    }
}
