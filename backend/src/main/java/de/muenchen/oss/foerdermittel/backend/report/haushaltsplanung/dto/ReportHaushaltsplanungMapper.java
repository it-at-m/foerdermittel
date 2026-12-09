package de.muenchen.oss.foerdermittel.backend.report.haushaltsplanung.dto;

import de.muenchen.oss.foerdermittel.backend.report.util.ReportControllerUtil;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ReportHaushaltsplanungMapper {
    public Map<String, Object> toJasperParameters(final ReportHaushaltsplanungDTO dto) {
        final Map<String, Object> parameters = new HashMap<>();

        parameters.put("P_JAHR", dto.haushaltsjahr());
        parameters.put("P_FB", ReportControllerUtil.toTrimmedStringOrNull(dto.fb()));
        parameters.put("P_FIPO", ReportControllerUtil.toTrimmedStringOrNull(dto.fipo()));
        parameters.put("P_SBL", ReportControllerUtil.toTrimmedStringOrNull(dto.sbl()));
        parameters.put("P_BEZ", ReportControllerUtil.toTrimmedStringOrNull(dto.bez()));
        parameters.put("P_HH", dto.hh() ? "1" : "0");

        return parameters;
    }
}
