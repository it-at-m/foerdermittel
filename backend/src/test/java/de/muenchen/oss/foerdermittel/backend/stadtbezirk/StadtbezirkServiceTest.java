
package de.muenchen.oss.foerdermittel.backend.stadtbezirk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkUpdateDTO;
import java.math.BigDecimal;
import java.util.ArrayList;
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
class StadtbezirkServiceTest {

    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private StadtbezirkRepository stadtbezirkRepository;

    @Mock
    private StadtbezirkMapper stadtbezirkMapper;

    @InjectMocks
    private StadtbezirkService unitUnderTest;

    private Stadtbezirk createStadtbezirk(BigDecimal id, String bezeichnung) {
        return new Stadtbezirk(id, bezeichnung, new ArrayList<>());
    }

    @Nested
    class GetStadtbezirk {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final BigDecimal stadtbezirk = BigDecimal.valueOf(23);
            final Stadtbezirk expectedEntity = createStadtbezirk(stadtbezirk, BEZEICHNUNG);

            when(stadtbezirkRepository.findById(stadtbezirk)).thenReturn(Optional.of(expectedEntity));

            // When
            final Stadtbezirk result = unitUnderTest.getStadtbezirk(stadtbezirk);

            // Then
            verify(stadtbezirkRepository, times(1)).findById(stadtbezirk);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal stadtbezirk = BigDecimal.valueOf(99);

            when(stadtbezirkRepository.findById(stadtbezirk)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.getStadtbezirk(stadtbezirk));

            // Then
            verify(stadtbezirkRepository, times(1)).findById(stadtbezirk);

