package de.muenchen.oss.foerdermittel.backend.istkosten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenCreateDTO;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenMapper;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenResponseDTO;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IstkostenMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private IstkostenMapper istkostenMapper = Mappers.getMapper(IstkostenMapper.class);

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

            final Istkosten entity = new Istkosten(new IstkostenPrimaryKey(projekt.getProjnr(), new BigDecimal(2026), new BigDecimal(1)), projekt,
                    new BigDecimal(5000));

            final IstkostenResponseDTO dto = istkostenMapper.toDTO(entity);

            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(entity.getId().toString());
            assertThat(entity.getId().getProjnr()).isEqualTo(dto.projnr());
            assertThat(entity.getId().getJahr()).isEqualByComparingTo(dto.jahr());
            assertThat(entity.getId().getMonat()).isEqualByComparingTo(dto.monat());
            assertThat(entity.getIstkosten()).isEqualByComparingTo(dto.istkosten());
            assertThat(dto.pname()).isEqualTo(entity.getProjekt().getPname());
            assertThat(dto.pstrasse()).isEqualTo(entity.getProjekt().getPstrasse());
            assertThat(dto.fob_fb()).isEqualTo(entity.getProjekt().getFobFb().getFb());
        }

    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            final IstkostenCreateDTO dto = new IstkostenCreateDTO("1124101", new BigDecimal(2026), new BigDecimal(1), new BigDecimal(5000));
            final Projekt projekt = new Projekt();
            projekt.setProjnr(dto.projnr());
            when(referenceMapper.resolve(dto.projnr(), Projekt.class)).thenReturn(projekt);

            final Istkosten entity = istkostenMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId().getProjnr()).isEqualTo(dto.projnr());
            assertThat(entity.getId().getJahr()).isEqualByComparingTo(dto.jahr());
            assertThat(entity.getId().getMonat()).isEqualByComparingTo(dto.monat());
            assertThat(entity.getIstkosten()).isEqualByComparingTo(dto.istkosten());
            assertThat(entity.getProjekt()).isSameAs(projekt);
            verify(referenceMapper).resolve(dto.projnr(), Projekt.class);
        }

        @Test
        void givenUnknownProjekt_thenThrowNotFoundException() {
            final IstkostenCreateDTO dto = new IstkostenCreateDTO("1124101", new BigDecimal(2026), new BigDecimal(1), new BigDecimal(5000));
            when(referenceMapper.resolve(dto.projnr(), Projekt.class)).thenThrow(new NotFoundException(Projekt.class, dto.projnr()));

            assertThatThrownBy(() -> istkostenMapper.toEntity(dto)).isInstanceOf(NotFoundException.class);
        }

        @Test
        void givenUpdateDTO_thenReturnsCorrectEntity() {
            final IstkostenUpdateDTO dto = new IstkostenUpdateDTO(new BigDecimal(11000));

            final Istkosten entity = istkostenMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getProjekt()).isNull();
            assertThat(entity.getIstkosten()).isEqualByComparingTo(dto.istkosten());
        }

    }

    @Test
    void givenUpdateSource_thenPreservesCompositeIdAndProjekt() {
        final IstkostenPrimaryKey id = new IstkostenPrimaryKey("1124101", new BigDecimal(2026), new BigDecimal(1));
        final Projekt projekt = new Projekt();
        projekt.setProjnr(id.getProjnr());
        final Istkosten target = new Istkosten(id, projekt, new BigDecimal(5000));
        final Istkosten source = new Istkosten(new IstkostenPrimaryKey("3325101", new BigDecimal(2025), new BigDecimal(2)),
                new Projekt(), new BigDecimal(11000));

        istkostenMapper.update(source, target);

        assertThat(target.getId()).isSameAs(id);
        assertThat(target.getProjekt()).isSameAs(projekt);
        assertThat(target.getIstkosten()).isEqualByComparingTo(source.getIstkosten());
    }
}
