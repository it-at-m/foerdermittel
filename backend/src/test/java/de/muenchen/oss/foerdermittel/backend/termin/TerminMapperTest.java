package de.muenchen.oss.foerdermittel.backend.termin;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminCreateDTO;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminMapper;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminResponseDTO;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminUpdateDTO;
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
public class TerminMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private final TerminMapper terminMapper = Mappers.getMapper(TerminMapper.class);

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            final Foerderbereich foerderbereich = new Foerderbereich();
            foerderbereich.setFb(BigDecimal.valueOf(123));

            final Stadtbezirk stadtbezirk = new Stadtbezirk();
            stadtbezirk.setStadtbezirk(BigDecimal.valueOf(11));

            final Projekt projekt = new Projekt();
            projekt.setProjnr("1124101");
            projekt.setPname("Test Projekt");
            projekt.setPstrasse("Teststraße 1");
            projekt.setFobFb(foerderbereich);
            projekt.setBezStadtbezirk(stadtbezirk);

            final Termin entity = new Termin(
                    1L,
                    projekt,
                    LocalDate.of(2024, 9, 14),
                    "Max Mustermann",
                    true,
                    "12345678",
                    "Test");

            final TerminResponseDTO dto = terminMapper.toDTO(entity);

            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(entity.getId().toString());
            assertThat(dto.termin()).isEqualTo(entity.getTermin());
            assertThat(dto.zustaendig()).isEqualTo(entity.getZustaendig());
            assertThat(dto.telefon()).isEqualTo(entity.getTelefon());
            assertThat(dto.notizen()).isEqualTo(entity.getNotizen());
            assertThat(dto.projnr()).isEqualTo(entity.getProjekt().getProjnr());
            assertThat(dto.pname()).isEqualTo(entity.getProjekt().getPname());
            assertThat(dto.pstrasse()).isEqualTo(entity.getProjekt().getPstrasse());
            assertThat(dto.fob_fb()).isEqualTo(entity.getProjekt().getFobFb().getFb());
            assertThat(dto.bez_stadtbezirk()).isEqualTo(entity.getProjekt().getBezStadtbezirk().getStadtbezirk());
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            final TerminCreateDTO dto = new TerminCreateDTO(
                    LocalDate.of(2024, 9, 15),
                    true,
                    "Max Mustermann",
                    "12345678",
                    "Test 1",
                    "1124101");

            final Projekt projekt = new Projekt();
            projekt.setProjnr(dto.projnr());
            when(referenceMapper.resolve(dto.projnr(), Projekt.class)).thenReturn(projekt);

            final Termin entity = terminMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getTermin()).isEqualTo(dto.termin());
            assertThat(entity.getZustaendig()).isEqualTo(dto.zustaendig());
            assertThat(entity.getTelefon()).isEqualTo(dto.telefon());
            assertThat(entity.getUeberwachung()).isEqualTo(dto.ueberwachung());
            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());
            assertThat(entity.getProjekt()).isSameAs(projekt);
            verify(referenceMapper).resolve(dto.projnr(), Projekt.class);
        }

        @Test
        void givenUpdateDTO_thenReturnsCorrectEntity() {
            final TerminUpdateDTO dto = new TerminUpdateDTO(
                    LocalDate.of(2024, 9, 16),
                    true,
                    "Max Mustermann",
                    "12345678",
                    "Test 2");

            final Termin entity = terminMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getProjekt()).isNull();
            assertThat(entity.getTermin()).isEqualTo(dto.termin());
            assertThat(entity.getZustaendig()).isEqualTo(dto.zustaendig());
            assertThat(entity.getTelefon()).isEqualTo(dto.telefon());
            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());
        }
    }

    @Test
    void givenUpdateSource_thenPreservesIdAndProjekt() {
        final Projekt existingProjekt = new Projekt();
        existingProjekt.setProjnr("1124101");
        final Termin target = new Termin();
        target.setId(1L);
        target.setProjekt(existingProjekt);

        final Termin source = new Termin();
        source.setId(2L);
        source.setProjekt(new Projekt());
        source.setTermin(LocalDate.of(2024, 9, 16));
        source.setUeberwachung(true);
        source.setZustaendig("Max Mustermann");
        source.setTelefon("12345678");
        source.setNotizen("Updated");

        terminMapper.update(source, target);

        assertThat(target.getId()).isEqualTo(1L);
        assertThat(target.getProjekt()).isSameAs(existingProjekt);
        assertThat(target.getTermin()).isEqualTo(source.getTermin());
        assertThat(target.getUeberwachung()).isEqualTo(source.getUeberwachung());
        assertThat(target.getZustaendig()).isEqualTo(source.getZustaendig());
        assertThat(target.getTelefon()).isEqualTo(source.getTelefon());
        assertThat(target.getNotizen()).isEqualTo(source.getNotizen());
    }
}
