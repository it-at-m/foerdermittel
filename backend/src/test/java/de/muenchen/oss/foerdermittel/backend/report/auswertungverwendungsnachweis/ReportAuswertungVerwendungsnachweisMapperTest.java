
package de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis;

import static de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis.dto.ReportAuswertungVerwendungsnachweisSort.PROJEKTNUMMER;
import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.projekt.Krisofp;
import de.muenchen.oss.foerdermittel.backend.report.ReportFormat;
import de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis.dto.ReportAuswertungVerwendungsnachweisDTO;
import de.muenchen.oss.foerdermittel.backend.report.auswertungverwendungsnachweis.dto.ReportAuswertungVerwendungsnachweisMapper;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReportAuswertungVerwendungsnachweisMapperTest {

    private final ReportAuswertungVerwendungsnachweisMapper reportAuswertungVerwendungsnachweisMapper = new ReportAuswertungVerwendungsnachweisMapper();

    @ParameterizedTest
    @CsvSource({ "1, 01", "2, 02", "3, 03", "4, 04", "5, 05", "6, 06", "7, 07", "8, 08", "9, 09", "10, 10", "11, 11", "12, 12" })
    void givenReportAuswertungVerwendungsnachweisDTO_thenReturnsCorrectParameters(
            Integer monat, String expectedMonth) {

        final ReportAuswertungVerwendungsnachweisDTO dto = new ReportAuswertungVerwendungsnachweisDTO(
                2025,
                monat,
                "SBL1",
                "1",
                "11",
                "UA1",
                "KRH1",
                "Projekt 1",
                "Projektstraße 1",
                "KB1",
                false,
                false,
                false,
                false,
                Krisofp.K,
                "1",
                "1",
                ReportFormat.PDF,
                PROJEKTNUMMER);

        final Map<String, Object> parameters = reportAuswertungVerwendungsnachweisMapper.toJasperParameters(dto);

        assertThat(parameters)
                .hasSize(17)
                .containsEntry("P_JAHR", "2025")
                .containsEntry("P_MONAT", expectedMonth)
                .containsEntry("P_BEZ", "1")
                .containsEntry("P_SBL", "SBL1")
                .containsEntry("P_FB", "11")
                .containsEntry("P_UA", "UA1")
                .containsEntry("P_KURZ", "KB1")
                .containsEntry("P_KRISOFP", Krisofp.K.name())
                .containsEntry("P_SGT", "1")
                .containsEntry("P_BPG", "1")
                .containsEntry("P_KRH", "KRH1")
                .containsEntry("P_PSTRASSE", "%Projektstraße 1%")
                .containsEntry("P_PNAME", "%Projekt 1%")
                .containsEntry("P_NOTIZ", "0")
                .containsEntry("P_OHNE_SCHLUSS", "0")
                .containsEntry("P_FAG", "0")
                .containsEntry("P_WIN", "0");
    }
}
