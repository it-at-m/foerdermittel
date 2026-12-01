package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.AntragService;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragMapper;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammFormContext;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class BewilligungService {

    private final BewilligungRepository bewilligungRepository;
    private final BewilligungMapper bewilligungMapper;
    private final AntragService antragService;
    private final ProjektService projektService;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Bewilligung> getBewilligungen(final Pageable pageable) {
        log.info("Get Bewilligung with Pageable {}", pageable);
        return bewilligungRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public BewilligungFormContext getBewilligungFormContext() {
        log.info("Get Bewilligung form context");
        return new BewilligungFormContext(
                bewilligungMapper.toFormContext(bewilligungRepository.findAll()),
                projektService.getProjektFormContextDTOs(),
                antragService.getAntragProjektFormContextDTOs(),
                List.of(Krw.values()),
                List.of(Bzuwart.values());
    }


}
