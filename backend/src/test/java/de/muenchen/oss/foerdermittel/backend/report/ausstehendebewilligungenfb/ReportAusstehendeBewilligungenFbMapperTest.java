package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.dto.ReportAusstehendeBewilligungenFbDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungenfb.dto.ReportAusstehendeBewilligungenFbMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportAusstehendeBewilligungenFbMapperTest {
    private final ReportAusstehendeBewilligungenFbMapper reportAusstehendeBewilligungenFbMapper = new ReportAusstehendeBewilligungenFbMapper();

    @Test
    void givenReportAusstehendeBewilligungenFbDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportAusstehendeBewilligungenFbDTO dto = new ReportAusstehendeBewilligungenFbDTO(
                1999,
                2026,
                "1",
                "1",
                "1",
                "KB1",
                "Projektstraße 1",
                "Projekt 1",
                "1234567",
                Krisofp.K,
                false,
                false,
                false);

        // When
        final Map<String, Object> parameters = reportAusstehendeBewilligungenFbMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(13)
                .containsEntry("P_JAHR_VON", "1999")
                .containsEntry("P_JAHR_BIS", "2026")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "1")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_FAG", "0")
                .containsEntry("P_NOTIZ", "0")
                .containsEntry("P_KRISOFP", Krisofp.K.name());

    }
}
