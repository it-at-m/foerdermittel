package de.muenchen.oss.foerdermittel.backend.antrag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragCreateDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragMapper;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragResponseDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AntragMapperTest {

    private static final String PROJNR = "3325101";
    private static final LocalDate DATE = LocalDate.of(2026, 1, 2);

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private AntragMapper mapper = Mappers.getMapper(AntragMapper.class);

    private static AntragCreateDTO createDTO() {
        return new AntragCreateDTO(PROJNR, Antragstyp.E, DATE, BigDecimal.valueOf(1), BigDecimal.valueOf(2), true,
                DATE.plusDays(1), DATE.plusDays(2), DATE.plusDays(3), DATE.plusDays(4), BigDecimal.valueOf(3),
                BigDecimal.valueOf(4), BigDecimal.valueOf(5), BigDecimal.valueOf(6), BigDecimal.valueOf(7), BigDecimal.valueOf(8), "notiz");
    }

    private static AntragUpdateDTO updateDTO() {
        return new AntragUpdateDTO(Antragstyp.E, DATE, BigDecimal.valueOf(1), BigDecimal.valueOf(2), true,
                DATE.plusDays(1), DATE.plusDays(2), DATE.plusDays(3), DATE.plusDays(4), BigDecimal.valueOf(3),
                BigDecimal.valueOf(4), BigDecimal.valueOf(5), BigDecimal.valueOf(6), BigDecimal.valueOf(7), BigDecimal.valueOf(8), "notiz");
    }

    private static void assertMappedFields(final Antrag entity) {
        assertThat(entity.getAntragstyp()).isEqualTo(Antragstyp.E);
        assertThat(entity.getAntragsdatum()).isEqualTo(DATE);
        assertThat(entity.getGeskosten()).isEqualTo(BigDecimal.valueOf(1));
        assertThat(entity.getZwfkosten()).isEqualTo(BigDecimal.valueOf(2));
        assertThat(entity.getVorzbeg()).isTrue();
        assertThat(entity.getVbdatum()).isEqualTo(DATE.plusDays(1));
        assertThat(entity.getUnbeddat()).isEqualTo(DATE.plusDays(2));
        assertThat(entity.getUnbedja()).isEqualTo(DATE.plusDays(3));
        assertThat(entity.getUnbedbis()).isEqualTo(DATE.plusDays(4));
        assertThat(entity.getAsuZ()).isEqualTo(BigDecimal.valueOf(3));
        assertThat(entity.getAsuD()).isEqualTo(BigDecimal.valueOf(4));
        assertThat(entity.getAsuK()).isEqualTo(BigDecimal.valueOf(5));
        assertThat(entity.getBvorSuZ()).isEqualTo(BigDecimal.valueOf(6));
        assertThat(entity.getBvorSuD()).isEqualTo(BigDecimal.valueOf(7));
        assertThat(entity.getBvorSuK()).isEqualTo(BigDecimal.valueOf(8));
        assertThat(entity.getNotizen()).isEqualTo("notiz");
    }

    @Test
    void givenCreateDTO_thenResolveProjektAndMapFields() {
        final AntragCreateDTO dto = createDTO();
        final Projekt projekt = new Projekt();
        projekt.setProjnr(PROJNR);
        when(referenceMapper.resolve(PROJNR, Projekt.class)).thenReturn(projekt);

        final Antrag entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getProjekt()).isSameAs(projekt);
        assertMappedFields(entity);
        verify(referenceMapper).resolve(PROJNR, Projekt.class);
    }

    @Test
    void givenUnknownProjekt_thenPropagateNotFound() {
        when(referenceMapper.resolve(PROJNR, Projekt.class)).thenThrow(new NotFoundException(Projekt.class, PROJNR));

        assertThatThrownBy(() -> mapper.toEntity(createDTO())).isInstanceOf(NotFoundException.class);
    }

    @Test
    void givenUpdateDTO_thenMapFieldsWithoutIdOrProjekt() {
        final Antrag entity = mapper.toEntity(updateDTO());

        assertThat(entity.getId()).isNull();
        assertThat(entity.getProjekt()).isNull();
        assertMappedFields(entity);
    }

    @Test
    void givenUpdateSource_thenPreserveIdAndProjekt() {
        final Projekt projekt = new Projekt();
        final Antrag target = new Antrag();
        target.setId(1L);
        target.setProjekt(projekt);
        final Antrag source = mapper.toEntity(updateDTO());
        source.setId(2L);
        source.setProjekt(new Projekt());

        mapper.update(source, target);

        assertThat(target.getId()).isEqualTo(1L);
        assertThat(target.getProjekt()).isSameAs(projekt);
        assertMappedFields(target);
    }

    @Test
    void givenEntity_thenMapProjektAndFieldsToResponse() {
        final Foerderbereich foerderbereich = new Foerderbereich();
        foerderbereich.setFb(BigDecimal.valueOf(12));
        final Stadtbezirk stadtbezirk = new Stadtbezirk();
        stadtbezirk.setStadtbezirk(BigDecimal.valueOf(13));
        final Projekt projekt = new Projekt();
        projekt.setProjnr(PROJNR);
        projekt.setPname("Projekt");
        projekt.setPstrasse("Straße");
        projekt.setFobFb(foerderbereich);
        projekt.setBezStadtbezirk(stadtbezirk);
        final Antrag entity = mapper.toEntity(updateDTO());
        entity.setId(1L);
        entity.setProjekt(projekt);

        final AntragResponseDTO response = mapper.toDTO(entity);

        assertThat(response.id()).isEqualTo("1");
        assertThat(response.projnr()).isEqualTo(PROJNR);
        assertThat(response.pname()).isEqualTo("Projekt");
        assertThat(response.pstrasse()).isEqualTo("Straße");
        assertThat(response.fobFb()).isEqualTo(BigDecimal.valueOf(12));
        assertThat(response.bezStadtbezirk()).isEqualTo(BigDecimal.valueOf(13));
        assertThat(response.antragstyp()).isEqualTo(entity.getAntragstyp());
        assertThat(response.notizen()).isEqualTo(entity.getNotizen());
    }
}
