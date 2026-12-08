package de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenDTO;
import de.muenchen.oss.foerdermittel.backend.report.ausstehendebewilligungen.dto.ReportAusstehendeBewilligungenMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportAusstehendeBewilligungenMapperTest {
    private final ReportAusstehendeBewilligungenMapper reportAusstehendeBewilligungenMapper = new ReportAusstehendeBewilligungenMapper();

    @Test
    void givenReportAusstehendeBewilligungenDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportAusstehendeBewilligungenDTO dto = new ReportAusstehendeBewilligungenDTO(
                1999,
                2026,
                "SL1",
                "1",
                "1",
                "1",
                "KB1",
                "Projektstraße 1",
                "Projekt 1",
                "1234567",
                false,
                false,
                Krisofp.K,
                Antragstyp.A);

        // When
        final Map<String, Object> parameters = reportAusstehendeBewilligungenMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(14)
                .containsEntry("P_JAHR_VON", "1999")
                .containsEntry("P_JAHR_BIS", "2026")
                .containsEntry("P_SBL", "SL1")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "1")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_FAG", "0")
                .containsEntry("P_NOTIZ", "0")
                .containsEntry("P_KRISOFP", Krisofp.K.name())
                .containsEntry("P_ATYP", Antragstyp.A.name());

    }
}
