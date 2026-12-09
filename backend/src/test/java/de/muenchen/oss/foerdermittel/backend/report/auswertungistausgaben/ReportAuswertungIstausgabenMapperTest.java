package de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben;

import static de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto.ReportAuswertungIstausgabenSort.STRASSE_PROJEKTNUMMER;
import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto.ReportAuswertungIstausgabenDTO;
import de.muenchen.oss.foerdermittel.backend.report.auswertungistausgaben.dto.ReportAuswertungIstausgabenMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportAuswertungIstausgabenMapperTest {
    private final ReportAuswertungIstausgabenMapper reportAuswertungIstausgabenMapper = new ReportAuswertungIstausgabenMapper();

    @Test
    void givenReportAuswertungIstausgabenDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportAuswertungIstausgabenDTO dto = new ReportAuswertungIstausgabenDTO(
                2026,
                "1",
                "1",
                "1",
                "1",
                "KB1",
                "Projektstraße 1",
                "Projekt 1",
                "1234567",
                Krisofp.F,
                "1",
                false,
                false,
                STRASSE_PROJEKTNUMMER);

        // When
        final Map<String, Object> parameters = reportAuswertungIstausgabenMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(13)
                .containsEntry("P_JAHR", "2026")
                .containsEntry("P_SBL", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "1")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_OFFEN", "0")
                .containsEntry("P_FAG", "0")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_KRISOFP", Krisofp.F.name())
                .containsEntry("P_KRH", "1");

    }
}
