package de.muenchen.oss.foerdermittel.backend.termin;

import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminCreateDTO;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminMapper;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminResponseDTO;
import de.muenchen.oss.foerdermittel.backend.termin.dto.TerminUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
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
public class TerminService {

    private final TerminRepository terminRepository;
    private final ProjektService projektService;
    private final TerminMapper terminMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Termin> getTermin(final Pageable pageable) {
        log.info("Get Termin with Pageable: {}", pageable);
        return terminRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public TerminFormContext getTerminFormContext() {
        log.info("Get Termin form context");

        return new TerminFormContext(
                terminRepository.findAllTermine(),
                projektService.getProjektFormContextDTOs());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public TerminResponseDTO createTermin(final TerminCreateDTO terminCreateDTO) {
        final Termin termin = terminMapper.toEntity(terminCreateDTO);
        log.debug("Create Termin: {}", termin);
        final Termin saved = terminRepository.insert(termin);
        return terminMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public TerminResponseDTO updateTermin(final TerminUpdateDTO terminUpdateDTO, final Long terminID) {
        final Termin foundTermin = ServiceUtils.getEntityOrThrowNotFoundException(terminID, terminRepository, Termin.class);
        final Termin termin = terminMapper.toEntity(terminUpdateDTO);
        terminMapper.update(termin, foundTermin);
        log.debug("Update Termin: {}", foundTermin);
        final Termin saved = terminRepository.update(foundTermin);
        return terminMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteTermin(final Long terminID) {
        log.debug("Delete Termin: {}", terminID);
        final Termin termin = ServiceUtils.getEntityOrThrowNotFoundException(terminID, terminRepository, Termin.class);
        terminRepository.delete(termin);
    }
}
