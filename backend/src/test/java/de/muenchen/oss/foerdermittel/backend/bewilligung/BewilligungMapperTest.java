package de.muenchen.oss.foerdermittel.backend.bewilligung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.antrag.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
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
class BewilligungMapperTest {

    private static final String PROJNR = "3325101";
    private static final Long ANTID = 1L;

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private BewilligungMapper mapper = Mappers.getMapper(BewilligungMapper.class);

    private static BewilligungCreateDTO createDTO() {
        return new BewilligungCreateDTO(
                ANTID, PROJNR,
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(20000),
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(10000),
                "00001", "Notizen",
                LocalDate.of(2026, 12, 23),
                Bzuwart.T, Krw.H);
    }

    private static BewilligungUpdateDTO updateDTO() {
        return new BewilligungUpdateDTO(
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(20000),
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(10000),
                "00001", "Notizen",
                LocalDate.of(2026, 12, 23),
                Bzuwart.T, Krw.H);
    }

    private static void assertMappedFields(final Bewilligung entity) {
        assertThat(entity.getAfsatz()).isEqualTo(BigDecimal.valueOf(1));
        assertThat(entity.getBfsatz()).isEqualTo(BigDecimal.valueOf(2));
        assertThat(entity.getBzwfkosten()).isEqualTo(BigDecimal.valueOf(10000));
        assertThat(entity.getBzuwendungZ()).isEqualTo(BigDecimal.valueOf(10000));
        assertThat(entity.getBzuwendungD()).isEqualTo(BigDecimal.valueOf(10000));
        assertThat(entity.getBzuwendungK()).isEqualTo(BigDecimal.valueOf(20000));
        assertThat(entity.getGeszuwendungen()).isEqualTo(BigDecimal.valueOf(100000));
        assertThat(entity.getGeskonnex()).isEqualTo(BigDecimal.valueOf(10000));
        assertThat(entity.getBaktenzeichen()).isEqualTo("00001");
        assertThat(entity.getNotizen()).isEqualTo("Notizen");
        assertThat(entity.getBdatum()).isEqualTo(LocalDate.of(2026, 12, 23));
        assertThat(entity.getBzuwart()).isEqualTo(Bzuwart.T);
        assertThat(entity.getKrw()).isEqualTo(Krw.H);
    }

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenMapProjektAndAntragAndFieldsToResponse() {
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

            final Antrag antrag = new Antrag();
            antrag.setId(ANTID);
            antrag.setAntragsdatum(LocalDate.of(2026, 1, 2));
            antrag.setAntragstyp(Antragstyp.A);
            antrag.setZwfkosten(BigDecimal.valueOf(8000));
            antrag.setAsuZ(BigDecimal.valueOf(1000));
            antrag.setAsuD(BigDecimal.valueOf(2000));
            antrag.setAsuK(BigDecimal.valueOf(3000));
            antrag.setGeskosten(BigDecimal.valueOf(10000));
            antrag.setUnbeddat(LocalDate.of(2026, 2, 1));

            final Bewilligung entity = mapper.toEntity(updateDTO());
            entity.setId(1L);
            entity.setProjekt(projekt);
            entity.setAntrag(antrag);

            final BewilligungResponseDTO response = mapper.toDTO(entity);

            assertThat(response.id()).isEqualTo("1");
            assertThat(response.antId()).isEqualTo(BigDecimal.valueOf(ANTID));
            assertThat(response.antragsdatum()).isEqualTo(LocalDate.of(2026, 1, 2));
            assertThat(response.antragstyp()).isEqualTo(Antragstyp.A);
            assertThat(response.zwfkosten()).isEqualTo(BigDecimal.valueOf(8000));
            assertThat(response.asuZ()).isEqualTo(BigDecimal.valueOf(1000));
            assertThat(response.asuD()).isEqualTo(BigDecimal.valueOf(2000));
            assertThat(response.asuK()).isEqualTo(BigDecimal.valueOf(3000));
            assertThat(response.geskosten()).isEqualTo(BigDecimal.valueOf(10000));
            assertThat(response.unbeddat()).isEqualTo(LocalDate.of(2026, 2, 1));

            assertThat(response.projnr()).isEqualTo(PROJNR);
            assertThat(response.pname()).isEqualTo("Projekt");
            assertThat(response.pstrasse()).isEqualTo("Straße");
            assertThat(response.fobFb()).isEqualTo(BigDecimal.valueOf(12));
            assertThat(response.notizen()).isEqualTo(entity.getNotizen());
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenResolveProjektAndAntragAndMapFields() {
            final BewilligungCreateDTO dto = createDTO();

            final Projekt projekt = new Projekt();
            projekt.setProjnr(PROJNR);

            final Antrag antrag = new Antrag();
            antrag.setId(ANTID);

            when(referenceMapper.resolve(PROJNR, Projekt.class)).thenReturn(projekt);
            when(referenceMapper.resolve(ANTID, Antrag.class)).thenReturn(antrag);

            final Bewilligung entity = mapper.toEntity(dto);

            assertThat(entity.getId()).isNull();
            assertThat(entity.getProjekt()).isSameAs(projekt);
            assertThat(entity.getAntrag()).isSameAs(antrag);
            assertMappedFields(entity);

            verify(referenceMapper).resolve(PROJNR, Projekt.class);
            verify(referenceMapper).resolve(ANTID, Antrag.class);
        }

        @Test
        void givenUnknownProjekt_thenPropagateNotFound() {
            when(referenceMapper.resolve(PROJNR, Projekt.class))
                    .thenThrow(new NotFoundException(Projekt.class, PROJNR));

            assertThatThrownBy(() -> mapper.toEntity(createDTO()))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void givenUnknownAntrag_thenPropagateNotFound() {
            when(referenceMapper.resolve(PROJNR, Projekt.class)).thenReturn(new Projekt());
            when(referenceMapper.resolve(ANTID, Antrag.class))
                    .thenThrow(new NotFoundException(Antrag.class, ANTID));

            assertThatThrownBy(() -> mapper.toEntity(createDTO()))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void givenUpdateDTO_thenMapFieldsWithoutIdOrProjektOrAntrag() {
            final Bewilligung entity = mapper.toEntity(updateDTO());

            assertThat(entity.getId()).isNull();
            assertThat(entity.getProjekt()).isNull();
            assertThat(entity.getAntrag()).isNull();
            assertMappedFields(entity);
        }
    }

    @Nested
    class Update {

        @Test
        void givenUpdateSource_thenPreserveIdAndProjektAndAntrag() {
            final Projekt projekt = new Projekt();
            final Antrag antrag = new Antrag();

            final Bewilligung target = new Bewilligung();
            target.setId(1L);
            target.setProjekt(projekt);
            target.setAntrag(antrag);

            final Bewilligung source = mapper.toEntity(updateDTO());
            source.setId(2L);
            source.setAntrag(new Antrag());
            source.setProjekt(new Projekt());

            mapper.update(source, target);

            assertThat(target.getId()).isEqualTo(1L);
            assertThat(target.getProjekt()).isSameAs(projekt);
            assertThat(target.getAntrag()).isSameAs(antrag);
            assertMappedFields(target);
        }
    }

    @Nested
    class CopyValues {

        @Test
        void givenSource_thenCopySpecifiedFields() {
            final Bewilligung source = new Bewilligung();
            source.setAfsatz(BigDecimal.valueOf(3));
            source.setBfsatz(BigDecimal.valueOf(4));
            source.setBzwfkosten(BigDecimal.valueOf(30000));
            source.setBzuwendungZ(BigDecimal.valueOf(30000));
            source.setBzuwendungD(BigDecimal.valueOf(40000));
            source.setBzuwendungK(BigDecimal.valueOf(50000));
            source.setGeszuwendungen(BigDecimal.valueOf(200000));
            source.setGeskonnex(BigDecimal.valueOf(30000));
            source.setBzuwart(Bzuwart.T);
            source.setKrw(Krw.H);

            final Bewilligung target = new Bewilligung();
            target.setId(1L);

            mapper.copyValues(source, target);

            assertThat(target.getId()).isEqualTo(1L);
            assertThat(target.getAfsatz()).isEqualTo(BigDecimal.valueOf(3));
            assertThat(target.getBfsatz()).isEqualTo(BigDecimal.valueOf(4));
            assertThat(target.getBzwfkosten()).isEqualTo(BigDecimal.valueOf(30000));
            assertThat(target.getBzuwendungZ()).isEqualTo(BigDecimal.valueOf(30000));
            assertThat(target.getBzuwendungD()).isEqualTo(BigDecimal.valueOf(40000));
            assertThat(target.getBzuwendungK()).isEqualTo(BigDecimal.valueOf(50000));
            assertThat(target.getGeszuwendungen()).isEqualTo(BigDecimal.valueOf(200000));
            assertThat(target.getGeskonnex()).isEqualTo(BigDecimal.valueOf(30000));
            assertThat(target.getBzuwart()).isEqualTo(Bzuwart.T);
            assertThat(target.getKrw()).isEqualTo(Krw.H);
        }

        @Test
        void givenNullSourceValues_thenKeepTargetValues() {
            final Bewilligung source = new Bewilligung();

            final Bewilligung target = new Bewilligung();
            target.setAfsatz(BigDecimal.valueOf(1));
            target.setBfsatz(BigDecimal.valueOf(2));
            target.setBzwfkosten(BigDecimal.valueOf(10000));
            target.setBzuwendungZ(BigDecimal.valueOf(10000));
            target.setBzuwendungD(BigDecimal.valueOf(20000));
            target.setBzuwendungK(BigDecimal.valueOf(30000));
            target.setGeszuwendungen(BigDecimal.valueOf(100000));
            target.setGeskonnex(BigDecimal.valueOf(10000));
            target.setBzuwart(Bzuwart.T);
            target.setKrw(Krw.H);

            mapper.copyValues(source, target);

            assertThat(target.getAfsatz()).isEqualByComparingTo("1");
            assertThat(target.getBfsatz()).isEqualByComparingTo("2");
            assertThat(target.getBzwfkosten()).isEqualByComparingTo("10000");
            assertThat(target.getBzuwendungZ()).isEqualByComparingTo("10000");
            assertThat(target.getBzuwendungD()).isEqualByComparingTo("20000");
            assertThat(target.getBzuwendungK()).isEqualByComparingTo("30000");
            assertThat(target.getGeszuwendungen()).isEqualByComparingTo("100000");
            assertThat(target.getGeskonnex()).isEqualByComparingTo("10000");
            assertThat(target.getBzuwart()).isEqualTo(Bzuwart.T);
            assertThat(target.getKrw()).isEqualTo(Krw.H);
        }
    }

}
