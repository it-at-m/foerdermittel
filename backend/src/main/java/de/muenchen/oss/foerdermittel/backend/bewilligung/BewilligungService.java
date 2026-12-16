
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.AntragRepository;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class BewilligungService {

    private final BewilligungRepository bewilligungRepository;
    private final BewilligungMapper bewilligungMapper;
    private final AntragRepository antragRepository;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<BewilligungResponseDTO> getBewilligungen(final Pageable pageable) {
        log.info("Get Bewilligungen with Pageable {}", pageable);

        return bewilligungRepository.findAll(pageable)
                .map(bewilligungMapper::toDTO);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public BewilligungFormContext getBewilligungFormContext(final Long antId) {
        log.info("Get Bewilligung form context");

        return new BewilligungFormContext(
                bewilligungMapper.toFormContext(bewilligungRepository.findAllByOrderByIdAsc()),
                antragRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public BewilligungResponseDTO createBewilligung(final BewilligungCreateDTO bewilligungCreateDTO) {
        validateAntragHasNoBewilligung(bewilligungCreateDTO.antId());

        final Bewilligung bewilligung = bewilligungMapper.toEntity(bewilligungCreateDTO);

        copyLastBewilligungValues(bewilligung, bewilligungCreateDTO.antId());

        validateBewilligung(bewilligung);

        log.debug("Create Bewilligung: {}", bewilligung);

        final Bewilligung saved = bewilligungRepository.insert(bewilligung, true);
        return bewilligungMapper.toDTO(saved);
    }

    private void validateBewilligung(final Bewilligung bewilligung) {
        if (bewilligung.getAfsatz() == null
                || bewilligung.getBfsatz() == null
                || bewilligung.getBzwfkosten() == null
                || bewilligung.getGeszuwendungen() == null
                || bewilligung.getGeskonnex() == null) {
            throw new IllegalArgumentException("Bitte alle Pflichtfelder der Bewilligung ausfüllen.");
        }
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public BewilligungResponseDTO updateBewilligung(
            final BewilligungUpdateDTO bewilligungUpdateDTO, final Long bewilligungID) {
        final Bewilligung foundBewilligung = ServiceUtils.getEntityOrThrowNotFoundException(
                bewilligungID, bewilligungRepository, Bewilligung.class);
        final Bewilligung bewilligung = bewilligungMapper.toEntity(bewilligungUpdateDTO);
        bewilligungMapper.update(bewilligung, foundBewilligung);
        log.debug("Update Bewilligung {}", foundBewilligung);
        final Bewilligung saved = bewilligungRepository.update(foundBewilligung, true);
        return bewilligungMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public void deleteBewilligung(final Long bewilligungID) {
        log.debug("Delete Bewilligung: {}", bewilligungID);
        final Bewilligung bewilligung = ServiceUtils.getEntityOrThrowNotFoundException(
                bewilligungID, bewilligungRepository, Bewilligung.class);

        bewilligungRepository.delete(bewilligung);
    }

    private void validateAntragHasNoBewilligung(final Long antId) {
        if (bewilligungRepository.existsByAntragId(antId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Für diesen Antrag existiert bereits eine Bewilligung.");
        }
    }

    @SuppressWarnings("PMD.CognitiveComplexity")
    private void copyLastBewilligungValues(final Bewilligung bewilligung, final Long antId) {
        bewilligungRepository.findFirstByAntragIdOrderByIdDesc(antId)
                .ifPresent(letzte -> {
                    if (bewilligung.getAfsatz() == null) {
                        bewilligung.setAfsatz(letzte.getAfsatz());
                    }
                    if (bewilligung.getBfsatz() == null) {
                        bewilligung.setBfsatz(letzte.getBfsatz());
                    }
                    if (bewilligung.getBzwfkosten() == null) {
                        bewilligung.setBzwfkosten(letzte.getBzwfkosten());
                    }
                    if (bewilligung.getBzuwendungZ() == null) {
                        bewilligung.setBzuwendungZ(letzte.getBzuwendungZ());
                    }
                    if (bewilligung.getBzuwendungD() == null) {
                        bewilligung.setBzuwendungD(letzte.getBzuwendungD());
                    }
                    if (bewilligung.getBzuwendungK() == null) {
                        bewilligung.setBzuwendungK(letzte.getBzuwendungK());
                    }
                    if (bewilligung.getGeszuwendungen() == null) {
                        bewilligung.setGeszuwendungen(letzte.getGeszuwendungen());
                    }
                    if (bewilligung.getGeskonnex() == null) {
                        bewilligung.setGeskonnex(letzte.getGeskonnex());
                    }
                    if (bewilligung.getBzuwart() == null) {
                        bewilligung.setBzuwart(letzte.getBzuwart());
                    }
                    if (bewilligung.getKrw() == null) {
                        bewilligung.setKrw(letzte.getKrw());
                    }
                });
    }
}