            assertThat(exception.getMessage())
                    .isEqualTo(String.format(
                            "The %s with ID %s was not found.",
                            Stadtbezirk.class.getSimpleName(),
                            stadtbezirk));
        }
    }

    @Nested
    class GetStadtbezirke {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Stadtbezirk entity1 = createStadtbezirk(BigDecimal.valueOf(1), "Test 1");
            final Stadtbezirk entity2 = createStadtbezirk(BigDecimal.valueOf(2), "Test 2");
            final List<Stadtbezirk> entities = Arrays.asList(entity1, entity2);
            final Page<Stadtbezirk> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(stadtbezirkRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Stadtbezirk> result = unitUnderTest.getStadtbezirke(pageable);

            // Then
            verify(stadtbezirkRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateStadtbezirk {

        @Test
        void givenCreateDTO_thenInsertEntityAndReturnResponseDTO() {
            // Given
            final StadtbezirkCreateDTO createDTO = new StadtbezirkCreateDTO(1, BEZEICHNUNG);
            final Stadtbezirk entityToInsert = createStadtbezirk(BigDecimal.valueOf(1), BEZEICHNUNG);
            final Stadtbezirk savedEntity = createStadtbezirk(BigDecimal.valueOf(1), BEZEICHNUNG);
            final StadtbezirkResponseDTO expected = new StadtbezirkResponseDTO("1", 1, BEZEICHNUNG);

            when(stadtbezirkMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(stadtbezirkRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(stadtbezirkMapper.toDTO(savedEntity)).thenReturn(expected);

            // When
            final StadtbezirkResponseDTO result = unitUnderTest.createStadtbezirk(createDTO);

            // Then
            verify(stadtbezirkMapper).toEntity(createDTO);
            verify(stadtbezirkRepository).insert(entityToInsert);
            verify(stadtbezirkMapper).toDTO(savedEntity);
            assertThat(result).isSameAs(expected);
        }
    }

    @Nested
    class UpdateStadtbezirk {

        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponseDTO() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final StadtbezirkUpdateDTO updateDTO = new StadtbezirkUpdateDTO("updated");
            final Stadtbezirk entityToUpdate = createStadtbezirk(null, "updated");
            final Stadtbezirk foundEntity = createStadtbezirk(id, BEZEICHNUNG);
            final Stadtbezirk savedEntity = createStadtbezirk(id, "updated");
            final StadtbezirkResponseDTO expected = new StadtbezirkResponseDTO("1", 1, "updated");

            when(stadtbezirkRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(stadtbezirkMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(stadtbezirkRepository.update(foundEntity)).thenReturn(savedEntity);
            when(stadtbezirkMapper.toDTO(savedEntity)).thenReturn(expected);

            // When
            final StadtbezirkResponseDTO result = unitUnderTest.updateStadtbezirk(updateDTO, id);

            // Then
            verify(stadtbezirkRepository).findById(id);
            verify(stadtbezirkMapper).toEntity(updateDTO);
            verify(stadtbezirkMapper).update(entityToUpdate, foundEntity);
            verify(stadtbezirkRepository).update(foundEntity);
            verify(stadtbezirkMapper).toDTO(savedEntity);
            assertThat(result).isSameAs(expected);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final StadtbezirkUpdateDTO updateDTO = new StadtbezirkUpdateDTO(BEZEICHNUNG);

            when(stadtbezirkRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.updateStadtbezirk(updateDTO, id));

            // Then
            verify(stadtbezirkRepository, times(1)).findById(id);
            verify(stadtbezirkRepository, never()).update(any(Stadtbezirk.class));
            verifyNoInteractions(stadtbezirkMapper);

            assertThat(exception.getMessage())
                    .isEqualTo(String.format(
                            "The %s with ID %s was not found.",
                            Stadtbezirk.class.getSimpleName(),
                            id));
        }
    }

    @Nested
    class DeleteStadtbezirk {

        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(stadtbezirkRepository.findById(id)).thenReturn(Optional.of(new Stadtbezirk()));
            Mockito.doNothing().when(stadtbezirkRepository).deleteById(id);

            // When
            unitUnderTest.deleteStadtbezirk(id);

            // Then
            verify(stadtbezirkRepository, times(1)).findById(id);
            verify(stadtbezirkRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(stadtbezirkRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.deleteStadtbezirk(id));

            // Then
            verify(stadtbezirkRepository, times(1)).findById(id);
            verify(stadtbezirkRepository, never()).deleteById(id);

            assertThat(exception.getMessage())
                    .isEqualTo(String.format(
                            "The %s with ID %s was not found.",
                            Stadtbezirk.class.getSimpleName(),
                            id));
        }
    }

    @Nested
    class GetStadtbezirkFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allStadtbezirke = List.of(
                    BigDecimal.valueOf(2),
                    BigDecimal.valueOf(3),
                    BigDecimal.valueOf(4));

            when(stadtbezirkRepository.findAllStadtbezirke()).thenReturn(allStadtbezirke);

            // When
            final StadtbezirkFormContext formContext = unitUnderTest.getStadtbezirkFormContext();

            // Then
            verify(stadtbezirkRepository, times(1)).findAllStadtbezirke();
            assertThat(formContext.stadtbezirke()).isEqualTo(allStadtbezirke);
        }
    }

    @Nested
    class GetStadtbezirkFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnCorrectFormContextDTOs() {
            // Given
            final Stadtbezirk entity1 = createStadtbezirk(BigDecimal.valueOf(1), "Stadtbezirk 1");
            final Stadtbezirk entity2 = createStadtbezirk(BigDecimal.valueOf(2), "Stadtbezirk 2");

            final List<Stadtbezirk> entities = List.of(entity1, entity2);

            final List<StadtbezirkFormContextDTO> expected = List.of(
                    new StadtbezirkFormContextDTO(1, "Stadtbezirk 1"),
                    new StadtbezirkFormContextDTO(2, "Stadtbezirk 2"));

            when(stadtbezirkRepository.findAllByOrderByStadtbezirkAsc()).thenReturn(entities);
            when(stadtbezirkMapper.toFormContext(entities)).thenReturn(expected);

            // When
            final List<StadtbezirkFormContextDTO> result = unitUnderTest.getStadtbezirkFormContextDTOs();

            // Then
            verify(stadtbezirkRepository, times(1)).findAllByOrderByStadtbezirkAsc();
            verify(stadtbezirkMapper, times(1)).toFormContext(entities);

            assertThat(result).containsExactlyElementsOf(expected);
        }
    }

    @Nested
    class CheckExistsByStadtbezirk {

        @Test
        void givenStadtbezirkExists_thenReturnVoid() {
            // Given
            final BigDecimal bez = BigDecimal.valueOf(1);

            when(stadtbezirkRepository.existsById(bez)).thenReturn(true);

            // When
            unitUnderTest.checkExistsByStadtbezirk(bez);

            // Then
            verify(stadtbezirkRepository, times(1)).existsById(bez);
        }

        @Test
        void givenStadtbezirkNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal bez = BigDecimal.valueOf(1);

            when(stadtbezirkRepository.existsById(bez)).thenReturn(false);

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByStadtbezirk(bez));

            // Then
            verify(stadtbezirkRepository, times(1)).existsById(bez);

            assertThat(exception.getMessage())
                    .isEqualTo(String.format(
                            "The %s with ID %s was not found.",
                            Stadtbezirk.class.getSimpleName(),
                            bez));
        }
    }
}
