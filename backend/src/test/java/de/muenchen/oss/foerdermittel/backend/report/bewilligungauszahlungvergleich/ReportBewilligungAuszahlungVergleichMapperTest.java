package de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich.dto.ReportBewilligungAuszahlungVergleichDTO;
import de.muenchen.oss.foerdermittel.backend.report.bewilligungauszahlungvergleich.dto.ReportBewilligungAuszahlungVergleichMapper;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportBewilligungAuszahlungVergleichMapperTest {
    private final ReportBewilligungAuszahlungVergleichMapper reportBewilligungAuszahlungVergleichMapper = new ReportBewilligungAuszahlungVergleichMapper();

    @Test
    void givenReportBewilligungAuszahlungVergleichDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportBewilligungAuszahlungVergleichDTO dto = new ReportBewilligungAuszahlungVergleichDTO(
                1998,
                2020,
                12,
                LocalDate.of(2026, 12, 11),
                "SBL1",
                "1",
                "1",
                "11",
                "KB1",
                "Projektstraße 1",
                "Projekt 1",
                "1234567",
                false,
                false,
                false,
                false,
                false,
                Krisofp.K,
                ReportFormat.PDF);

        // When
        final Map<String, Object> parameters = reportBewilligungAuszahlungVergleichMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(18)
                .containsEntry("P_JAHR_VON", dto.jahrVon().toString())
                .containsEntry("P_JAHR_BIS", dto.jahrBis().toString())
                .containsEntry("P_MONAT", dto.monat().toString())
                .containsEntry("P_BDATUM", "11.12.2026")
                .containsEntry("P_SBL", "SBL1")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "11")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_OFFEN", "0")
                .containsEntry("P_NICHT_OFFEN", "0")
                .containsEntry("P_ERFOLGT", "0")
                .containsEntry("P_BEWILL_OFFEN", "0")
                .containsEntry("P_FAG", "0")
                .containsEntry("P_KRISOFP", Krisofp.K.name());

    }
}
