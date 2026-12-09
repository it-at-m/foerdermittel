package de.muenchen.oss.foerdermittel.backend.antrag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragCreateDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragMapper;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragResponseDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.BewilligungRepository;
import de.muenchen.oss.foerdermittel.backend.common.ConflictException;
import de.muenchen.oss.foerdermittel.backend.common.DeleteNotAllowedException;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AntragServiceTest {

    private static final Long ANTRAG_ID = 1L;
    private static final String PROJNR = "3325101";

    @Mock
    private AntragRepository antragRepository;

    @Mock
    private AntragMapper antragMapper;

    @Mock
    private ProjektService projektService;

    @Mock
    private BewilligungRepository bewilligungRepository;

    @InjectMocks
    private AntragService unitUnderTest;

    private static Projekt projekt() {
        final Projekt projekt = new Projekt();
        projekt.setProjnr(PROJNR);
        return projekt;
    }

    private static Antrag antrag(final Antragstyp antragstyp) {
        final Antrag antrag = new Antrag();
        antrag.setAntragstyp(antragstyp);
        antrag.setProjekt(projekt());
        return antrag;
    }

    private static AntragCreateDTO createDTO(final Antragstyp typ) {
        return new AntragCreateDTO(PROJNR, typ, null, BigDecimal.ONE, BigDecimal.ONE, false, null, null, null, null,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, "notiz");
    }

    private static AntragUpdateDTO updateDTO(final Antragstyp typ) {
        return new AntragUpdateDTO(typ, null, BigDecimal.ONE, BigDecimal.ONE, false, null, null, null, null,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, "notiz");
    }

    @Nested
    class GetAntragFormContext {

        private static UniqueAntrag uniqueAntrag(final String projnr, final Antragstyp antragstyp, final Long id) {
            return new UniqueAntrag() {
                @Override
                public String getProjnr() {
                    return projnr;
                }

                @Override
                public Antragstyp getAntragstyp() {
                    return antragstyp;
                }

                @Override
                public Long getId() {
                    return id;
                }
            };
        }

        @Test
        void givenUniqueAntraege_thenReturnTheirIdsPerProjekt() {
            final String otherProjnr = "1124101";
            when(projektService.getProjektFormContextDTOs()).thenReturn(List.of(
                    new ProjektFormContextDTO(PROJNR, "Projekt 1", "Straße 1", BigDecimal.valueOf(11), BigDecimal.ONE),
                    new ProjektFormContextDTO(otherProjnr, "Projekt 2", "Straße 2", BigDecimal.valueOf(12), BigDecimal.ONE)));
            when(antragRepository.findUniqueAntraege(Set.of(Antragstyp.E, Antragstyp.U))).thenReturn(List.of(
                    uniqueAntrag(PROJNR, Antragstyp.E, 1L),
                    uniqueAntrag(PROJNR, Antragstyp.U, 2L)));

            final AntragFormContext result = unitUnderTest.getAntragFormContext();

            assertThat(result.projekte()).containsExactly(
                    new AntragProjektFormContextDTO(PROJNR, "Projekt 1", "Straße 1", BigDecimal.valueOf(11), 1L, 2L),
                    new AntragProjektFormContextDTO(otherProjnr, "Projekt 2", "Straße 2", BigDecimal.valueOf(12), null, null));
        }
    }

    @Nested
    class CreateAntrag {

        @Test
        void givenDuplicateUniqueTyp_thenThrowConflict() {
            final AntragCreateDTO dto = createDTO(Antragstyp.U);
            when(antragMapper.toEntity(dto)).thenReturn(antrag(Antragstyp.U));
            when(antragRepository.existsOtherAntrag(PROJNR, Antragstyp.U, null)).thenReturn(true);

            assertThatThrownBy(() -> unitUnderTest.createAntrag(dto))
                    .isInstanceOf(ConflictException.class);
            verify(antragRepository, never()).insert(any(), eq(true));
        }

        @Test
        void givenNonUniqueTyp_thenSkipDuplicateCheckAndInsert() {
            final AntragCreateDTO dto = createDTO(Antragstyp.F);
            final Antrag antrag = antrag(Antragstyp.F);
            final Antrag saved = antrag(Antragstyp.F);
            saved.setId(ANTRAG_ID);
            final AntragResponseDTO response = Mockito.mock(AntragResponseDTO.class);
            when(antragMapper.toEntity(dto)).thenReturn(antrag);
            when(antragRepository.insert(antrag, true)).thenReturn(saved);
            when(antragMapper.toDTO(saved)).thenReturn(response);

            assertThat(unitUnderTest.createAntrag(dto)).isSameAs(response);
            verify(antragRepository, never()).existsOtherAntrag(any(), any(), any());
            verify(antragMapper).toEntity(dto);
            verify(antragRepository).insert(antrag, true);
            verify(antragMapper).toDTO(saved);
        }

        @Test
        void givenUniqueTypWithoutDuplicate_thenInsert() {
            final AntragCreateDTO dto = createDTO(Antragstyp.E);
            final Antrag antrag = antrag(Antragstyp.E);
            when(antragMapper.toEntity(dto)).thenReturn(antrag);
            when(antragRepository.insert(antrag, true)).thenReturn(antrag);

            unitUnderTest.createAntrag(dto);

            verify(antragRepository).existsOtherAntrag(PROJNR, Antragstyp.E, null);
            verify(antragRepository).insert(antrag, true);
        }

        @Test
        void givenUnknownProjekt_thenPropagateNotFoundWithoutInsert() {
            final AntragCreateDTO dto = createDTO(Antragstyp.F);
            when(antragMapper.toEntity(dto)).thenThrow(new NotFoundException(Projekt.class, PROJNR));

            assertThatThrownBy(() -> unitUnderTest.createAntrag(dto)).isInstanceOf(NotFoundException.class);
            verify(antragRepository, never()).insert(any(), eq(true));
        }
    }

    @Nested
    class UpdateAntrag {

        @Test
        void givenDuplicateUniqueTyp_thenExcludeOwnIdAndThrowConflict() {
            final AntragUpdateDTO dto = updateDTO(Antragstyp.E);
            when(antragRepository.findById(ANTRAG_ID)).thenReturn(Optional.of(antrag(Antragstyp.F)));
            when(antragMapper.toEntity(dto)).thenReturn(antrag(Antragstyp.E));
            when(antragRepository.existsOtherAntrag(PROJNR, Antragstyp.E, ANTRAG_ID)).thenReturn(true);

            assertThatThrownBy(() -> unitUnderTest.updateAntrag(dto, ANTRAG_ID))
                    .isInstanceOf(ConflictException.class);
            verify(antragRepository, never()).update(any(), eq(true));
        }

        @Test
        void givenExistingAntrag_thenUpdateAndReturnResponse() {
            final AntragUpdateDTO dto = updateDTO(Antragstyp.E);
            final Antrag found = antrag(Antragstyp.F);
            final Antrag source = antrag(Antragstyp.E);
            final Antrag saved = antrag(Antragstyp.E);
            saved.setId(ANTRAG_ID);
            final AntragResponseDTO response = Mockito.mock(AntragResponseDTO.class);
            when(antragRepository.findById(ANTRAG_ID)).thenReturn(Optional.of(found));
            when(antragMapper.toEntity(dto)).thenReturn(source);
            when(antragRepository.update(found, true)).thenReturn(saved);
            when(antragMapper.toDTO(saved)).thenReturn(response);

            assertThat(unitUnderTest.updateAntrag(dto, ANTRAG_ID)).isSameAs(response);

            verify(antragRepository).existsOtherAntrag(PROJNR, Antragstyp.E, ANTRAG_ID);
            verify(antragMapper).update(source, found);
            verify(antragRepository).update(found, true);
            verify(antragMapper).toDTO(saved);
        }

        @Test
        void givenMissingAntrag_thenThrowNotFoundWithoutMappingOrUpdate() {
            final AntragUpdateDTO dto = updateDTO(Antragstyp.F);
            when(antragRepository.findById(ANTRAG_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.updateAntrag(dto, ANTRAG_ID)).isInstanceOf(NotFoundException.class);
            verify(antragMapper, never()).toEntity(dto);
            verify(antragRepository, never()).update(any(), eq(true));
        }
    }

    @Nested
    class DeleteAntrag {

        @Test
        void givenBewilligungExists_thenThrowDeleteNotAllowed() {
            when(antragRepository.findById(ANTRAG_ID)).thenReturn(Optional.of(antrag(Antragstyp.E)));
            when(bewilligungRepository.existsByAntragId(ANTRAG_ID)).thenReturn(true);

            assertThatThrownBy(() -> unitUnderTest.deleteAntrag(ANTRAG_ID))
                    .isInstanceOf(DeleteNotAllowedException.class);
            verify(antragRepository, never()).delete(any());
        }

        @Test
        void givenNoBewilligung_thenDelete() {
            final Antrag antrag = antrag(Antragstyp.E);
            when(antragRepository.findById(ANTRAG_ID)).thenReturn(Optional.of(antrag));

            unitUnderTest.deleteAntrag(ANTRAG_ID);

            verify(antragRepository).delete(antrag);
        }
    }
}
