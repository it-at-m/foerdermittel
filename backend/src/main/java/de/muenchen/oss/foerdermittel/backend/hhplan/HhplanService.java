
package de.muenchen.oss.foerdermittel.backend.hhplan;

import de.muenchen.oss.foerdermittel.backend.hhplan.dto.HhplanFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.hhplan.dto.HhplanMapper;
import de.muenchen.oss.foerdermittel.backend.hhplan.dto.HhplanResponseDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class HhplanService {

    private final HhplanRepository hhplanRepository;
    private final HhplanMapper hhplanMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<HhplanResponseDTO> getHhplan(
            final BigDecimal hhjahr,
            final Pageable pageable) {

        log.info("Get Hhplan for Haushaltsjahr {}", hhjahr);

        return hhplanRepository
                .findAllByHhjJahr(hhjahr, pageable)
                .map(hhplanMapper::toDTO);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public HhplanFormContext getHhplanFormContext() {
        log.info("Get Hhplan form context");

        return new HhplanFormContext(
                hhplanRepository.findAllHhplan());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<HhplanFormContextDTO> getHhplanFormContextDTOs() {
        log.info("Get Hhplan report form context");

        return hhplanMapper.toFormContextFromBasic(
                hhplanRepository.findReportHhplan());
    }

}
