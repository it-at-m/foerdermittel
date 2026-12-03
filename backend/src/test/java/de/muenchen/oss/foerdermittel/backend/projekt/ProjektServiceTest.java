package de.muenchen.oss.foerdermittel.backend.projekt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammService;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.KrankenhausService;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektCreateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektKrisofpFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.SiedlungsgebietService;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittService;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittFormContextDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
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
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ProjektServiceTest {

    @Mock
    private ProjektRepository projektRepository;

    @Mock
    private ProjektMapper projektMapper;

    @Mock
    private FoerderbereichService foerderbereichService;

    @Mock
    private StadtbezirkService stadtbezirkService;

    @Mock
    private UnterabschnittService unterabschnittService;

    @Mock
    private KurzbezeichnungService kurzbezeichnungService;

    @Mock
    private BauprogrammService bauprogrammService;

    @Mock
    private SiedlungsgebietService siedlungsgebietService;

    @Mock
    private KrankenhausService krankenhausService;

    @InjectMocks
    private ProjektService unitUnderTest;

    @Nested
    class GetProjekt {

        @Test
        void givenIdExists_thenReturnEntity() {
            final String id = "1234567";
            final Projekt expectedEntity = mock(Projekt.class);

            when(projektRepository.findById(id)).thenReturn(Optional.of(expectedEntity));

            final Projekt result = unitUnderTest.getProjekt(id);

            verify(projektRepository, times(1)).findById(id);
            assertThat(result).isSameAs(expectedEntity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            final String id = "MISSING";

            when(projektRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.getProjekt(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("The Projekt with ID MISSING was not found.");

            verify(projektRepository, times(1)).findById(id);
        }
    }

    @Nested
    class GetProjekte {

        @Test
        void givenFilterAndPageable_thenReturnPageOfEntities() {
            final ProjektFilter filter = mock(ProjektFilter.class);
            final Pageable pageable = PageRequest.of(0, 10);
            final List<Projekt> entities = List.of(mock(Projekt.class));
            final Page<Projekt> expectedPage = new PageImpl<>(entities, pageable, entities.size());

            when(projektRepository.findAll(
                    Mockito.<Specification<Projekt>>any(), Mockito.eq(pageable)))
                    .thenReturn(expectedPage);

            final Page<Projekt> result = unitUnderTest.getProjekte(filter, pageable);

            verify(projektRepository, times(1)).findAll(
                    Mockito.<Specification<Projekt>>any(), Mockito.eq(pageable));
            assertThat(result).isEqualTo(expectedPage);
        }
    }

    @Nested
    class GetProjektFormContextDTOs {

        @Test
        void givenProjects_thenReturnFormContextDTOs() {
            final List<Projekt> projekte = List.of(mock(Projekt.class));
            final List<ProjektFormContextDTO> expected = List.of(mock(ProjektFormContextDTO.class));

            when(projektRepository.findAll()).thenReturn(projekte);
            when(projektMapper.toFormContext(projekte)).thenReturn(expected);

            final List<ProjektFormContextDTO> result = unitUnderTest.getProjektFormContextDTOs();

            verify(projektRepository).findAll();
            verify(projektMapper).toFormContext(projekte);
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    class GetProjektFormContext {

        @Test
        void givenFormContext_thenReturnCorrectFormContext() {
            final List<Projekt> projekte = List.of(mock(Projekt.class));
            final List<ProjektFormContextDTO> projektDTOs = List.of(mock(ProjektFormContextDTO.class));
            final List<FoerderbereichFormContextDTO> fbs = List.of(mock(FoerderbereichFormContextDTO.class));
            final List<StadtbezirkFormContextDTO> bezs = List.of(mock(StadtbezirkFormContextDTO.class));
            final List<UnterabschnittFormContextDTO> uas = List.of(mock(UnterabschnittFormContextDTO.class));
            final List<KurzbezeichnungFormContextDTO> kurzs = List.of(mock(KurzbezeichnungFormContextDTO.class));
            final List<BauprogrammFormContextDTO> bpgs = List.of(mock(BauprogrammFormContextDTO.class));
            final List<SiedlungsgebietFormContextDTO> sgts = List.of(mock(SiedlungsgebietFormContextDTO.class));
            final List<KrankenhausFormContextDTO> krhs = List.of(mock(KrankenhausFormContextDTO.class));

            when(projektRepository.findAll()).thenReturn(projekte);
            when(projektMapper.toFormContext(projekte)).thenReturn(projektDTOs);
            when(foerderbereichService.getFoerderbereichFormContextDTOs()).thenReturn(fbs);
            when(stadtbezirkService.getStadtbezirkFormContextDTOs()).thenReturn(bezs);
            when(unterabschnittService.getUnterabschnittFormContextDTOs()).thenReturn(uas);
            when(kurzbezeichnungService.getKurzbezeichnungFormContextDTOs()).thenReturn(kurzs);
            when(bauprogrammService.getBauprogrammFormContextDTOs()).thenReturn(bpgs);
            when(siedlungsgebietService.getSiedlungsgebietFormContextDTOs()).thenReturn(sgts);
            when(krankenhausService.getKrankenhausFormContextDTOs()).thenReturn(krhs);

            final ProjektFormContext result = unitUnderTest.getProjektFormContext();

            assertThat(result.projekte()).isEqualTo(projektDTOs);
            assertThat(result.fbs()).isEqualTo(fbs);
            assertThat(result.bezs()).isEqualTo(bezs);
            assertThat(result.uas()).isEqualTo(uas);
            assertThat(result.kurzs()).isEqualTo(kurzs);
            assertThat(result.bpgs()).isEqualTo(bpgs);
            assertThat(result.sgts()).isEqualTo(sgts);
            assertThat(result.krhs()).isEqualTo(krhs);
            assertThat(result.krisofps()).containsExactly(Krisofp.values());
            assertThat(result.krhzwecks()).containsExactly(Krhzweck.values());

            verify(projektRepository).findAll();
            verify(projektMapper).toFormContext(projekte);
            verify(foerderbereichService).getFoerderbereichFormContextDTOs();
            verify(stadtbezirkService).getStadtbezirkFormContextDTOs();
            verify(unterabschnittService).getUnterabschnittFormContextDTOs();
            verify(kurzbezeichnungService).getKurzbezeichnungFormContextDTOs();
            verify(bauprogrammService).getBauprogrammFormContextDTOs();
            verify(siedlungsgebietService).getSiedlungsgebietFormContextDTOs();
            verify(krankenhausService).getKrankenhausFormContextDTOs();
        }
    }

    @Nested
    class GetReportProjektuebersichtFormContextDTOs {

        @Test
        void givenProjects_thenReturnReportFormContextDTOs() {
            final List<ProjektBasicFormContextDTO> expected = List.of(mock(ProjektBasicFormContextDTO.class));

            when(projektRepository.findAllBasic()).thenReturn(List.of());
            when(projektMapper.toBasicFormContext(List.of()))
                    .thenReturn(expected);

            final List<ProjektBasicFormContextDTO> result = unitUnderTest.getProjektBasicFormContextDTOs();

            verify(projektRepository, times(1)).findAllBasic();
            verify(projektMapper, times(1))
                    .toBasicFormContext(List.of());
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    class CreateProjekt {

        @Test
        void givenValidCreateDTO_thenCreatesProjekt() {
            final ProjektCreateDTO dto = new ProjektCreateDTO("1234567", 1, "ABC", "UA", 26, 0, 1, null, null, null,
                    "Projektname", "Musterstraße 1", "Neubau", null, null, null, null, null, null, null, null, null);
            final Projekt projekt = new Projekt();
            final Foerderbereich foerderbereich = mock(Foerderbereich.class);
            final Kurzbezeichnung kurzbezeichnung = mock(Kurzbezeichnung.class);
            final Unterabschnitt unterabschnitt = mock(Unterabschnitt.class);

            when(projektMapper.toEntity(dto)).thenReturn(projekt);
            when(foerderbereichService.getFoerderbereich(BigDecimal.ONE)).thenReturn(foerderbereich);
            when(kurzbezeichnungService.getKurzbezeichnung("ABC")).thenReturn(kurzbezeichnung);
            when(unterabschnittService.getUnterabschnitt("UA")).thenReturn(unterabschnitt);

            final Projekt result = unitUnderTest.createProjekt(dto);

            verify(projektMapper).toEntity(dto);
            verify(foerderbereichService).getFoerderbereich(BigDecimal.ONE);
            verify(kurzbezeichnungService).getKurzbezeichnung("ABC");
            verify(unterabschnittService).getUnterabschnitt("UA");
            verify(stadtbezirkService, never()).getStadtbezirk(Mockito.any());
            verify(krankenhausService, never()).getKrankenhaus(Mockito.any());
            verify(siedlungsgebietService, never()).getSiedlungsgebiet(Mockito.any());
            verify(bauprogrammService, never()).getBauprogramm(Mockito.any());
            assertThat(result).isSameAs(projekt);
            assertThat(projekt.getFobFb()).isSameAs(foerderbereich);
            assertThat(projekt.getKurKurzbez()).isSameAs(kurzbezeichnung);
            assertThat(projekt.getUasUa()).isSameAs(unterabschnitt);
            assertThat(projekt.getKauf()).isFalse();
            assertThat(projekt.getRefinanzierbar()).isTrue();
        }
    }

    @Nested
    class UpdateProjekt {

        @Test
        void givenUpdateDTO_thenUpdatesProjekt() {
            final ProjektUpdateDTO dto = new ProjektUpdateDTO(
                    "Neuer Projektname", null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null);
            final Projekt projekt = new Projekt();
            projekt.setProjnr("1234567");
            projekt.setJahr("26");
            projekt.setLfdnr1("0");
            projekt.setLfdnr2("1");
            final Unterabschnitt unterabschnitt = mock(Unterabschnitt.class);
            final Foerderbereich foerderbereich = mock(Foerderbereich.class);
            final Kurzbezeichnung kurzbezeichnung = mock(Kurzbezeichnung.class);
            projekt.setUasUa(unterabschnitt);
            projekt.setFobFb(foerderbereich);
            projekt.setKurKurzbez(kurzbezeichnung);
            final Projekt mappedProjekt = new Projekt();
            mappedProjekt.setPname("Neuer Projektname");

            when(projektRepository.findById("1234567")).thenReturn(Optional.of(projekt));
            when(projektMapper.toEntity(dto)).thenReturn(mappedProjekt);
            doAnswer(invocation -> {
                projekt.setPname(mappedProjekt.getPname());
                return null;
            }).when(projektMapper).update(mappedProjekt, projekt);
            when(projektRepository.update(projekt)).thenReturn(projekt);

            final Projekt result = unitUnderTest.updateProjekt(dto, "1234567");

            verify(projektRepository).findById("1234567");
            verify(projektMapper).toEntity(dto);
            verify(projektMapper).update(mappedProjekt, projekt);
            verify(foerderbereichService, never()).getFoerderbereich(Mockito.any());
            verify(kurzbezeichnungService, never()).getKurzbezeichnung(Mockito.any());
            verify(stadtbezirkService, never()).getStadtbezirk(Mockito.any());
            verify(krankenhausService, never()).getKrankenhaus(Mockito.any());
            verify(siedlungsgebietService, never()).getSiedlungsgebiet(Mockito.any());
            verify(bauprogrammService, never()).getBauprogramm(Mockito.any());
            verify(projektRepository).update(projekt);
            assertThat(result).isSameAs(projekt);
            assertThat(projekt.getPname()).isEqualTo("Neuer Projektname");
            assertThat(projekt.getProjnr()).isEqualTo("1234567");
            assertThat(projekt.getJahr()).isEqualTo("26");
            assertThat(projekt.getLfdnr1()).isEqualTo("0");
            assertThat(projekt.getLfdnr2()).isEqualTo("1");
            assertThat(projekt.getUasUa()).isSameAs(unterabschnitt);
            assertThat(projekt.getFobFb()).isSameAs(foerderbereich);
            assertThat(projekt.getKurKurzbez()).isSameAs(kurzbezeichnung);
        }

        @Test
        void givenProjektNotExists_thenThrowNotFoundException() {
            final String id = "MISSING";
            final ProjektUpdateDTO dto = new ProjektUpdateDTO(
                    null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null);

            when(projektRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.updateProjekt(dto, id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("The Projekt with ID MISSING was not found.");

            verify(projektRepository).findById(id);
            verify(projektMapper, never()).toEntity(dto);
            verify(projektMapper, never()).update(Mockito.any(), Mockito.any());
            verify(projektRepository, never()).update(Mockito.any(Projekt.class));
        }
    }

    @Nested
    class DeleteProjekt {

        @Test
        void givenIdExists_thenDeleteProjekt() {
            final String id = "1234567";

            when(projektRepository.findById(id)).thenReturn(Optional.of(new Projekt()));

            unitUnderTest.deleteProjekt(id);

            verify(projektRepository, times(1)).findById(id);
            verify(projektRepository, times(1)).deleteById(id);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            final String id = "MISSING";

            when(projektRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> unitUnderTest.deleteProjekt(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("The Projekt with ID MISSING was not found.");

            verify(projektRepository, times(1)).findById(id);
            verify(projektRepository, never()).deleteById(id);
        }
    }

    @Nested
    class GetReportAuswertungProjektFormContextDTOs {

        @Test
        void givenProjects_thenReturnReportFormContextDTOs() {
            final List<ProjektKrisofpFormContextDTO> expected = List.of(mock(ProjektKrisofpFormContextDTO.class));

            when(projektRepository.findAllKrisofp()).thenReturn(List.of());
            when(projektMapper.toKrisofpFormContext(List.of()))
                    .thenReturn(expected);

            final List<ProjektKrisofpFormContextDTO> result = unitUnderTest.getProjektKrisofpFormContextDTOs();

            verify(projektRepository, times(1)).findAllKrisofp();
            verify(projektMapper, times(1))
                    .toKrisofpFormContext(List.of());
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    class GetReportBewilligungAuszahlungProjektFormContextDTOs {

        @Test
        void givenProjects_thenReturnReportFormContextDTOs() {
            final List<ProjektBasicFormContextDTO> expected = List.of(mock(ProjektBasicFormContextDTO.class));

            when(projektRepository.findAllBasic()).thenReturn(List.of());
            when(projektMapper.toBasicFormContext(List.of()))
                    .thenReturn(expected);

            final List<ProjektBasicFormContextDTO> result = unitUnderTest.getProjektBasicFormContextDTOs();

            verify(projektRepository, times(1)).findAllBasic();
            verify(projektMapper, times(1))
                    .toBasicFormContext(List.of());
            assertThat(result).isEqualTo(expected);
        }
    }

    @Test
    void givenProjects_thenMapsTheirReportFormContext() {
        final List<ProjektBasicFormContextDTO> expected = List.of(mock(ProjektBasicFormContextDTO.class));

        when(projektRepository.findAllBasic()).thenReturn(List.of());
        when(projektMapper.toBasicFormContext(List.of())).thenReturn(expected);

        final var result = unitUnderTest.getProjektBasicFormContextDTOs();

        assertThat(result).isEqualTo(expected);
        verify(projektRepository).findAllBasic();
        verify(projektMapper).toBasicFormContext(List.of());
    }

    @Test
    void givenExistingProjnr_thenReturnsProjekt() {
        final String projnr = "1234567";
        final Projekt projekt = mock(Projekt.class);

        when(projektRepository.findById(projnr)).thenReturn(Optional.of(projekt));

        final Projekt result = unitUnderTest.getProjekt(projnr);

        assertThat(result).isSameAs(projekt);
        verify(projektRepository).findById(projnr);
    }

    @Test
    void givenMissingProjnr_thenThrowsNotFoundException() {
        final String projnr = "MISSING";

        when(projektRepository.findById(projnr)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unitUnderTest.getProjekt(projnr))
                .hasMessage("The Projekt with ID MISSING was not found.");

        verify(projektRepository).findById(projnr);
    }
}
