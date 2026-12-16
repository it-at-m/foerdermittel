
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
        bewilligung.setAfsatz(BigDecimal.valueOf(1));
        bewilligung.setBfsatz(BigDecimal.valueOf(2));
        bewilligung.setBzwfkosten(BigDecimal.valueOf(10000));
        bewilligung.setGeszuwendungen(BigDecimal.valueOf(100000));
        bewilligung.setGeskonnex(BigDecimal.valueOf(10000));
        return bewilligung;
    }

    private static BewilligungCreateDTO createDTO() {
        return new BewilligungCreateDTO(
                ANTID,
                PROJNR,
                BigDecimal.valueOf(1),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(20000),
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(10000),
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
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(10000),
                BigDecimal.valueOf(20000),
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(10000),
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

            final BewilligungFormContext result = unitUnderTest.getBewilligungFormContext(null);

            assertThat(result.antraege()).isEmpty();
            assertThat(result.bewilligungen()).isEmpty();

            verify(bewilligungRepository).findAllByOrderByIdAsc();
            verify(bewilligungMapper).toFormContext(List.of());
            verify(antragRepository).findAllBasic();
            verify(bewilligungRepository, never())
                    .findFirstByAntragIdOrderByIdDesc(anyLong());
        }
    }

    @Nested
    class CreateBewilligung {

        @Test
        void givenNewBewilligung_thenInsertAndReturnResponse() {
            final BewilligungCreateDTO dto = createDTO();
            final Bewilligung bewilligung = bewilligung();
            final Bewilligung saved = bewilligung();
            final BewilligungResponseDTO response = Mockito.mock(BewilligungResponseDTO.class);

            when(bewilligungMapper.toEntity(dto)).thenReturn(bewilligung);
            when(bewilligungRepository.findFirstByAntragIdOrderByIdDesc(ANTID))
                    .thenReturn(Optional.empty());
            when(bewilligungRepository.insert(bewilligung, true)).thenReturn(saved);
            when(bewilligungMapper.toDTO(saved)).thenReturn(response);

            assertThat(unitUnderTest.createBewilligung(dto)).isSameAs(response);

            verify(bewilligungMapper).toEntity(dto);
            verify(bewilligungRepository).findFirstByAntragIdOrderByIdDesc(ANTID);
            verify(bewilligungRepository).insert(bewilligung, true);
            verify(bewilligungMapper).toDTO(saved);
        }

        @Test
        void givenLastBewilligung_thenCopyMissingValuesFromLastBewilligung() {
            final BewilligungCreateDTO dto = createDTO();
            final Bewilligung bewilligung = new Bewilligung();
            final Bewilligung letzteBewilligung = bewilligung();

            letzteBewilligung.setAfsatz(BigDecimal.valueOf(3));
            letzteBewilligung.setBfsatz(BigDecimal.valueOf(4));
            letzteBewilligung.setBzwfkosten(BigDecimal.valueOf(30000));
            letzteBewilligung.setBzuwendungZ(BigDecimal.valueOf(30000));
            letzteBewilligung.setBzuwendungD(BigDecimal.valueOf(40000));
            letzteBewilligung.setBzuwendungK(BigDecimal.valueOf(50000));
            letzteBewilligung.setGeszuwendungen(BigDecimal.valueOf(200000));
            letzteBewilligung.setGeskonnex(BigDecimal.valueOf(30000));
            letzteBewilligung.setBzuwart(Bzuwart.T);
            letzteBewilligung.setKrw(Krw.H);

            final BewilligungResponseDTO response = Mockito.mock(BewilligungResponseDTO.class);

            when(bewilligungMapper.toEntity(dto)).thenReturn(bewilligung);
            when(bewilligungRepository.findFirstByAntragIdOrderByIdDesc(ANTID))
                    .thenReturn(Optional.of(letzteBewilligung));
            when(bewilligungRepository.insert(bewilligung, true)).thenReturn(bewilligung);
            when(bewilligungMapper.toDTO(bewilligung)).thenReturn(response);

            assertThat(unitUnderTest.createBewilligung(dto)).isSameAs(response);

            assertThat(bewilligung.getAfsatz()).isEqualByComparingTo("3");
            assertThat(bewilligung.getBfsatz()).isEqualByComparingTo("4");
            assertThat(bewilligung.getBzwfkosten()).isEqualByComparingTo("30000");
            assertThat(bewilligung.getBzuwendungZ()).isEqualByComparingTo("30000");
            assertThat(bewilligung.getBzuwendungD()).isEqualByComparingTo("40000");
            assertThat(bewilligung.getBzuwendungK()).isEqualByComparingTo("50000");
            assertThat(bewilligung.getGeszuwendungen()).isEqualByComparingTo("200000");
            assertThat(bewilligung.getGeskonnex()).isEqualByComparingTo("30000");
            assertThat(bewilligung.getBzuwart()).isEqualTo(Bzuwart.T);
            assertThat(bewilligung.getKrw()).isEqualTo(Krw.H);

            verify(bewilligungRepository).findFirstByAntragIdOrderByIdDesc(ANTID);
            verify(bewilligungRepository).insert(bewilligung, true);
        }

        @Test
        void givenExistingValues_thenDoNotOverwriteThem() {
            final BewilligungCreateDTO dto = createDTO();
            final Bewilligung bewilligung = bewilligung();
            final Bewilligung letzteBewilligung = bewilligung();

            letzteBewilligung.setAfsatz(BigDecimal.valueOf(3));
            letzteBewilligung.setBfsatz(BigDecimal.valueOf(4));

            when(bewilligungMapper.toEntity(dto)).thenReturn(bewilligung);
            when(bewilligungRepository.findFirstByAntragIdOrderByIdDesc(ANTID))
                    .thenReturn(Optional.of(letzteBewilligung));
            when(bewilligungRepository.insert(bewilligung, true)).thenReturn(bewilligung);
            when(bewilligungMapper.toDTO(bewilligung))
                    .thenReturn(Mockito.mock(BewilligungResponseDTO.class));

            unitUnderTest.createBewilligung(dto);

            assertThat(bewilligung.getAfsatz()).isEqualByComparingTo("1");
            assertThat(bewilligung.getBfsatz()).isEqualByComparingTo("2");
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
