package de.muenchen.oss.foerdermittel.backend.kurzbezeichnungen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungFormContext;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungRepository;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungMapper;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungUpdateDTO;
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
public class KurzbezeichnungServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private KurzbezeichnungRepository kurzbezeichnungRepository;

    @Mock
    private KurzbezeichnungMapper kurzbezeichnungMapper;

    @InjectMocks
    private KurzbezeichnungService unitUnderTest;

    @Nested
    class GetKurzbezeichnung {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final String kurzbez = "H4";
            final Kurzbezeichnung expectedEntity = new Kurzbezeichnung(kurzbez, BEZEICHNUNG);

            when(kurzbezeichnungRepository.findById(kurzbez)).thenReturn(Optional.of(expectedEntity));

            // When
            final Kurzbezeichnung result = unitUnderTest.getKurzbezeichnung(kurzbez);

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(kurzbez);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String kurzbez = "99";

            when(kurzbezeichnungRepository.findById(kurzbez)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getKurzbezeichnung(kurzbez));

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(kurzbez);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Kurzbezeichnung.class.getSimpleName(), kurzbez));
        }
    }

    @Nested
    class GetKurzbezeichnungen {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Kurzbezeichnung entity1 = new Kurzbezeichnung("K", "Test 1");
            final Kurzbezeichnung entity2 = new Kurzbezeichnung("L", "Test 2");
            final List<Kurzbezeichnung> entities = Arrays.asList(entity1, entity2);
            final Page<Kurzbezeichnung> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(kurzbezeichnungRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Kurzbezeichnung> result = unitUnderTest.getKurzbezeichnungen(pageable);

            // Then
            verify(kurzbezeichnungRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateKurzbezeichnung {
        @Test
        void givenKurzbezeichnung_thenInsertEntityAndReturnResponse() {
            // Given
            final KurzbezeichnungCreateDTO createDTO = new KurzbezeichnungCreateDTO("K", BEZEICHNUNG);
            final Kurzbezeichnung entityToInsert = new Kurzbezeichnung("K", BEZEICHNUNG);
            final Kurzbezeichnung savedEntity = new Kurzbezeichnung("K", BEZEICHNUNG);
            final KurzbezeichnungResponseDTO expectedResponse = new KurzbezeichnungResponseDTO("K", "K", BEZEICHNUNG);
            when(kurzbezeichnungMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(kurzbezeichnungRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(kurzbezeichnungMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final KurzbezeichnungResponseDTO result = unitUnderTest.createKurzbezeichnung(createDTO);

            // Then
            verify(kurzbezeichnungMapper, times(1)).toEntity(createDTO);
            verify(kurzbezeichnungRepository, times(1)).insert(entityToInsert);
            verify(kurzbezeichnungMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateKurzbezeichnung {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "K";
            final KurzbezeichnungUpdateDTO updateDTO = new KurzbezeichnungUpdateDTO("updated");
            final Kurzbezeichnung entityToUpdate = new Kurzbezeichnung(null, "updated");
            final Kurzbezeichnung foundEntity = new Kurzbezeichnung(id, BEZEICHNUNG);
            final Kurzbezeichnung savedEntity = new Kurzbezeichnung(id, "updated");
            final KurzbezeichnungResponseDTO expectedResponse = new KurzbezeichnungResponseDTO(id, id, "updated");
            when(kurzbezeichnungRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(kurzbezeichnungMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(kurzbezeichnungRepository.update(foundEntity)).thenReturn(savedEntity);
            when(kurzbezeichnungMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final KurzbezeichnungResponseDTO result = unitUnderTest.updateKurzbezeichnung(updateDTO, id);

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(id);
            verify(kurzbezeichnungMapper, times(1)).toEntity(updateDTO);
            verify(kurzbezeichnungMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(kurzbezeichnungRepository, times(1)).update(foundEntity);
            verify(kurzbezeichnungMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            final KurzbezeichnungUpdateDTO updateDTO = new KurzbezeichnungUpdateDTO(BEZEICHNUNG);
            when(kurzbezeichnungRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateKurzbezeichnung(updateDTO, id));

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(id);
            verify(kurzbezeichnungRepository, never()).update(any());
            verifyNoInteractions(kurzbezeichnungMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Kurzbezeichnung.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteKurzbezeichnung {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "K";
            when(kurzbezeichnungRepository.findById(id)).thenReturn(Optional.of(new Kurzbezeichnung()));
            Mockito.doNothing().when(kurzbezeichnungRepository).deleteById(id);

            // When
            unitUnderTest.deleteKurzbezeichnung(id);

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(id);
            verify(kurzbezeichnungRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(kurzbezeichnungRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteKurzbezeichnung(id));

            // Then
            verify(kurzbezeichnungRepository, times(1)).findById(id);
            verify(kurzbezeichnungRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Kurzbezeichnung.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetKurzbezeichnungFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<String> allKurzBez = List.of("L", "K", "M");
            when(kurzbezeichnungRepository.findAllKurzbezeichnungen()).thenReturn(allKurzBez);

            // When
            final KurzbezeichnungFormContext formContext = unitUnderTest.getKurzbezeichnungFormContext();

            // Then
            verify(kurzbezeichnungRepository, times(1)).findAllKurzbezeichnungen();
            assertThat(formContext.kurzbezeichnungen()).isEqualTo(allKurzBez);
        }

    }

    @Nested
    class GetKurzbezeichnungFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Kurzbezeichnung entity1 = new Kurzbezeichnung("K", "Test 1");
            final Kurzbezeichnung entity2 = new Kurzbezeichnung("L", "Test 2");
            final List<Kurzbezeichnung> entities = List.of(entity1, entity2);

            final List<KurzbezeichnungFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(KurzbezeichnungFormContextDTO.class),
                    Mockito.mock(KurzbezeichnungFormContextDTO.class));

            when(kurzbezeichnungRepository.findAllByOrderByKurzbezAsc()).thenReturn(entities);
            when(kurzbezeichnungMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<KurzbezeichnungFormContextDTO> result = unitUnderTest.getKurzbezeichnungFormContextDTOs();

            // Then
            verify(kurzbezeichnungRepository, times(1)).findAllByOrderByKurzbezAsc();
            verify(kurzbezeichnungMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByKurzbezeichnung {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final String id = "K";
            when(kurzbezeichnungRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByKurzbezeichnung(id));

            verify(kurzbezeichnungRepository, times(1)).existsById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(kurzbezeichnungRepository.existsById(id)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByKurzbezeichnung(id));

            verify(kurzbezeichnungRepository, times(1)).existsById(id);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Kurzbezeichnung.class.getSimpleName(),
                            id));
        }
    }
}
