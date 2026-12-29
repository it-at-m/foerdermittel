package de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungeinrichtungen;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungseinrichtungen.dto.ReportKinderbetreuungseinrichtungenDTO;
import de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungseinrichtungen.dto.ReportKinderbetreuungseinrichtungenMapper;
import de.muenchen.oss.foerdermittel.backend.report.kinderbetreuungseinrichtungen.dto.ReportKinderbetreuungseinrichtungenSort;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportKinderbetreuungseinrichtungenMapperTest {
    private final ReportKinderbetreuungseinrichtungenMapper reportKinderbetreuungseinrichtungenMapper = new ReportKinderbetreuungseinrichtungenMapper();

    @Test
    void givenReportAuswertungAntraegeDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportKinderbetreuungseinrichtungenDTO dto = new ReportKinderbetreuungseinrichtungenDTO(2023, "SBL1", "1", "1", "11", "KB1", "Projektstraße 1",
                "Projekt 1",
                Krisofp.K, true,
                ReportKinderbetreuungseinrichtungenSort.FOERDERBEREICH_PROJEKTNUMMER, ReportFormat.PDF);

        // When
        final Map<String, Object> parameters = reportKinderbetreuungseinrichtungenMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(10)
                .containsEntry("P_JAHR", dto.jahr().toString())
                .containsEntry("P_SBL", "SBL1")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "11")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_OFFEN", "1")
                .containsEntry("P_KRISOFP", Krisofp.K.name());

    }
}
