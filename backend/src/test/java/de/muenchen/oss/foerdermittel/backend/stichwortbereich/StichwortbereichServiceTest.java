package de.muenchen.oss.foerdermittel.backend.stichwortbereich;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichMapper;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichUpdateDTO;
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
public class StichwortbereichServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private StichwortbereichRepository stichwortbereichRepository;

    @Mock
    private StichwortbereichMapper stichwortbereichMapper;

    @InjectMocks
    private StichwortbereichService unitUnderTest;

    @Nested
    class GetStichwortbereiche {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Stichwortbereich entity1 = new Stichwortbereich("K", "Test 1");
            final Stichwortbereich entity2 = new Stichwortbereich("L", "Test 2");
            final List<Stichwortbereich> entities = Arrays.asList(entity1, entity2);
            final Page<Stichwortbereich> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(stichwortbereichRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Stichwortbereich> result = unitUnderTest.getStichwortbereiche(pageable);

            // Then
            verify(stichwortbereichRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateStichwortbereich {
        @Test
        void givenStichwortbereich_thenInsertEntityAndReturnResponse() {
            // Given
            final StichwortbereichCreateDTO createDTO = new StichwortbereichCreateDTO("K", BEZEICHNUNG);
            final Stichwortbereich entityToInsert = new Stichwortbereich("K", BEZEICHNUNG);
            final Stichwortbereich savedEntity = new Stichwortbereich("K", BEZEICHNUNG);
            final StichwortbereichResponseDTO expectedResponse = new StichwortbereichResponseDTO("K", "K", BEZEICHNUNG);
            when(stichwortbereichMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(stichwortbereichRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(stichwortbereichMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final StichwortbereichResponseDTO result = unitUnderTest.createStichwortbereich(createDTO);

            // Then
            verify(stichwortbereichMapper, times(1)).toEntity(createDTO);
            verify(stichwortbereichRepository, times(1)).insert(entityToInsert);
            verify(stichwortbereichMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateStichwortbereich {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "K";
            final StichwortbereichUpdateDTO updateDTO = new StichwortbereichUpdateDTO("updated");
            final Stichwortbereich entityToUpdate = new Stichwortbereich(null, "updated");
            final Stichwortbereich foundEntity = new Stichwortbereich(id, BEZEICHNUNG);
            final Stichwortbereich savedEntity = new Stichwortbereich(id, "updated");
            final StichwortbereichResponseDTO expectedResponse = new StichwortbereichResponseDTO(id, id, "updated");
            when(stichwortbereichRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(stichwortbereichMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(stichwortbereichRepository.update(foundEntity)).thenReturn(savedEntity);
            when(stichwortbereichMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final StichwortbereichResponseDTO result = unitUnderTest.updateStichwortbereich(updateDTO, id);

            // Then
            verify(stichwortbereichRepository, times(1)).findById(id);
            verify(stichwortbereichMapper, times(1)).toEntity(updateDTO);
            verify(stichwortbereichMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(stichwortbereichRepository, times(1)).update(foundEntity);
            verify(stichwortbereichMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            final StichwortbereichUpdateDTO updateDTO = new StichwortbereichUpdateDTO(BEZEICHNUNG);
            when(stichwortbereichRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateStichwortbereich(updateDTO, id));

            // Then
            verify(stichwortbereichRepository, times(1)).findById(id);
            verify(stichwortbereichRepository, never()).update(any());
            verifyNoInteractions(stichwortbereichMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Stichwortbereich.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteStichwortbereich {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "K";
            when(stichwortbereichRepository.findById(id)).thenReturn(Optional.of(new Stichwortbereich()));
            Mockito.doNothing().when(stichwortbereichRepository).deleteById(id);

            // When
            unitUnderTest.deleteStichwortbereich(id);

            // Then
            verify(stichwortbereichRepository, times(1)).findById(id);
            verify(stichwortbereichRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(stichwortbereichRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteStichwortbereich(id));

            // Then
            verify(stichwortbereichRepository, times(1)).findById(id);
            verify(stichwortbereichRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Stichwortbereich.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetStichwortbereichFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<String> allBereiche = List.of("L", "K", "M");
            when(stichwortbereichRepository.findAllStichwortbereiche()).thenReturn(allBereiche);

            // When
            final StichwortbereichFormContext formContext = unitUnderTest.getStichwortbereichFormContext();

            // Then
            verify(stichwortbereichRepository, times(1)).findAllStichwortbereiche();
            assertThat(formContext.bereiche()).isEqualTo(allBereiche);
        }

    }

    @Nested
    class GetStichwortbereichFormContextDTOs {

        @Test
        void givenEntitiesExists_thenReturnCorrectList() {
            // Given
            final List<Stichwortbereich> allBereiche = List.of(new Stichwortbereich("L", "Test"), new Stichwortbereich("K", "Test 2"),
                    new Stichwortbereich("M", "Test 3"));
            final List<StichwortbereichFormContextDTO> mappedBereiche = List.of(new StichwortbereichFormContextDTO("L", "Test"),
                    new StichwortbereichFormContextDTO("K", "Test 2"), new StichwortbereichFormContextDTO("M", "Test 3"));
            when(stichwortbereichRepository.findAllByOrderByBereichAsc()).thenReturn(allBereiche);
            when(stichwortbereichMapper.toFormContext(allBereiche)).thenReturn(mappedBereiche);

            // When
            final List<StichwortbereichFormContextDTO> result = unitUnderTest.getStichwortbereichFormContextDTOs();

            // Then
            verify(stichwortbereichRepository, times(1)).findAllByOrderByBereichAsc();
            assertThat(result)
                    .hasSize(3)
                    .extracting(
                            StichwortbereichFormContextDTO::bereich,
                            StichwortbereichFormContextDTO::bezeichnung)
                    .containsExactly(
                            tuple("L", "Test"),
                            tuple("K", "Test 2"),
                            tuple("M", "Test 3"));
        }

    }
}
