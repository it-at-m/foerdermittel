package de.muenchen.oss.foerdermittel.backend.unterabschnitt;

import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.HauptabschnittService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittCreateDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittMapper;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittResponseDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittUpdateDTO;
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
public class UnterabschnittService {

    private final HauptabschnittService hauptabschnittService;
    private final UnterabschnittRepository unterabschnittRepository;
    private final UnterabschnittMapper unterabschnittMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Unterabschnitt getUnterabschnitt(final String ua) {
        log.info("Get Unterabschnitt with ua {}", ua);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                ua, unterabschnittRepository, Unterabschnitt.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Unterabschnitt> getUnterabschnitte(final Pageable pageable) {
        log.info("Get Unterabschnitte with Pageable {}", pageable);
        return unterabschnittRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public UnterabschnittFormContext getUnterabschnittFormContext() {
        log.info("Get Unterabschnitt form context");

        return new UnterabschnittFormContext(
                unterabschnittRepository.findAllUas(),
                hauptabschnittService.getHauptabschnittFormContextDTOs());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public UnterabschnittResponseDTO createUnterabschnitt(final UnterabschnittCreateDTO unterabschnittCreateDTO) {
        final Unterabschnitt unterabschnitt = unterabschnittMapper.toEntity(unterabschnittCreateDTO);
        log.debug("Create Unterabschnitt {}", unterabschnitt);
        final Unterabschnitt saved = unterabschnittRepository.insert(unterabschnitt);
        return unterabschnittMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public UnterabschnittResponseDTO updateUnterabschnitt(final UnterabschnittUpdateDTO unterabschnittUpdateDTO, final String ua) {
        final Unterabschnitt foundUnterabschnitt = ServiceUtils.getEntityOrThrowNotFoundException(ua, unterabschnittRepository, Unterabschnitt.class);
        final Unterabschnitt unterabschnitt = unterabschnittMapper.toEntity(unterabschnittUpdateDTO);
        unterabschnittMapper.update(unterabschnitt, foundUnterabschnitt);
        log.debug("Update Unterabschnitt {}", foundUnterabschnitt);
        final Unterabschnitt saved = unterabschnittRepository.update(foundUnterabschnitt);
        return unterabschnittMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteUnterabschnitt(final String ua) {
        log.debug("Delete Unterabschnitt with ID {}", ua);
        ServiceUtils.getEntityOrThrowNotFoundException(ua, unterabschnittRepository, Unterabschnitt.class);
        unterabschnittRepository.deleteById(ua);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<UnterabschnittFormContextDTO> getUnterabschnittFormContextDTOs() {
        return unterabschnittMapper.toFormContext(unterabschnittRepository.findAllByOrderByUaAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByUnterabschnitt(final String kurzform) {
        ServiceUtils.checkExistsOrThrowNotFoundException(kurzform, unterabschnittRepository, Unterabschnitt.class);
    }

}
