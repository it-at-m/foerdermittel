package de.muenchen.oss.foerdermittel.backend.bauprogramm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammMapper;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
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
class BauprogrammServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private BauprogrammRepository bauprogrammRepository;

    @Mock
    private BauprogrammMapper bauprogrammMapper;

    @InjectMocks
    private BauprogrammService unitUnderTest;

    @Nested
    class GetBauprogramm {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final BigDecimal bauprogramm = BigDecimal.valueOf(23);
            final Bauprogramm expectedEntity = new Bauprogramm(bauprogramm, BEZEICHNUNG);

            when(bauprogrammRepository.findById(bauprogramm)).thenReturn(Optional.of(expectedEntity));

            // When
            final Bauprogramm result = unitUnderTest.getBauprogramm(bauprogramm);

            // Then
            verify(bauprogrammRepository, times(1)).findById(bauprogramm);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal bauprogramm = BigDecimal.valueOf(99);

            when(bauprogrammRepository.findById(bauprogramm)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getBauprogramm(bauprogramm));

            // Then
            verify(bauprogrammRepository, times(1)).findById(bauprogramm);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Bauprogramm.class.getSimpleName(), bauprogramm));
        }
    }

    @Nested
    class GetBauprogramme {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Bauprogramm entity1 = new Bauprogramm(BigDecimal.valueOf(1), "Test 1");
            final Bauprogramm entity2 = new Bauprogramm(BigDecimal.valueOf(2), "Test 2");
            final List<Bauprogramm> entities = Arrays.asList(entity1, entity2);
            final Page<Bauprogramm> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(bauprogrammRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Bauprogramm> result = unitUnderTest.getBauprogramme(pageable);

            // Then
            verify(bauprogrammRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateBauprogramm {
        @Test
        void givenBauprogramm_thenInsertEntityAndReturnResponse() {
            // Given
            final BauprogrammCreateDTO createDTO = new BauprogrammCreateDTO(1, BEZEICHNUNG);
            final Bauprogramm entityToInsert = new Bauprogramm(BigDecimal.valueOf(1), BEZEICHNUNG);
            final Bauprogramm savedEntity = new Bauprogramm(BigDecimal.valueOf(1), BEZEICHNUNG);
            final BauprogrammResponseDTO expectedResponse = new BauprogrammResponseDTO("1", 1, BEZEICHNUNG);
            when(bauprogrammMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(bauprogrammRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(bauprogrammMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BauprogrammResponseDTO result = unitUnderTest.createBauprogramm(createDTO);

            // Then
            verify(bauprogrammMapper, times(1)).toEntity(createDTO);
            verify(bauprogrammRepository, times(1)).insert(entityToInsert);
            verify(bauprogrammMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateBauprogramm {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final BauprogrammUpdateDTO updateDTO = new BauprogrammUpdateDTO("updated");
            final Bauprogramm entityToUpdate = new Bauprogramm(null, "updated");
            final Bauprogramm foundEntity = new Bauprogramm(id, BEZEICHNUNG);
            final Bauprogramm savedEntity = new Bauprogramm(id, "updated");
            final BauprogrammResponseDTO expectedResponse = new BauprogrammResponseDTO("1", 1, "updated");
            when(bauprogrammRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(bauprogrammMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(bauprogrammRepository.update(foundEntity)).thenReturn(savedEntity);
            when(bauprogrammMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BauprogrammResponseDTO result = unitUnderTest.updateBauprogramm(updateDTO, id);

            // Then
            verify(bauprogrammRepository, times(1)).findById(id);
            verify(bauprogrammMapper, times(1)).toEntity(updateDTO);
            verify(bauprogrammMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(bauprogrammRepository, times(1)).update(foundEntity);
            verify(bauprogrammMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final BauprogrammUpdateDTO updateDTO = new BauprogrammUpdateDTO(BEZEICHNUNG);
            when(bauprogrammRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateBauprogramm(updateDTO, id));

            // Then
            verify(bauprogrammRepository, times(1)).findById(id);
            verify(bauprogrammRepository, never()).update(any());
            verifyNoInteractions(bauprogrammMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Bauprogramm.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteBauprogramm {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(bauprogrammRepository.findById(id)).thenReturn(Optional.of(new Bauprogramm()));
            Mockito.doNothing().when(bauprogrammRepository).deleteById(id);

            // When
            unitUnderTest.deleteBauprogramm(id);

            // Then
            verify(bauprogrammRepository, times(1)).findById(id);
            verify(bauprogrammRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(bauprogrammRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteBauprogramm(id));

            // Then
            verify(bauprogrammRepository, times(1)).findById(id);
            verify(bauprogrammRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Bauprogramm.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetBauprogrammFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allBauprogramme = List.of(BigDecimal.valueOf(2), BigDecimal.valueOf(3), BigDecimal.valueOf(4));
            when(bauprogrammRepository.findAllBauprogramme()).thenReturn(allBauprogramme);

            // When
            final BauprogrammFormContext formContext = unitUnderTest.getBauprogrammFormContext();

            // Then
            verify(bauprogrammRepository, times(1)).findAllBauprogramme();
            assertThat(formContext.bauprogramme()).isEqualTo(allBauprogramme);
        }

    }

    @Nested
    class GetBauprogrammFormContextDTOs {

        @Test
        void givenEntities_thenReturnsFormContextDTOs() {
            // Given
            final List<Bauprogramm> entities = List.of(
                    new Bauprogramm(BigDecimal.valueOf(1), "Test 1"),
                    new Bauprogramm(BigDecimal.valueOf(2), "Test 2"));

            final List<BauprogrammFormContextDTO> expected = List.of(
                    Mockito.mock(BauprogrammFormContextDTO.class),
                    Mockito.mock(BauprogrammFormContextDTO.class));

            when(bauprogrammRepository.findAllByOrderByBauprogrammAsc()).thenReturn(entities);
            when(bauprogrammMapper.toFormContext(entities)).thenReturn(expected);

            // When
            final List<BauprogrammFormContextDTO> result = unitUnderTest.getBauprogrammFormContextDTOs();

            // Then
            assertThat(result).isEqualTo(expected);
            verify(bauprogrammRepository, times(1)).findAllByOrderByBauprogrammAsc();
            verify(bauprogrammMapper, times(1)).toFormContext(entities);
        }
    }

    @Nested
    class CheckExistsByBauprogramm {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(bauprogrammRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByBauprogramm(id));
        }

        @Test
        void givenIdNotExists_thenThrowsNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(bauprogrammRepository.existsById(id)).thenReturn(false);

            // When / Then
            Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByBauprogramm(id));
        }
    }

}
