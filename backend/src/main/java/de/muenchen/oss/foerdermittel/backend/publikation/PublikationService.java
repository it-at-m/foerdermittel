package de.muenchen.oss.foerdermittel.backend.publikation;

import de.muenchen.oss.foerdermittel.backend.publikation.dto.PublikationCreateDTO;
import de.muenchen.oss.foerdermittel.backend.publikation.dto.PublikationFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.publikation.dto.PublikationMapper;
import de.muenchen.oss.foerdermittel.backend.publikation.dto.PublikationResponseDTO;
import de.muenchen.oss.foerdermittel.backend.publikation.dto.PublikationUpdateDTO;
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
public class PublikationService {

    private final PublikationRepository publikationRepository;
    private final PublikationMapper publikationMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<PublikationFormContextDTO> getPublikationFormContextDTOs() {
        return publikationMapper.toFormContext(publikationRepository.findAllByOrderByKurzformAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Publikation> getPublikationen(final Pageable pageable) {
        log.info("Get Publikationen with Pageable {}", pageable);
        return publikationRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public PublikationFormContext getPublikationFormContext() {
        log.info("Get Publikation form context");
        return new PublikationFormContext(publikationRepository.findAllKurzformen());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public PublikationResponseDTO createPublikation(final PublikationCreateDTO publikationCreateDTO) {
        final Publikation publikation = publikationMapper.toEntity(publikationCreateDTO);
        log.debug("Create Publikation {}", publikation);
        final Publikation saved = publikationRepository.insert(publikation);
        return publikationMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public PublikationResponseDTO updatePublikation(final PublikationUpdateDTO publikationUpdateDTO, final String kurzform) {
        final Publikation foundPublikation = ServiceUtils.getEntityOrThrowNotFoundException(kurzform, publikationRepository, Publikation.class);
        final Publikation publikation = publikationMapper.toEntity(publikationUpdateDTO);
        publikationMapper.update(publikation, foundPublikation);
        log.debug("Update Publikation {}", foundPublikation);
        final Publikation saved = publikationRepository.update(foundPublikation);
        return publikationMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deletePublikation(final String kurzform) {
        log.debug("Delete Publikation with ID {}", kurzform);
        ServiceUtils.getEntityOrThrowNotFoundException(kurzform, publikationRepository, Publikation.class);
        publikationRepository.deleteById(kurzform);
    }
}
