package de.muenchen.oss.foerdermittel.backend.unterabschnitt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.HauptabschnittService;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittCreateDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittMapper;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittResponseDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittUpdateDTO;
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
class UnterabschnittServiceTest {
    private static final String BEZEICHNUNG = "testBezeichnung";

    @Mock
    private UnterabschnittRepository unterabschnittRepository;

    @Mock
    private UnterabschnittMapper unterabschnittMapper;

    @Mock
    private HauptabschnittService hauptabschnittService;

    @InjectMocks
    private UnterabschnittService unitUnderTest;

    @Nested
    class GetUnterabschnitt {

        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final String ua = "H4";
            final Hauptabschnitt testHa = new Hauptabschnitt("H3", BEZEICHNUNG);
            final Unterabschnitt expectedEntity = new Unterabschnitt(ua, BEZEICHNUNG, testHa);

            when(unterabschnittRepository.findById(ua)).thenReturn(Optional.of(expectedEntity));

            // When
            final Unterabschnitt result = unitUnderTest.getUnterabschnitt(ua);

            // Then
            verify(unterabschnittRepository, times(1)).findById(ua);

            assertThat(result).usingRecursiveComparison().isEqualTo(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String ua = "99";

            when(unterabschnittRepository.findById(ua)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getUnterabschnitt(ua));

            // Then
            verify(unterabschnittRepository, times(1)).findById(ua);

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Unterabschnitt.class.getSimpleName(), ua));
        }
    }

    @Nested
    class GetUnterabschnitte {
        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Unterabschnitt entity1 = new Unterabschnitt("K", "Test 1", new Hauptabschnitt("H1", BEZEICHNUNG));
            final Unterabschnitt entity2 = new Unterabschnitt("L", "Test 2", new Hauptabschnitt("H2", BEZEICHNUNG));
            final List<Unterabschnitt> entities = Arrays.asList(entity1, entity2);
            final Page<Unterabschnitt> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(unterabschnittRepository.findAll(pageable)).thenReturn(expectedPage);

            // When
            final Page<Unterabschnitt> result = unitUnderTest.getUnterabschnitte(pageable);

            // Then
            verify(unterabschnittRepository, times(1)).findAll(pageable);
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class CreateUnterabschnitt {
        @Test
        void givenCreateDTO_thenInsertEntityAndReturnResponseDTO() {
            // Given
            final Hauptabschnitt testHa = new Hauptabschnitt("H3", BEZEICHNUNG);
            final UnterabschnittCreateDTO dto = new UnterabschnittCreateDTO("K", BEZEICHNUNG, testHa.getHa());
            final Unterabschnitt entityToInsert = new Unterabschnitt("K", BEZEICHNUNG, testHa);
            final Unterabschnitt savedEntity = new Unterabschnitt("K", "saved", testHa);
            final UnterabschnittResponseDTO expectedDTO = new UnterabschnittResponseDTO("K", "K", "saved", "H3", BEZEICHNUNG);

            when(unterabschnittMapper.toEntity(dto)).thenReturn(entityToInsert);
            when(unterabschnittRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(unterabschnittMapper.toDTO(savedEntity)).thenReturn(expectedDTO);

            // When
            final UnterabschnittResponseDTO result = unitUnderTest.createUnterabschnitt(dto);

            // Then
            verify(unterabschnittMapper).toEntity(dto);
            verify(unterabschnittRepository).insert(entityToInsert);
            verify(unterabschnittMapper).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedDTO);
        }
    }

    @Test
    void givenHaNotExists_thenThrowNotFoundException() {
        final String ha = "H99";
        final UnterabschnittCreateDTO dto = new UnterabschnittCreateDTO("K", BEZEICHNUNG, ha);

        when(unterabschnittMapper.toEntity(dto)).thenThrow(new NotFoundException(Hauptabschnitt.class, ha));

        Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.createUnterabschnitt(dto));
        verify(unterabschnittRepository, never()).insert(Mockito.any(Unterabschnitt.class));
    }

    @Nested
    class UpdateUnterabschnitt {
        @Test
        void givenEntityExists_thenUpdateAndReturnResponseDTO() {
            // Given
            final String id = "K";
            final String ha = "H4";
            final Hauptabschnitt storedHa = new Hauptabschnitt(ha, BEZEICHNUNG);
            final UnterabschnittUpdateDTO dto = new UnterabschnittUpdateDTO("updated");
            final Unterabschnitt entityToUpdate = new Unterabschnitt(null, "updated", null);
            final Unterabschnitt foundEntity = new Unterabschnitt(id, BEZEICHNUNG, storedHa);
            final Unterabschnitt savedEntity = new Unterabschnitt(id, "updated", storedHa);
            final UnterabschnittResponseDTO expectedDTO = new UnterabschnittResponseDTO(id, id, "updated", ha, BEZEICHNUNG);

            when(unterabschnittRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(unterabschnittMapper.toEntity(dto)).thenReturn(entityToUpdate);
            when(unterabschnittRepository.update(foundEntity)).thenReturn(savedEntity);
            when(unterabschnittMapper.toDTO(savedEntity)).thenReturn(expectedDTO);

            // When
            final UnterabschnittResponseDTO result = unitUnderTest.updateUnterabschnitt(dto, id);

            // Then
            verify(unterabschnittRepository).findById(id);
            verify(unterabschnittMapper).toEntity(dto);
            verify(unterabschnittMapper).update(entityToUpdate, foundEntity);
            verify(unterabschnittRepository).update(foundEntity);
            verify(unterabschnittMapper).toDTO(savedEntity);

            assertThat(result).isSameAs(expectedDTO);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            final UnterabschnittUpdateDTO dto = new UnterabschnittUpdateDTO(BEZEICHNUNG);

            when(unterabschnittRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateUnterabschnitt(dto, id));

            // Then
            verify(unterabschnittRepository, times(1)).findById(id);
            verify(unterabschnittMapper, never()).toEntity(dto);
            verify(unterabschnittRepository, never()).update(Mockito.any(Unterabschnitt.class));
            verify(hauptabschnittService, never()).getHauptabschnitt(Mockito.anyString());

            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Unterabschnitt.class.getSimpleName(), id));
        }
    }

    @Nested
    class DeleteUnterabschnitt {
        @Test
        void givenIdExists_thenReturnVoid() {
            // Given
            final String id = "K";
            when(unterabschnittRepository.findById(id))
                    .thenReturn(Optional.of(new Unterabschnitt()));
            Mockito.doNothing().when(unterabschnittRepository).deleteById(id);

            // When
            unitUnderTest.deleteUnterabschnitt(id);

            // Then
            verify(unterabschnittRepository, times(1)).findById(id);
            verify(unterabschnittRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "K";
            when(unterabschnittRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.deleteUnterabschnitt(id));

            // Then
            verify(unterabschnittRepository, times(1)).findById(id);
            verify(unterabschnittRepository, never()).deleteById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Unterabschnitt.class.getSimpleName(), id));
        }
    }

    @Nested
    class GetUnterabschnittFormContext {

        @Test
        void givenEntitiesExist_thenReturnCorrectFormContext() {
            // Given
            final List<String> allUas = List.of("L", "K", "M");
            final HauptabschnittFormContextDTO dto = new HauptabschnittFormContextDTO("H1", BEZEICHNUNG);

            when(unterabschnittRepository.findAllUas()).thenReturn(allUas);
            when(hauptabschnittService.getHauptabschnittFormContextDTOs())
                    .thenReturn(List.of(dto));

            // When
            final UnterabschnittFormContext formContext = unitUnderTest.getUnterabschnittFormContext();

            // Then
            verify(unterabschnittRepository).findAllUas();
            verify(hauptabschnittService).getHauptabschnittFormContextDTOs();

            assertThat(formContext.uas()).isEqualTo(allUas);
            assertThat(formContext.hasHas()).containsExactly(dto);
        }
    }

    @Nested
    class GetUnterabschnittFormContextDTOs {

        @Test
        void givenEntitiesExist_thenReturnFormContextDTOs() {
            // Given
            final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("H1", BEZEICHNUNG);
            final Unterabschnitt entity1 = new Unterabschnitt("K", "Test 1", hauptabschnitt);
            final Unterabschnitt entity2 = new Unterabschnitt("L", "Test 2", hauptabschnitt);
            final List<Unterabschnitt> entities = List.of(entity1, entity2);

            final List<UnterabschnittFormContextDTO> expectedDTOs = List.of(
                    Mockito.mock(UnterabschnittFormContextDTO.class),
                    Mockito.mock(UnterabschnittFormContextDTO.class));

            when(unterabschnittRepository.findAllByOrderByUaAsc()).thenReturn(entities);
            when(unterabschnittMapper.toFormContext(entities)).thenReturn(expectedDTOs);

            // When
            final List<UnterabschnittFormContextDTO> result = unitUnderTest.getUnterabschnittFormContextDTOs();

            // Then
            verify(unterabschnittRepository, times(1)).findAllByOrderByUaAsc();
            verify(unterabschnittMapper, times(1)).toFormContext(entities);
            assertThat(result).isEqualTo(expectedDTOs);
        }
    }

    @Nested
    class CheckExistsByUnterabschnitt {

        @Test
        void givenKurzformExists_thenDoesNotThrowException() {
            // Given
            final String kurzform = "K";
            when(unterabschnittRepository.existsById(kurzform)).thenReturn(true);

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> unitUnderTest.checkExistsByUnterabschnitt(kurzform));

            verify(unterabschnittRepository, times(1)).existsById(kurzform);
        }

        @Test
        void givenKurzformNotExists_thenThrowNotFoundException() {
            // Given
            final String kurzform = "K";
            when(unterabschnittRepository.existsById(kurzform)).thenReturn(false);

            // When / Then
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.checkExistsByUnterabschnitt(kurzform));

            verify(unterabschnittRepository, times(1)).existsById(kurzform);
            assertThat(exception.getMessage()).isEqualTo(
                    String.format(
                            "The %s with ID %s was not found.",
                            Unterabschnitt.class.getSimpleName(),
                            kurzform));
        }
    }
}
