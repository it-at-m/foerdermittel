package de.muenchen.oss.foerdermittel.backend.siedlungsgebiet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietCreateDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietMapper;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietResponseDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietUpdateDTO;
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
class SiedlungsgebietServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private SiedlungsgebietRepository siedlungsgebietRepository;

    @Mock
    private SiedlungsgebietMapper siedlungsgebietMapper;

    @InjectMocks
    private SiedlungsgebietService unitUnderTest;

    @Nested
    class GetSiedlungsgebiet {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final BigDecimal siedlungsgebiet = BigDecimal.valueOf(23);
            final Siedlungsgebiet expectedEntity = new Siedlungsgebiet(siedlungsgebiet, BEZEICHNUNG);

            when(siedlungsgebietRepository.findById(siedlungsgebiet)).thenReturn(Optional.of(expectedEntity));

            // When
            final Siedlungsgebiet result = unitUnderTest.getSiedlungsgebiet(siedlungsgebiet);

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(siedlungsgebiet);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal siedlungsgebiet = BigDecimal.valueOf(99);

            when(siedlungsgebietRepository.findById(siedlungsgebiet)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getSiedlungsgebiet(siedlungsgebiet));

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(siedlungsgebiet);

            assertThat(exception.getMessage())
                    .isEqualTo(String.format("The %s with ID %s was not found.", Siedlungsgebiet.class.getSimpleName(), siedlungsgebiet));
        }
    }

    @Nested
    class GetSiedlungsgebiete {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Siedlungsgebiet entity1 = new Siedlungsgebiet(BigDecimal.valueOf(1), "Test 1");
            final Siedlungsgebiet entity2 = new Siedlungsgebiet(BigDecimal.valueOf(2), "Test 2");
            final List<Siedlungsgebiet> entities = Arrays.asList(entity1, entity2);
            final Page<Siedlungsgebiet> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(siedlungsgebietRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Siedlungsgebiet> result = unitUnderTest.getSiedlungsgebiete(pageable);

            // Then
            verify(siedlungsgebietRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateSiedlungsgebiet {
        @Test
        void givenSiedlungsgebiet_thenInsertEntityAndReturnResponse() {
            // Given
            final SiedlungsgebietCreateDTO createDTO = new SiedlungsgebietCreateDTO(1, BEZEICHNUNG);
            final Siedlungsgebiet entityToInsert = new Siedlungsgebiet(BigDecimal.valueOf(1), BEZEICHNUNG);
            final Siedlungsgebiet savedEntity = new Siedlungsgebiet(BigDecimal.valueOf(1), BEZEICHNUNG);
            final SiedlungsgebietResponseDTO expectedResponse = new SiedlungsgebietResponseDTO("1", 1, BEZEICHNUNG);
            when(siedlungsgebietMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(siedlungsgebietRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(siedlungsgebietMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final SiedlungsgebietResponseDTO result = unitUnderTest.createSiedlungsgebiet(createDTO);

            // Then
            verify(siedlungsgebietMapper, times(1)).toEntity(createDTO);
            verify(siedlungsgebietRepository, times(1)).insert(entityToInsert);
            verify(siedlungsgebietMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

    }

    @Nested
    class UpdateSiedlungsgebiet {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final SiedlungsgebietUpdateDTO updateDTO = new SiedlungsgebietUpdateDTO("updated");
            final Siedlungsgebiet entityToUpdate = new Siedlungsgebiet(null, "updated");
            final Siedlungsgebiet foundEntity = new Siedlungsgebiet(id, BEZEICHNUNG);
            final Siedlungsgebiet savedEntity = new Siedlungsgebiet(id, "updated");
            final SiedlungsgebietResponseDTO expectedResponse = new SiedlungsgebietResponseDTO("1", 1, "updated");
            when(siedlungsgebietRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(siedlungsgebietMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(siedlungsgebietRepository.update(foundEntity)).thenReturn(savedEntity);
            when(siedlungsgebietMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final SiedlungsgebietResponseDTO result = unitUnderTest.updateSiedlungsgebiet(updateDTO, id);

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(id);
            verify(siedlungsgebietMapper, times(1)).toEntity(updateDTO);
            verify(siedlungsgebietMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(siedlungsgebietRepository, times(1)).update(foundEntity);
            verify(siedlungsgebietMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            final SiedlungsgebietUpdateDTO updateDTO = new SiedlungsgebietUpdateDTO(BEZEICHNUNG);
            when(siedlungsgebietRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateSiedlungsgebiet(updateDTO, id));

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(id);
            verify(siedlungsgebietRepository, never()).update(any());
            verifyNoInteractions(siedlungsgebietMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Siedlungsgebiet.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteSiedlungsgebiet {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(siedlungsgebietRepository.findById(id)).thenReturn(Optional.of(new Siedlungsgebiet()));
            Mockito.doNothing().when(siedlungsgebietRepository).deleteById(id);

            // When
            unitUnderTest.deleteSiedlungsgebiet(id);

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(id);
            verify(siedlungsgebietRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(siedlungsgebietRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteSiedlungsgebiet(id));

            // Then
            verify(siedlungsgebietRepository, times(1)).findById(id);
            verify(siedlungsgebietRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Siedlungsgebiet.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetSiedlungsgebietFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<BigDecimal> allSiedlungsgebiete = List.of(BigDecimal.valueOf(2), BigDecimal.valueOf(3), BigDecimal.valueOf(4));
            when(siedlungsgebietRepository.findAllSiedlungsgebiete()).thenReturn(allSiedlungsgebiete);

            // When
            final SiedlungsgebietFormContext formContext = unitUnderTest.getSiedlungsgebietFormContext();

            // Then
            verify(siedlungsgebietRepository, times(1)).findAllSiedlungsgebiete();
            assertThat(formContext.siedlungsgebiete()).isEqualTo(allSiedlungsgebiete);
        }
    }

    @Nested
    class GetSiedlungsgebietFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Siedlungsgebiet entity1 = new Siedlungsgebiet(BigDecimal.valueOf(1), "Test 1");
            final Siedlungsgebiet entity2 = new Siedlungsgebiet(BigDecimal.valueOf(2), "Test 2");
            final List<Siedlungsgebiet> entities = List.of(entity1, entity2);

            final List<SiedlungsgebietFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(SiedlungsgebietFormContextDTO.class),
                    Mockito.mock(SiedlungsgebietFormContextDTO.class));

            when(siedlungsgebietRepository.findAllByOrderBySiedlungsgebietAsc()).thenReturn(entities);
            when(siedlungsgebietMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<SiedlungsgebietFormContextDTO> result = unitUnderTest.getSiedlungsgebietFormContextDTOs();

            // Then
            verify(siedlungsgebietRepository, times(1)).findAllByOrderBySiedlungsgebietAsc();
            verify(siedlungsgebietMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsBySiedlungsgebiet {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(siedlungsgebietRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsBySiedlungsgebiet(id));

            verify(siedlungsgebietRepository, times(1)).existsById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final BigDecimal id = BigDecimal.valueOf(1);
            when(siedlungsgebietRepository.existsById(id)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsBySiedlungsgebiet(id));

            verify(siedlungsgebietRepository, times(1)).existsById(id);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Siedlungsgebiet.class.getSimpleName(),
                            id));
        }
    }
}
