package de.muenchen.oss.foerdermittel.backend.archiv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivCreateDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivMapper;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivResponseDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArchivMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private ArchivMapper archivMapper = Mappers.getMapper(ArchivMapper.class);

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            final Foerderbereich foerderbereich = new Foerderbereich();
            foerderbereich.setFb(BigDecimal.valueOf(123));

            final Projekt projekt = new Projekt();
            projekt.setProjnr("1124101");
            projekt.setPname("Test Projekt");
            projekt.setPstrasse("Teststraße 1");
            projekt.setFobFb(foerderbereich);

            final Archiv entity = new Archiv(
                    1L,
                    projekt,
                    LocalDate.of(2024, 9, 14),
                    true,
                    true,
                    LocalDate.of(2024, 9, 16),
                    LocalDate.of(2024, 9, 18),
                    "Test");

            final ArchivResponseDTO dto = archivMapper.toDTO(entity);

            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(entity.getId().toString());
            assertThat(entity.getSpeicherDatum()).isEqualTo(LocalDate.of(2024, 9, 14));
            assertThat(entity.getSpeicherAkt()).isEqualTo(dto.speicherAkt());
            assertThat(entity.getSpeicherRechnungen()).isEqualTo(dto.speicherRechnungen());
            assertThat(entity.getMikroDatPlan()).isEqualTo(LocalDate.of(2024, 9, 16));
            assertThat(entity.getMikroDat()).isEqualTo(LocalDate.of(2024, 9, 18));
            assertThat(dto.notizen()).isEqualTo(entity.getNotizen());
            assertThat(dto.projnr()).isEqualTo(entity.getProjekt().getProjnr());
            assertThat(dto.pname()).isEqualTo(entity.getProjekt().getPname());
            assertThat(dto.pstrasse()).isEqualTo(entity.getProjekt().getPstrasse());
            assertThat(dto.fob_fb()).isEqualTo(entity.getProjekt().getFobFb().getFb());
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            final ArchivCreateDTO dto = new ArchivCreateDTO(
                    LocalDate.of(2024, 9, 14),
                    true,
                    true,
                    LocalDate.of(2024, 9, 16),
                    LocalDate.of(2024, 9, 18),
                    "Test 1",
                    "1124101");
            final Projekt projekt = new Projekt();
            projekt.setProjnr(dto.projnr());
            when(referenceMapper.resolve(dto.projnr(), Projekt.class)).thenReturn(projekt);

            final Archiv entity = archivMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getSpeicherDatum()).isEqualTo(LocalDate.of(2024, 9, 14));
            assertThat(entity.getSpeicherAkt()).isEqualTo(dto.speicherAkt());
            assertThat(entity.getSpeicherRechnungen()).isEqualTo(dto.speicherRechnungen());
            assertThat(entity.getMikroDatPlan()).isEqualTo(LocalDate.of(2024, 9, 16));
            assertThat(entity.getMikroDat()).isEqualTo(LocalDate.of(2024, 9, 18));
            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());
            assertThat(entity.getProjekt()).isSameAs(projekt);
            verify(referenceMapper).resolve(dto.projnr(), Projekt.class);
        }

        @Test
        void givenUnknownProjekt_thenThrowNotFoundException() {
            final ArchivCreateDTO dto = new ArchivCreateDTO(null, true, false, null, null, "Test", "1124101");
            when(referenceMapper.resolve(dto.projnr(), Projekt.class)).thenThrow(new NotFoundException(Projekt.class, dto.projnr()));

            assertThatThrownBy(() -> archivMapper.toEntity(dto)).isInstanceOf(NotFoundException.class);
        }

        @Test
        void givenUpdateDTO_thenReturnsCorrectEntity() {
            final ArchivUpdateDTO dto = new ArchivUpdateDTO(
                    LocalDate.of(2024, 9, 14),
                    true,
                    true,
                    LocalDate.of(2024, 9, 16),
                    LocalDate.of(2024, 9, 18),
                    "Test 2");

            final Archiv entity = archivMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getProjekt()).isNull();
            assertThat(entity.getSpeicherDatum()).isEqualTo(LocalDate.of(2024, 9, 14));
            assertThat(entity.getSpeicherAkt()).isEqualTo(dto.speicherAkt());
            assertThat(entity.getSpeicherRechnungen()).isEqualTo(dto.speicherRechnungen());
            assertThat(entity.getMikroDatPlan()).isEqualTo(LocalDate.of(2024, 9, 16));
            assertThat(entity.getMikroDat()).isEqualTo(LocalDate.of(2024, 9, 18));
            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());
        }
    }

    @Test
    void givenUpdateSource_thenPreservesIdAndProjekt() {
        final Projekt projekt = new Projekt();
        projekt.setProjnr("1124101");
        final Archiv target = new Archiv(1L, projekt, null, false, false, null, null, "Original");
        final Archiv source = new Archiv(2L, new Projekt(), LocalDate.of(2024, 9, 14), true, true,
                LocalDate.of(2024, 9, 16), LocalDate.of(2024, 9, 18), "Updated");

        archivMapper.update(source, target);

        assertThat(target.getId()).isEqualTo(1L);
        assertThat(target.getProjekt()).isSameAs(projekt);
        assertThat(target.getSpeicherDatum()).isEqualTo(source.getSpeicherDatum());
        assertThat(target.getSpeicherAkt()).isEqualTo(source.getSpeicherAkt());
        assertThat(target.getSpeicherRechnungen()).isEqualTo(source.getSpeicherRechnungen());
        assertThat(target.getMikroDatPlan()).isEqualTo(source.getMikroDatPlan());
        assertThat(target.getMikroDat()).isEqualTo(source.getMikroDat());
        assertThat(target.getNotizen()).isEqualTo(source.getNotizen());
    }
}
