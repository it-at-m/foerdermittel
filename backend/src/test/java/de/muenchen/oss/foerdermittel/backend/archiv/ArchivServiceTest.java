package de.muenchen.oss.foerdermittel.backend.archiv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivCreateDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivMapper;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivResponseDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ArchivServiceTest {

    private static final Long ARCHIV_ID = 1L;
    private static final String PROJNR = "3325101";
    private static final String OTHER_PROJNR = "1234567";

    @Mock
    private ArchivRepository archivRepository;

    @Mock
    private ArchivMapper archivMapper;

    @Mock
    private ProjektService projektService;

    @InjectMocks
    private ArchivService unitUnderTest;

    @Nested
    class GetArchiveintraege {

        @Test
        void givenPageable_thenReturnPageOfEntities() {
            // Given
            final int pageNumber = 0;
            final int pageSize = 10;
            final Pageable pageable = PageRequest.of(pageNumber, pageSize);

            final Archiv archiv1 = createArchiv(1L, PROJNR);
            final Archiv archiv2 = createArchiv(2L, OTHER_PROJNR);

            final List<Archiv> entities = List.of(archiv1, archiv2);

            final Page<Archiv> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(archivRepository.findAll(pageable))
                    .thenReturn(expectedPage);

            // When
            final Page<Archiv> result = unitUnderTest.getArchive(pageable);

            // Then
            verify(archivRepository, times(1))
                    .findAll(pageable);

            assertThat(result)
                    .isEqualTo(expectedPage);
        }
    }

    @Nested
    class GetArchivFormContext {

        @Test
        void givenArchivIdsAndProjekte_thenReturnCorrectFormContext() {
            // Given
            final List<Long> archivIds = List.of(1L, 2L, 3L);

            final ProjektFormContextDTO projektDTO1 = new ProjektFormContextDTO(
                    PROJNR,
                    "Test Projekt",
                    "Test Strasse",
                    BigDecimal.valueOf(1),
                    BigDecimal.valueOf(99));

            final ProjektFormContextDTO projektDTO2 = new ProjektFormContextDTO(
                    OTHER_PROJNR,
                    "Test Projekt 2",
                    "Test Strasse 2",
                    BigDecimal.valueOf(12),
                    BigDecimal.valueOf(99));

            final List<ProjektFormContextDTO> projekte = List.of(projektDTO1, projektDTO2);

            when(archivRepository.findAllWithProjekt()).thenReturn(archivIds);

            when(projektService.getProjektFormContextDTOs()).thenReturn(projekte);

            // When
            final ArchivFormContext result = unitUnderTest.getArchivFormContext();

            // Then
            verify(archivRepository, times(1)).findAllWithProjekt();
            verify(projektService, times(1)).getProjektFormContextDTOs();

            assertThat(result.archivId()).isEqualTo(archivIds);

            assertThat(result.projekte()).containsExactly(projektDTO1, projektDTO2);
        }
    }

    @Nested
    class CreateArchiv {

        @Test
        void givenCreateDTO_thenInsertArchivAndReturnResponse() {
            // Given
            final ArchivCreateDTO dto = createDTO();
            final Archiv archiv = createArchiv(null, PROJNR);
            final Archiv savedArchiv = createArchiv(ARCHIV_ID, PROJNR);
            final ArchivResponseDTO expectedDTO = mock(ArchivResponseDTO.class);
            when(archivMapper.toEntity(dto)).thenReturn(archiv);
            when(archivRepository.insert(archiv)).thenReturn(savedArchiv);
            when(archivMapper.toDTO(savedArchiv)).thenReturn(expectedDTO);

            // When
            final ArchivResponseDTO result = unitUnderTest.createArchiv(dto);

            // Then
            verify(archivMapper).toEntity(dto);
            verify(archivRepository).insert(archiv);
            verify(archivMapper).toDTO(savedArchiv);
            assertThat(result).isSameAs(expectedDTO);
        }

        @Test
        void givenProjektDoesNotExist_thenThrowNotFoundException() {
            // Given
            final ArchivCreateDTO dto = createDTO();
            final NotFoundException exception = new NotFoundException(Projekt.class, PROJNR);
            when(archivMapper.toEntity(dto)).thenThrow(exception);

            // When
            final NotFoundException result = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.createArchiv(dto));

            // Then
            verify(archivMapper).toEntity(dto);
            verify(archivRepository, never()).insert(any(Archiv.class));
            assertThat(result).isSameAs(exception);
        }
    }

    @Nested
    class UpdateArchiv {

        @Test
        void givenArchivExists_thenUpdateArchiv() {
            // Given
            final ArchivUpdateDTO dto = updateDTO();
            final Archiv foundArchiv = createArchiv(ARCHIV_ID, PROJNR);
            final Archiv archivToUpdate = createArchiv(null, null);
            final Archiv savedArchiv = createArchiv(ARCHIV_ID, PROJNR);
            savedArchiv.setNotizen("Saved");
            final ArchivResponseDTO expectedDTO = mock(ArchivResponseDTO.class);

            when(archivRepository.findById(ARCHIV_ID))
                    .thenReturn(Optional.of(foundArchiv));
            when(archivMapper.toEntity(dto)).thenReturn(archivToUpdate);
            when(archivRepository.update(foundArchiv))
                    .thenReturn(savedArchiv);
            when(archivMapper.toDTO(savedArchiv)).thenReturn(expectedDTO);

            // When
            final ArchivResponseDTO result = unitUnderTest.updateArchiv(dto, ARCHIV_ID);

            // Then
            verify(archivRepository).findById(ARCHIV_ID);
            verify(archivMapper).toEntity(dto);
            verify(archivMapper).update(archivToUpdate, foundArchiv);
            verify(archivRepository).update(foundArchiv);
            verify(archivMapper).toDTO(savedArchiv);
            verify(projektService, never()).getProjekt(any());
            assertThat(result).isSameAs(expectedDTO);
        }

        @Test
        void givenArchivDoesNotExist_thenThrowNotFoundException() {
            // Given
            final ArchivUpdateDTO dto = updateDTO();

            when(archivRepository.findById(ARCHIV_ID)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.updateArchiv(dto, ARCHIV_ID));

            // Then
            verify(archivRepository, times(1)).findById(ARCHIV_ID);
            verify(archivMapper, never()).toEntity(dto);
            verify(archivMapper, never()).update(any(), any());
            verify(projektService, never()).getProjekt(any());
            verify(archivRepository, never()).update(any(Archiv.class));

            assertThat(exception.getMessage()).isEqualTo("The Archiv with ID " + ARCHIV_ID + " was not found.");
        }

        @Test
        void givenUpdateMappingFails_thenDoNotUpdateArchiv() {
            // Given
            final ArchivUpdateDTO dto = updateDTO();
            final Archiv foundArchiv = createArchiv(ARCHIV_ID, PROJNR);
            when(archivRepository.findById(ARCHIV_ID)).thenReturn(Optional.of(foundArchiv));
            when(archivMapper.toEntity(dto)).thenThrow(new IllegalArgumentException("Invalid update"));

            // When
            Assertions.assertThrows(IllegalArgumentException.class, () -> unitUnderTest.updateArchiv(dto, ARCHIV_ID));

            // Then
            verify(archivMapper, never()).update(any(), any());
            verify(archivRepository, never()).update(any(Archiv.class));
        }
    }

    @Nested
    class DeleteArchiv {

        @Test
        void givenArchivExists_thenDeleteArchiv() {
            // Given
            final Archiv archiv = createArchiv(ARCHIV_ID, PROJNR);

            when(archivRepository.findById(ARCHIV_ID)).thenReturn(Optional.of(archiv));

            // When
            unitUnderTest.deleteArchiv(ARCHIV_ID);

            // Then
            verify(archivRepository, times(1)).findById(ARCHIV_ID);
            verify(archivRepository, times(1)).delete(archiv);
        }

        @Test
        void givenArchivDoesNotExist_thenThrowNotFoundException() {
            // Given
            when(archivRepository.findById(ARCHIV_ID)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(
                    NotFoundException.class,
                    () -> unitUnderTest.deleteArchiv(ARCHIV_ID));

            // Then
            verify(archivRepository, times(1)).findById(ARCHIV_ID);
            verify(archivRepository, never()).delete(any(Archiv.class));

            assertThat(exception.getMessage())
                    .isEqualTo("The Archiv with ID " + ARCHIV_ID + " was not found.");
        }
    }

    private static ArchivCreateDTO createDTO() {
        return new ArchivCreateDTO(LocalDate.of(2026, 1, 10), true, false, LocalDate.of(2026, 2, 10),
                LocalDate.of(2026, 3, 10), "Archiv Test", PROJNR);
    }

    private static ArchivUpdateDTO updateDTO() {
        return new ArchivUpdateDTO(LocalDate.of(2026, 1, 10), true, false, LocalDate.of(2026, 2, 10),
                LocalDate.of(2026, 3, 10), "Archiv Test");
    }

    private static Archiv createArchiv(
            final Long id,
            final String projnr) {

        final Archiv archiv = new Archiv();

        archiv.setId(id);
        archiv.setSpeicherDatum(LocalDate.of(2026, 1, 10));
        archiv.setSpeicherAkt(true);
        archiv.setSpeicherRechnungen(false);
        archiv.setMikroDatPlan(LocalDate.of(2026, 2, 10));
        archiv.setMikroDat(LocalDate.of(2026, 3, 10));
        archiv.setNotizen("Archiv Test");

        if (projnr != null) {
            final Projekt projekt = new Projekt();
            projekt.setProjnr(projnr);
            archiv.setProjekt(projekt);
        }

        return archiv;
    }
}
