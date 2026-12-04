package de.muenchen.oss.foerdermittel.backend.krankenhaus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausCreateDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausMapper;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausResponseDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausUpdateDTO;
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
class KrankenhausServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private KrankenhausRepository krankenhausRepository;

    @InjectMocks
    private KrankenhausService unitUnderTest;

    @Mock
    private KrankenhausMapper krankenhausMapper;

    @Nested
    class GetKrankenhaus {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final String krhname = "H4";
            final Krankenhaus expectedEntity = new Krankenhaus(krhname, BEZEICHNUNG);

            when(krankenhausRepository.findById(krhname)).thenReturn(Optional.of(expectedEntity));

            // When
            final Krankenhaus result = unitUnderTest.getKrankenhaus(krhname);

            // Then
            verify(krankenhausRepository, times(1)).findById(krhname);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String krhname = "99";

            when(krankenhausRepository.findById(krhname)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getKrankenhaus(krhname));

            // Then
            verify(krankenhausRepository, times(1)).findById(krhname);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Krankenhaus.class.getSimpleName(), krhname));
        }
    }

    @Nested
    class GetKrankenhaeuser {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Krankenhaus entity1 = new Krankenhaus("K", "Test 1");
            final Krankenhaus entity2 = new Krankenhaus("L", "Test 2");
            final List<Krankenhaus> entities = Arrays.asList(entity1, entity2);
            final Page<Krankenhaus> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(krankenhausRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Krankenhaus> result = unitUnderTest.getKrankenhaeuser(pageable);

            // Then
            verify(krankenhausRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateKrankenhaus {
        @Test
        void givenKrankenhaus_thenInsertEntityAndReturnResponse() {
            // Given
            final KrankenhausCreateDTO createDTO = new KrankenhausCreateDTO("K", BEZEICHNUNG);
            final Krankenhaus entityToInsert = new Krankenhaus("K", BEZEICHNUNG);
            final Krankenhaus savedEntity = new Krankenhaus("K", BEZEICHNUNG);
            final KrankenhausResponseDTO expectedResponse = new KrankenhausResponseDTO("K", "K", BEZEICHNUNG);
            when(krankenhausMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(krankenhausRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(krankenhausMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final KrankenhausResponseDTO result = unitUnderTest.createKrankenhaus(createDTO);

            // Then
            verify(krankenhausMapper, times(1)).toEntity(createDTO);
            verify(krankenhausRepository, times(1)).insert(entityToInsert);
            verify(krankenhausMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateKrankenhaus {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "K";
            final KrankenhausUpdateDTO updateDTO = new KrankenhausUpdateDTO("updated");
            final Krankenhaus entityToUpdate = new Krankenhaus(null, "updated");
            final Krankenhaus foundEntity = new Krankenhaus(id, BEZEICHNUNG);
            final Krankenhaus savedEntity = new Krankenhaus(id, "updated");
            final KrankenhausResponseDTO expectedResponse = new KrankenhausResponseDTO(id, id, "updated");
            when(krankenhausRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(krankenhausMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(krankenhausRepository.update(foundEntity)).thenReturn(savedEntity);
            when(krankenhausMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final KrankenhausResponseDTO result = unitUnderTest.updateKrankenhaus(updateDTO, id);

            // Then
            verify(krankenhausRepository, times(1)).findById(id);
            verify(krankenhausMapper, times(1)).toEntity(updateDTO);
            verify(krankenhausMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(krankenhausRepository, times(1)).update(foundEntity);
            verify(krankenhausMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            final KrankenhausUpdateDTO updateDTO = new KrankenhausUpdateDTO(BEZEICHNUNG);
            when(krankenhausRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateKrankenhaus(updateDTO, id));

            // Then
            verify(krankenhausRepository, times(1)).findById(id);
            verify(krankenhausRepository, never()).update(any());
            verifyNoInteractions(krankenhausMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Krankenhaus.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteKrankenhaus {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "K";
            when(krankenhausRepository.findById(id)).thenReturn(Optional.of(new Krankenhaus()));
            Mockito.doNothing().when(krankenhausRepository).deleteById(id);

            // When
            unitUnderTest.deleteKrankenhaus(id);

            // Then
            verify(krankenhausRepository, times(1)).findById(id);
            verify(krankenhausRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(krankenhausRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.deleteKrankenhaus(id));

            // Then
            verify(krankenhausRepository, times(1)).findById(id);
            verify(krankenhausRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Krankenhaus.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetKrankenhausFormContext {

        @Test
        void givenEntitiesExists_thenReturnCorrectFormContext() {
            // Given
            final List<String> allKrhNamen = List.of("L", "K", "M");
            when(krankenhausRepository.findAllKrhNamen()).thenReturn(allKrhNamen);

            // When
            final KrankenhausFormContext formContext = unitUnderTest.getKrankenhausFormContext();

            // Then
            verify(krankenhausRepository, times(1)).findAllKrhNamen();
            assertThat(formContext.krhNamen()).isEqualTo(allKrhNamen);
        }

    }

    @Nested
    class GetKrankenhausFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Krankenhaus entity1 = new Krankenhaus();
            final Krankenhaus entity2 = new Krankenhaus();
            final List<Krankenhaus> entities = List.of(entity1, entity2);

            final List<KrankenhausFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(KrankenhausFormContextDTO.class),
                    Mockito.mock(KrankenhausFormContextDTO.class));

            when(krankenhausRepository.findAllByOrderByKrhnameAsc()).thenReturn(entities);
            when(krankenhausMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<KrankenhausFormContextDTO> result = unitUnderTest.getKrankenhausFormContextDTOs();

            // Then
            verify(krankenhausRepository, times(1)).findAllByOrderByKrhnameAsc();
            verify(krankenhausMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByKrankenhaus {

        @Test
        void givenIdExists_thenDoesNotThrowException() {
            // Given
            final String id = "1";
            when(krankenhausRepository.existsById(id)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByKrankenhaus(id));

            verify(krankenhausRepository, times(1)).existsById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "1";
            when(krankenhausRepository.existsById(id)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByKrankenhaus(id));

            verify(krankenhausRepository, times(1)).existsById(id);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Krankenhaus.class.getSimpleName(),
                            id));
        }
    }

}
