package de.muenchen.oss.foerdermittel.backend.foerderbereich;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichCreateDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichResponseDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichUpdateDTO;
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
class FoerderbereichServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private FoerderbereichRepository foerderbereichRepository;

    @Mock
    private FoerderbereichMapper foerderbereichMapper;

    @InjectMocks
    private FoerderbereichService unitUnderTest;

    @Nested
    class GetFoerderbereich {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final BigDecimal fb = BigDecimal.valueOf(23);
            final Foerderbereich expectedEntity = new Foerderbereich(fb, BEZEICHNUNG, null, null, null, null);

            when(foerderbereichRepository.findById(fb)).thenReturn(Optional.of(expectedEntity));

            // When
            final Foerderbereich result = unitUnderTest.getFoerderbereich(fb);

            // Then
            verify(foerderbereichRepository, times(1)).findById(fb);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal fb = BigDecimal.valueOf(99);

            when(foerderbereichRepository.findById(fb)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getFoerderbereich(fb));

            // Then
            verify(foerderbereichRepository, times(1)).findById(fb);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Foerderbereich.class.getSimpleName(), fb));
        }
    }

    @Nested
    class GetFoerderbereiche {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Foerderbereich entity1 = new Foerderbereich(BigDecimal.valueOf(1), "Test 1", false, true, false, true);
            final Foerderbereich entity2 = new Foerderbereich(BigDecimal.valueOf(2), "Test 2", false, true, false, true);
            final List<Foerderbereich> entities = Arrays.asList(entity1, entity2);
            final Page<Foerderbereich> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(foerderbereichRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Foerderbereich> result = unitUnderTest.getFoerderbereiche(pageable);

            // Then
            verify(foerderbereichRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateFoerderbereich {
        @Test
        void givenFoerderbereich_thenInsertEntityAndReturnResponse() {
            // Given
            final FoerderbereichCreateDTO createDTO = new FoerderbereichCreateDTO(1, BEZEICHNUNG, false, true, false, true);
            final Foerderbereich entityToInsert = new Foerderbereich(BigDecimal.valueOf(1), BEZEICHNUNG, false, true, false, true);
            final Foerderbereich savedEntity = new Foerderbereich(BigDecimal.valueOf(1), BEZEICHNUNG, false, true, false, true);
            final FoerderbereichResponseDTO expectedResponse = new FoerderbereichResponseDTO("1", 1, BEZEICHNUNG, false, true, false, true);
            when(foerderbereichMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(foerderbereichRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(foerderbereichMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final FoerderbereichResponseDTO result = unitUnderTest.createFoerderbereich(createDTO);

            // Then
            verify(foerderbereichMapper, times(1)).toEntity(createDTO);
            verify(foerderbereichRepository, times(1)).insert(entityToInsert);
            verify(foerderbereichMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateFoerderbereich {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final FoerderbereichUpdateDTO updateDTO = new FoerderbereichUpdateDTO("updated", true, false, true, false);
            final Foerderbereich entityToUpdate = new Foerderbereich(null, "updated", true, false, true, false);
            final Foerderbereich foundEntity = new Foerderbereich(id, BEZEICHNUNG, false, true, false, true);
            final Foerderbereich savedEntity = new Foerderbereich(id, "updated", true, false, true, false);
            final FoerderbereichResponseDTO expectedResponse = new FoerderbereichResponseDTO("1", 1, "updated", true, false, true, false);
            when(foerderbereichRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(foerderbereichMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(foerderbereichRepository.update(foundEntity)).thenReturn(savedEntity);
            when(foerderbereichMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final FoerderbereichResponseDTO result = unitUnderTest.updateFoerderbereich(updateDTO, id);

            // Then
            verify(foerderbereichRepository, times(1)).findById(id);
            verify(foerderbereichMapper, times(1)).toEntity(updateDTO);
            verify(foerderbereichMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(foerderbereichRepository, times(1)).update(foundEntity);
            verify(foerderbereichMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final FoerderbereichUpdateDTO updateDTO = new FoerderbereichUpdateDTO(BEZEICHNUNG, false, true, false, true);
            when(foerderbereichRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateFoerderbereich(updateDTO, id));

            // Then
            verify(foerderbereichRepository, times(1)).findById(id);
            verify(foerderbereichRepository, never()).update(any());
            verifyNoInteractions(foerderbereichMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Foerderbereich.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteFoerderbereich {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(foerderbereichRepository.findById(id)).thenReturn(Optional.of(new Foerderbereich()));
            Mockito.doNothing().when(foerderbereichRepository).deleteById(id);

            // When
            unitUnderTest.deleteFoerderbereich(id);

            // Then
            verify(foerderbereichRepository, times(1)).findById(id);
            verify(foerderbereichRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(foerderbereichRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteFoerderbereich(id));

            // Then
            verify(foerderbereichRepository, times(1)).findById(id);
            verify(foerderbereichRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Foerderbereich.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetFoerderbereichFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allFoerderbereiche = List.of(BigDecimal.valueOf(2), BigDecimal.valueOf(3), BigDecimal.valueOf(4));
            when(foerderbereichRepository.findAllFb()).thenReturn(allFoerderbereiche);

            // When
            final FoerderbereichFormContext formContext = unitUnderTest.getFoerderbereichFormContext();

            // Then
            verify(foerderbereichRepository, times(1)).findAllFb();
            assertThat(formContext.fbs()).isEqualTo(allFoerderbereiche);
        }

    }

    @Nested
    class GetFoerderbereichFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Foerderbereich entity1 = new Foerderbereich();
            entity1.setFb(new BigDecimal(1));
            final Foerderbereich entity2 = new Foerderbereich();
            entity2.setFb(new BigDecimal(2));
            final List<Foerderbereich> entities = List.of(entity1, entity2);

            final List<FoerderbereichFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(FoerderbereichFormContextDTO.class),
                    Mockito.mock(FoerderbereichFormContextDTO.class));

            when(foerderbereichRepository.findAllByOrderByFbAsc()).thenReturn(entities);
            when(foerderbereichMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<FoerderbereichFormContextDTO> result = unitUnderTest.getFoerderbereichFormContextDTOs();

            // Then
            verify(foerderbereichRepository, times(1)).findAllByOrderByFbAsc();
            verify(foerderbereichMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByFoerderbereich {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(foerderbereichRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByFoerderbereich(id));

            verify(foerderbereichRepository, times(1)).existsById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(foerderbereichRepository.existsById(id)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByFoerderbereich(id));

            verify(foerderbereichRepository, times(1)).existsById(id);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Foerderbereich.class.getSimpleName(),
                            id));
        }
    }
}
