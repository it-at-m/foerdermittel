package de.muenchen.oss.foerdermittel.backend.bauleitung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungMapper;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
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
class BauleitungServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private BauleitungRepository bauleitungRepository;

    @Mock
    private BauleitungMapper bauleitungMapper;

    @InjectMocks
    private BauleitungService unitUnderTest;

    @Nested
    class GetBauleitungen {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Bauleitung entity1 = new Bauleitung("1", "Test 1");
            final Bauleitung entity2 = new Bauleitung("2", "Test 2");
            final List<Bauleitung> entities = Arrays.asList(entity1, entity2);
            final Page<Bauleitung> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(bauleitungRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Bauleitung> result = unitUnderTest.getBauleitungen(pageable);

            // Then
            verify(bauleitungRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateBauleitung {
        @Test
        void givenBauleitung_thenInsertEntityAndReturnResponse() {
            // Given
            final BauleitungCreateDTO createDTO = new BauleitungCreateDTO("1", BEZEICHNUNG);
            final Bauleitung entityToInsert = new Bauleitung("1", BEZEICHNUNG);
            final Bauleitung savedEntity = new Bauleitung("2", BEZEICHNUNG);
            final BauleitungResponseDTO expectedResponse = new BauleitungResponseDTO("2", "2", BEZEICHNUNG);
            when(bauleitungMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(bauleitungRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(bauleitungMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BauleitungResponseDTO result = unitUnderTest.createBauleitung(createDTO);

            // Then
            verify(bauleitungMapper, times(1)).toEntity(createDTO);
            verify(bauleitungRepository, times(1)).insert(entityToInsert);
            verify(bauleitungMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateBauleitung {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "1";
            final BauleitungUpdateDTO updateDTO = new BauleitungUpdateDTO("updated");
            final Bauleitung entityToUpdate = new Bauleitung(null, "updated");
            final Bauleitung foundEntity = new Bauleitung(id, BEZEICHNUNG);
            final Bauleitung savedEntity = new Bauleitung(id, "updated");
            final BauleitungResponseDTO expectedResponse = new BauleitungResponseDTO(id, id, "updated");
            when(bauleitungRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(bauleitungMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(bauleitungRepository.update(foundEntity)).thenReturn(savedEntity);
            when(bauleitungMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BauleitungResponseDTO result = unitUnderTest.updateBauleitung(updateDTO, id);

            // Then
            verify(bauleitungRepository, times(1)).findById(id);
            verify(bauleitungMapper, times(1)).toEntity(updateDTO);
            verify(bauleitungMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(bauleitungRepository, times(1)).update(foundEntity);
            verify(bauleitungMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "1";
            final BauleitungUpdateDTO updateDTO = new BauleitungUpdateDTO(BEZEICHNUNG);
            when(bauleitungRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateBauleitung(updateDTO, id));

            // Then
            verify(bauleitungRepository, times(1)).findById(id);
            verify(bauleitungRepository, never()).update(any());
            verifyNoInteractions(bauleitungMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Bauleitung.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteBauleitung {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "1";
            when(bauleitungRepository.findById(id)).thenReturn(Optional.of(new Bauleitung()));
            Mockito.doNothing().when(bauleitungRepository).deleteById(id);

            // When
            unitUnderTest.deleteBauleitung(id);

            // Then
            verify(bauleitungRepository, times(1)).findById(id);
            verify(bauleitungRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "1";
            when(bauleitungRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteBauleitung(id));

            // Then
            verify(bauleitungRepository, times(1)).findById(id);
            verify(bauleitungRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Bauleitung.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetBauleitungFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<String> allBauleitungen = List.of("2", "3", "4");
            when(bauleitungRepository.findAllBauleitungen()).thenReturn(allBauleitungen);

            // When
            final BauleitungFormContext formContext = unitUnderTest.getBauleitungFormContext();

            // Then
            verify(bauleitungRepository, times(1)).findAllBauleitungen();
            assertThat(formContext.bauleitungen()).isEqualTo(allBauleitungen);
        }

    }

    @Nested
    class GetBauleitungFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final List<Bauleitung> entities = List.of(new Bauleitung(), new Bauleitung());
            final List<BauleitungFormContextDTO> expectedDTOs = List.of(
                    new BauleitungFormContextDTO("1", "Test 1"),
                    new BauleitungFormContextDTO("2", "Test 2"));

            when(bauleitungRepository.findAllByOrderByBauleitungAsc()).thenReturn(entities);
            when(bauleitungMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<BauleitungFormContextDTO> result = unitUnderTest.getBauleitungFormContextDTOs();

            // Then
            verify(bauleitungRepository, times(1)).findAllByOrderByBauleitungAsc();
            verify(bauleitungMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }
}
