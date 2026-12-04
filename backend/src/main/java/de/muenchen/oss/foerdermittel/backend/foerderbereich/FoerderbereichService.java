package de.muenchen.oss.foerdermittel.backend.foerderbereich;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichCreateDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichResponseDTO;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.dto.FoerderbereichUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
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
public class FoerderbereichService {

    private final FoerderbereichRepository foerderbereichRepository;
    private final FoerderbereichMapper foerderbereichMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Foerderbereich getFoerderbereich(final BigDecimal fb) {
        log.info("Get Foerderbereich with fb {}", fb);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                fb, foerderbereichRepository, Foerderbereich.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Foerderbereich> getFoerderbereiche(final Pageable pageable) {
        log.info("Get Foerderbereiche with Pageable {}", pageable);
        return foerderbereichRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<FoerderbereichFormContextDTO> getFoerderbereichFormContextDTOs() {
        return foerderbereichMapper.toFormContext(foerderbereichRepository.findAllByOrderByFbAsc());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public FoerderbereichFormContext getFoerderbereichFormContext() {
        log.info("Get Foerderbereich form context");
        return new FoerderbereichFormContext(foerderbereichRepository.findAllFb());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public FoerderbereichResponseDTO createFoerderbereich(final FoerderbereichCreateDTO foerderbereichCreateDTO) {
        final Foerderbereich foerderbereich = foerderbereichMapper.toEntity(foerderbereichCreateDTO);
        log.debug("Create Foerderbereich {}", foerderbereich);
        final Foerderbereich saved = foerderbereichRepository.insert(foerderbereich);
        return foerderbereichMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public FoerderbereichResponseDTO updateFoerderbereich(final FoerderbereichUpdateDTO foerderbereichUpdateDTO, final BigDecimal foerderbereichId) {
        final Foerderbereich foundFoerderbereich = ServiceUtils.getEntityOrThrowNotFoundException(foerderbereichId, foerderbereichRepository,
                Foerderbereich.class);
        final Foerderbereich foerderbereich = foerderbereichMapper.toEntity(foerderbereichUpdateDTO);
        foerderbereichMapper.update(foerderbereich, foundFoerderbereich);
        log.debug("Update Foerderbereich {}", foundFoerderbereich);
        final Foerderbereich saved = foerderbereichRepository.update(foundFoerderbereich);
        return foerderbereichMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteFoerderbereich(final BigDecimal foerderbereichId) {
        log.debug("Delete Foerderbereich with ID {}", foerderbereichId);
        ServiceUtils.getEntityOrThrowNotFoundException(foerderbereichId, foerderbereichRepository, Foerderbereich.class);
        foerderbereichRepository.deleteById(foerderbereichId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByFoerderbereich(final BigDecimal bereich) {
        ServiceUtils.checkExistsOrThrowNotFoundException(bereich, foerderbereichRepository, Foerderbereich.class);
    }

}
