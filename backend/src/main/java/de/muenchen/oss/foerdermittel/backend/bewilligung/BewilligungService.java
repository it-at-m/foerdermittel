
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.antrag.AntragService;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungAntragFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;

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
public class BewilligungService {

    private final BewilligungRepository bewilligungRepository;
    private final BewilligungMapper bewilligungMapper;
    private final AntragService antragService;
    private final ProjektService projektService;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Bewilligung> getBewilligungen(final Pageable pageable) {
        log.info("Get Bewilligungen with Pageable {}", pageable);
        return bewilligungRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public BewilligungFormContext getBewilligungFormContext() {
        log.info("Get Bewilligung form context");

        final List<BewilligungFormContextDTO> bewilligungen = bewilligungRepository
                .findAll()
                .stream()
                .map(bewilligungMapper::toFormContextDTO)
                .toList();

        final List<BewilligungAntragFormContextDTO> antraege = antragService.getBewilligungAntragFormContextDTOs();

        return new BewilligungFormContext(
                bewilligungen,
                projektService.getProjektFormContextDTOs(),
                antraege,
                List.of(Krw.values()),
                List.of(Bzuwart.values()));
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public Bewilligung createBewilligung(
            final Bewilligung bewilligung,
            final String projnr,
            final Long antID) {
        final Projekt projekt = projektService.getProjekt(projnr);
        bewilligung.setProjekt(projekt);

        final Antrag antrag = antragService.getAntrag(antID);
        bewilligung.setAntrag(antrag);

        log.debug("Create Bewilligung: {}", bewilligung);
        return bewilligungRepository.insert(bewilligung);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public Bewilligung updateBewilligung(
            final Bewilligung bewilligung,
            final Long bewilligungID) {
        final Bewilligung foundBewilligung = ServiceUtils.getEntityOrThrowNotFoundException(
                bewilligungID, bewilligungRepository, Bewilligung.class);

        bewilligungMapper.update(bewilligung, foundBewilligung);

        log.debug("Update Bewilligung: {}", foundBewilligung);
        return bewilligungRepository.update(foundBewilligung);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public void deleteBewilligung(final Long bewilligungID) {
        log.debug("Delete Bewilligung: {}", bewilligungID);
        final Bewilligung bewilligung = ServiceUtils.getEntityOrThrowNotFoundException(
                bewilligungID, bewilligungRepository, Bewilligung.class);

        bewilligungRepository.delete(bewilligung);
    }
}
