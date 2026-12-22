package de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantrage;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege.dto.ReportUnbedenklichkeitsAntraegeDTO;
import de.muenchen.oss.foerdermittel.backend.report.unbedenklichkeitsantraege.dto.ReportUnbedenklichkeitsAntraegeMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportUnbedenklichkeitsAntraegeMapperTest {
    private final ReportUnbedenklichkeitsAntraegeMapper reportUnbedenklichkeitsAntraegeMapper = new ReportUnbedenklichkeitsAntraegeMapper();

    @Test
    void givenReportUnbedenklichkeitsAntraegeDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportUnbedenklichkeitsAntraegeDTO dto = new ReportUnbedenklichkeitsAntraegeDTO(2023, 2025, "SBL1", "1", "1", "11", "KB1", "Projektstraße 1",
                "Projekt 1", "1234567",
                true, true, true, true, true, Krisofp.K);

        // When
        final Map<String, Object> parameters = reportUnbedenklichkeitsAntraegeMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(16)
                .containsEntry("P_JAHR_VON", dto.jahrVon().toString())
                .containsEntry("P_JAHR_BIS", dto.jahrBis().toString())
                .containsEntry("P_SBL", "SBL1")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "11")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_FAG", "1")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_NOTIZ", "1")
                .containsEntry("P_FAG", "1")
                .containsEntry("P_OFFEN", "1")
                .containsEntry("P_NUR_FRIST", "1")
                .containsEntry("P_U", "1")
                .containsEntry("P_KRISOFP", Krisofp.K.name())

        ;

    }
}
