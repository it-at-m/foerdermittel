
package de.muenchen.oss.foerdermittel.backend.projekt;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektBasicDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektKrisofpDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektCreateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektKrisofpFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektResponseDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjektMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private ProjektMapper projektMapper = Mappers.getMapper(ProjektMapper.class);

    private Projekt createProjekt() {
        final Projekt projekt = new Projekt();
        projekt.setProjnr("1124101");
        projekt.setJahr("2026");
        projekt.setLfdnr1("0");
        projekt.setLfdnr2("01");
        projekt.setPname("Test Projekt");
        projekt.setPstrasse("Teststraße 1");
        projekt.setProjart("Test");
        projekt.setRefinanzierbar(true);
        projekt.setKauf(false);
        projekt.setKripplatz(BigDecimal.valueOf(10));
        projekt.setKigaplatz(BigDecimal.valueOf(20));
        projekt.setHortplatz(BigDecimal.valueOf(30));
        projekt.setNotizen("Testnotiz");

        projekt.setFobFb(new Foerderbereich(
                BigDecimal.valueOf(12), "Test", false, false, false, false));
        projekt.setBezStadtbezirk(new Stadtbezirk(BigDecimal.valueOf(13), "Test"));

        final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("HA", "Test");
        projekt.setUasUa(new Unterabschnitt("UA", "Test", hauptabschnitt));

        projekt.setKurKurzbez(new Kurzbezeichnung("KB1", "Test"));
        projekt.setSgtSiedlungsgebiet(new Siedlungsgebiet(BigDecimal.ONE, "Test"));
        projekt.setBpgBauprogramm(new Bauprogramm(BigDecimal.ONE, "Test"));

        return projekt;
    }

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            final Projekt projekt = createProjekt();

            final ProjektResponseDTO dto = projektMapper.toDTO(projekt);

            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(projekt.getProjnr());
            assertThat(dto.projnr()).isEqualTo(projekt.getProjnr());
            assertThat(dto.jahr()).isEqualTo(2026);
            assertThat(dto.lfdnr1()).isEqualTo(0);
            assertThat(dto.lfdnr2()).isEqualTo(1);
            assertThat(dto.pname()).isEqualTo(projekt.getPname());
            assertThat(dto.pstrasse()).isEqualTo(projekt.getPstrasse());
            assertThat(dto.projart()).isEqualTo(projekt.getProjart());
            assertThat(dto.refinanzierbar()).isEqualTo(projekt.getRefinanzierbar());
            assertThat(dto.kauf()).isEqualTo(projekt.getKauf());

            assertThat(dto.kripplatz()).isEqualByComparingTo(projekt.getKripplatz());
            assertThat(dto.kigaplatz()).isEqualByComparingTo(projekt.getKigaplatz());
            assertThat(dto.hortplatz()).isEqualByComparingTo(projekt.getHortplatz());

            assertThat(dto.notizen()).isEqualTo(projekt.getNotizen());
            assertThat(dto.fobFb())
                    .isEqualByComparingTo(projekt.getFobFb().getFb());
            assertThat(dto.bezStadtbezirk())
                    .isEqualByComparingTo(projekt.getBezStadtbezirk().getStadtbezirk());
            assertThat(dto.uasUa()).isEqualTo(projekt.getUasUa().getUa());
            assertThat(dto.kurKurzbez())
                    .isEqualTo(projekt.getKurKurzbez().getKurzbez());
            assertThat(dto.sgtSiedlungsgebiet())
                    .isEqualByComparingTo(projekt.getSgtSiedlungsgebiet().getSiedlungsgebiet());
            assertThat(dto.bpgBauprogramm())
                    .isEqualByComparingTo(projekt.getBpgBauprogramm().getBauprogramm());
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            final ProjektCreateDTO dto = new ProjektCreateDTO("1124101", 12, "ABC", "12", 26, 0, 1, null, null, null,
                    "Test Projekt", "Teststraße 1", "Test", true, false, "Testnotiz", null, null, null,
                    BigDecimal.valueOf(10), BigDecimal.valueOf(20), BigDecimal.valueOf(30),
                    null, null, null, null, null, null, null, null, null, null);

            final Projekt entity = projektMapper.toEntity(dto);

            assertThat(entity).isNotNull();
            assertThat(entity.getProjnr()).isEqualTo(dto.projnr());
            assertThat(entity.getJahr()).isEqualTo("26");
            assertThat(entity.getLfdnr1()).isEqualTo("0");
            assertThat(entity.getLfdnr2()).isEqualTo("1");
            assertThat(entity.getPname()).isEqualTo(dto.pname());
            assertThat(entity.getPstrasse()).isEqualTo(dto.pstrasse());
            assertThat(entity.getProjart()).isEqualTo(dto.projart());
            assertThat(entity.getRefinanzierbar()).isEqualTo(dto.refinanzierbar());
            assertThat(entity.getKauf()).isEqualTo(dto.kauf());

            assertThat(entity.getKripplatz()).isEqualByComparingTo(dto.kripplatz());
            assertThat(entity.getKigaplatz()).isEqualByComparingTo(dto.kigaplatz());
            assertThat(entity.getHortplatz()).isEqualByComparingTo(dto.hortplatz());

            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());

            assertThat(entity.getFobFb()).isNull();
            assertThat(entity.getUasUa()).isNull();
            assertThat(entity.getKurKurzbez()).isNull();
            assertThat(entity.getBezStadtbezirk()).isNull();
            assertThat(entity.getSgtSiedlungsgebiet()).isNull();
            assertThat(entity.getBpgBauprogramm()).isNull();
            assertThat(entity.getKrnKrhname()).isNull();
        }

        @Test
        void givenUpdateDTO_thenUpdatesEntityFields() {

            final ProjektUpdateDTO dto = new ProjektUpdateDTO(
                    null,
                    null,
                    null,
                    null,
                    null,
                    "Neuer Projektname",
                    "Neue Straße 1",
                    "Neu",
                    true,
                    false,
                    "Neue Notiz",
                    null,
                    null,
                    null,
                    BigDecimal.valueOf(10),
                    BigDecimal.valueOf(20),
                    BigDecimal.valueOf(30),
                    null, null, null, null, null, null, null, null, null, null);

            // When
            final Projekt entity = projektMapper.toEntity(dto);

            // Then
            assertThat(entity.getPname()).isEqualTo(dto.pname());
            assertThat(entity.getPstrasse()).isEqualTo(dto.pstrasse());
            assertThat(entity.getProjart()).isEqualTo(dto.projart());
            assertThat(entity.getRefinanzierbar()).isEqualTo(dto.refinanzierbar());
            assertThat(entity.getKauf()).isEqualTo(dto.kauf());

            assertThat(entity.getKripplatz()).isEqualByComparingTo(dto.kripplatz());
            assertThat(entity.getKigaplatz()).isEqualByComparingTo(dto.kigaplatz());
            assertThat(entity.getHortplatz()).isEqualByComparingTo(dto.hortplatz());
            assertThat(entity.getNotizen()).isEqualTo(dto.notizen());

            assertThat(entity.getProjnr()).isNull();
            assertThat(entity.getJahr()).isNull();
            assertThat(entity.getLfdnr1()).isNull();
            assertThat(entity.getLfdnr2()).isNull();
        }
    }

    @Nested
    class Update {

        @Test
        void givenSource_thenUpdatesFieldsButPreservesImmutableFields() {
            final Projekt target = createProjekt();
            final Unterabschnitt unterabschnitt = target.getUasUa();
            final List<Hhplan> hhplaene = new ArrayList<>(List.of(new Hhplan()));
            target.setHhplaene(hhplaene);

            final Projekt source = new Projekt();
            source.setProjnr("7654321");
            source.setJahr("2027");
            source.setLfdnr1("9");
            source.setLfdnr2("99");
            source.setUasUa(new Unterabschnitt());
            source.setHhplaene(new ArrayList<>());
            source.setPname("Neuer Projektname");

            projektMapper.update(source, target);

            assertThat(target.getPname()).isEqualTo("Neuer Projektname");
            assertThat(target.getProjnr()).isEqualTo("1124101");
            assertThat(target.getJahr()).isEqualTo("2026");
            assertThat(target.getLfdnr1()).isEqualTo("0");
            assertThat(target.getLfdnr2()).isEqualTo("01");
            assertThat(target.getUasUa()).isSameAs(unterabschnitt);
            assertThat(target.getHhplaene()).isSameAs(hhplaene);
        }
    }

    @Nested
    class ToFormContext {

        @Test
        void givenEntityList_thenReturnsCorrectFormContextDTOList() {
            final Projekt projekt = createProjekt();
            final ProjektFormContextDTO expected = new ProjektFormContextDTO(projekt.getProjnr(), projekt.getPname(), projekt.getPstrasse(),
                    projekt.getFobFb().getFb(), projekt.getBezStadtbezirk().getStadtbezirk());

            final List<ProjektFormContextDTO> result = projektMapper.toFormContext(List.of(projekt));

            assertThat(result).containsExactly(expected);
        }

        @Test
        void givenProjektBasicDAOList_thenReturnsProjektBasicFormContextList() {
            final ProjektBasicDAO projekt = new ProjektBasicDAO("P-123", "Projektname", "Projektstraße 1");

            final List<ProjektBasicFormContextDTO> result = projektMapper.toBasicFormContext(List.of(projekt));

            assertThat(result).containsExactly(
                    new ProjektBasicFormContextDTO(
                            "P-123", "Projektname", "Projektstraße 1"));
        }

        @Test
        void givenProjektKrisofpDAOList_thenReturnsProjektKrisofpFormContextList() {
            final ProjektKrisofpDAO projekt = new ProjektKrisofpDAO("2026", "Projektname", "Projektstraße 1", Krisofp.K);

            final List<ProjektKrisofpFormContextDTO> result = projektMapper.toKrisofpFormContext(List.of(projekt));

            assertThat(result).containsExactly(
                    new ProjektKrisofpFormContextDTO(
                            "2026", "Projektstraße 1", "Projektname", Krisofp.K));
        }

    }

}
