
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.AntragRepository;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import java.util.List;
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
    private final AntragMapper antragMapper;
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
    public BewilligungFormContext getBewilligungFormContext() {
        log.info("Get Bewilligung form context");

        return new BewilligungFormContext(
                bewilligungMapper.toFormContext(bewilligungRepository.findAllByOrderByIdAsc()),
                antragRepository.findAllBasic(),
                List.of(Krw.values()),
                List.of(Bzuwart.values()));
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public BewilligungResponseDTO createBewilligung(final BewilligungCreateDTO bewilligungCreateDTO) {
        if (bewilligungRepository.existsByAntragId(bewilligungCreateDTO.antId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Für diesen Antrag existiert bereits eine Bewilligung.");
        }

        final Bewilligung bewilligung = bewilligungMapper.toEntity(bewilligungCreateDTO);
        log.debug("Create Bewilligung: {}", bewilligung);
        final Bewilligung saved = bewilligungRepository.insert(bewilligung, true);
        return bewilligungMapper.toDTO(saved);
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
}
