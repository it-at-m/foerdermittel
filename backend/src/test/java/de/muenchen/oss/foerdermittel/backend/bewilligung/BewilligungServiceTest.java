
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.antrag.AntragRepository;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BewilligungServiceTest {

    private static final Long ANTID = 1L;
    private static final Long BEWILLIGUNG_ID = 1L;
    private static final String PROJNR = "3325101";

    @Mock
    private BewilligungRepository bewilligungRepository;

    @Mock
    private AntragRepository antragRepository;

    @Mock
    private BewilligungMapper bewilligungMapper;

    @InjectMocks
    private BewilligungService unitUnderTest;

    private static Bewilligung bewilligung() {
        final Bewilligung bewilligung = new Bewilligung();
        bewilligung.setId(BEWILLIGUNG_ID);
        return bewilligung;
    }

    private static BewilligungCreateDTO createDTO() {
        return new BewilligungCreateDTO(
                ANTID,
                PROJNR,
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(20_000),
                BigDecimal.valueOf(100_000),
                BigDecimal.valueOf(10_000),
                "00001",
                "Notizen",
                LocalDate.of(2026, 12, 23),
                Bzuwart.T,
                Krw.H);
    }

    private static BewilligungUpdateDTO updateDTO() {
        return new BewilligungUpdateDTO(
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(10_000),
                BigDecimal.valueOf(20_000),
                BigDecimal.valueOf(100_000),
                BigDecimal.valueOf(10_000),
                "00001",
                "Geändert",
                LocalDate.of(2026, 12, 25),
                Bzuwart.T,
                Krw.H);
    }

    @Nested
    class GetBewilligungen {

        @Test
        void givenBewilligungen_thenReturnPage() {
            final Bewilligung bewilligung = bewilligung();
            final BewilligungResponseDTO response = Mockito.mock(BewilligungResponseDTO.class);
            final PageRequest pageable = PageRequest.of(0, 10);

            when(bewilligungRepository.findAll(pageable))
                    .thenReturn(new PageImpl<>(List.of(bewilligung)));
            when(bewilligungMapper.toDTO(bewilligung)).thenReturn(response);

            assertThat(unitUnderTest.getBewilligungen(pageable).getContent())
                    .containsExactly(response);

            verify(bewilligungMapper).toDTO(bewilligung);
        }
    }

    @Nested
    class GetBewilligungFormContext {

        @Test
        void givenFormContextData_thenReturnFormContext() {
            when(antragRepository.findAllBasic()).thenReturn(List.of());

            final BewilligungFormContext result = unitUnderTest.getBewilligungFormContext();

            assertThat(result.antraege()).isEmpty();
            assertThat(result.krws()).containsExactly(Krw.values());
            assertThat(result.bzuwarts()).containsExactly(Bzuwart.values());

            verify(bewilligungRepository).findAllByOrderByIdAsc();
            verify(bewilligungMapper).toFormContext(List.of());
            verify(antragRepository).findAllBasic();
        }
    }

    @Nested
    class CreateBewilligung {

        @Test
        void givenExistingBewilligungForAntrag_thenThrowConflict() {
            final BewilligungCreateDTO dto = createDTO();

            when(bewilligungRepository.existsByAntragId(ANTID)).thenReturn(true);

            assertThatThrownBy(() -> unitUnderTest.createBewilligung(dto))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessageContaining("Für diesen Antrag existiert bereits eine Bewilligung.");

            verify(bewilligungMapper, never()).toEntity(dto);
            verify(bewilligungRepository, never()).insert(any(), Mockito.anyBoolean());
        }

        @Test
        void givenNewBewilligung_thenInsertAndReturnResponse() {
            final BewilligungCreateDTO dto = createDTO();
            final Bewilligung bewilligung = bewilligung();
            final Bewilligung saved = bewilligung();
            final BewilligungResponseDTO response = Mockito.mock(BewilligungResponseDTO.class);

            when(bewilligungRepository.existsByAntragId(ANTID)).thenReturn(false);
            when(bewilligungMapper.toEntity(dto)).thenReturn(bewilligung);
            when(bewilligungRepository.insert(bewilligung, true)).thenReturn(saved);
            when(bewilligungMapper.toDTO(saved)).thenReturn(response);

            assertThat(unitUnderTest.createBewilligung(dto)).isSameAs(response);

            verify(bewilligungMapper).toEntity(dto);
            verify(bewilligungRepository).insert(bewilligung, true);
            verify(bewilligungMapper).toDTO(saved);
        }
    }

    @Nested
    class UpdateBewilligung {

        @Test
        void givenExistingBewilligung_thenUpdateAndReturnResponse() {
            final BewilligungUpdateDTO dto = updateDTO();
            final Bewilligung found = bewilligung();
            final Bewilligung source = bewilligung();
            final BewilligungResponseDTO response = Mockito.mock(BewilligungResponseDTO.class);

            when(bewilligungRepository.findById(BEWILLIGUNG_ID))
                    .thenReturn(Optional.of(found));
            when(bewilligungMapper.toEntity(dto)).thenReturn(source);
            when(bewilligungRepository.update(found, true)).thenReturn(found);
            when(bewilligungMapper.toDTO(found)).thenReturn(response);

            assertThat(unitUnderTest.updateBewilligung(dto, BEWILLIGUNG_ID))
                    .isSameAs(response);

            verify(bewilligungMapper).update(source, found);
            verify(bewilligungRepository).update(found, true);
            verify(bewilligungMapper).toDTO(found);
        }

        @Test
        void givenMissingBewilligung_thenThrowNotFoundWithoutUpdate() {
            final BewilligungUpdateDTO dto = updateDTO();

            when(bewilligungRepository.findById(BEWILLIGUNG_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.updateBewilligung(dto, BEWILLIGUNG_ID))
                    .isInstanceOf(NotFoundException.class);

            verify(bewilligungMapper, never()).toEntity(dto);
            verify(bewilligungRepository, never()).update(any(), Mockito.anyBoolean());
        }
    }

    @Nested
    class DeleteBewilligung {

        @Test
        void givenExistingBewilligung_thenDelete() {
            final Bewilligung bewilligung = bewilligung();

            when(bewilligungRepository.findById(BEWILLIGUNG_ID))
                    .thenReturn(Optional.of(bewilligung));

            unitUnderTest.deleteBewilligung(BEWILLIGUNG_ID);

            verify(bewilligungRepository).delete(bewilligung);
        }

        @Test
        void givenMissingBewilligung_thenThrowNotFoundWithoutDelete() {
            when(bewilligungRepository.findById(BEWILLIGUNG_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.deleteBewilligung(BEWILLIGUNG_ID))
                    .isInstanceOf(NotFoundException.class);

            verify(bewilligungRepository, never()).delete(any());
        }
    }
}
