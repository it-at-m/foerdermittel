package de.muenchen.oss.foerdermittel.backend.report.vorzeitigerbaubeginn;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Antragstyp;
import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.vorzeitigerbaubeginn.dto.ReportVorzeitigerBaubeginnDTO;
import de.muenchen.oss.foerdermittel.backend.report.vorzeitigerbaubeginn.dto.ReportVorzeitigerBaubeginnMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class ReportVorzeitigerBaubeginnMapperTest {
    private final ReportVorzeitigerBaubeginnMapper reportVorzeitigerBaubeginnMapper = new ReportVorzeitigerBaubeginnMapper();

    @Test
    void givenReportVorzeitigerBaubeginnDTO_thenReturnsCorrectParameters() {
        // Given
        final ReportVorzeitigerBaubeginnDTO dto = new ReportVorzeitigerBaubeginnDTO(2023, 2025, "SBL1", "1", "1", "11", "KB1", "Projektstraße 1", "Projekt 1",
                "1234567", true,
                true, Krisofp.K, Antragstyp.A);

        // When
        final Map<String, Object> parameters = reportVorzeitigerBaubeginnMapper.toJasperParameters(dto);

        // Then
        assertThat(parameters)
                .hasSize(14)
                .containsEntry("P_JAHR_VON", dto.jahrVon().toString())
                .containsEntry("P_JAHR_BIS", dto.jahrBis().toString())
                .containsEntry("P_SBL", "SBL1")
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_FB", "1")
                .containsEntry("P_UA", "11")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_PROJNR", "1234567")
                .containsEntry("P_FAG", "1")
                .containsEntry("P_NOTIZ", "1")
                .containsEntry("P_KRISOFP", Krisofp.K.name())
                .containsEntry("P_ATYP", Antragstyp.A.name());

    }
}
