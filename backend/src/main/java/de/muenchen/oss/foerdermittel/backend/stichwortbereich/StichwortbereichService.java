package de.muenchen.oss.foerdermittel.backend.stichwortbereich;

import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichMapper;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto.StichwortbereichUpdateDTO;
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
public class StichwortbereichService {

    private final StichwortbereichRepository stichwortbereichRepository;
    private final StichwortbereichMapper stichwortbereichMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<StichwortbereichFormContextDTO> getStichwortbereichFormContextDTOs() {
        return stichwortbereichMapper.toFormContext(stichwortbereichRepository.findAllByOrderByBereichAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Stichwortbereich> getStichwortbereiche(final Pageable pageable) {
        log.info("Get all Stichwortbereiche with Pageable {}", pageable);
        return stichwortbereichRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public StichwortbereichFormContext getStichwortbereichFormContext() {
        log.info("Get Stichwortbereich form context");
        return new StichwortbereichFormContext(stichwortbereichRepository.findAllStichwortbereiche());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StichwortbereichResponseDTO createStichwortbereich(final StichwortbereichCreateDTO stichwortbereichCreateDTO) {
        final Stichwortbereich stichwortbereich = stichwortbereichMapper.toEntity(stichwortbereichCreateDTO);
        log.debug("Create Stichwortbereich {}", stichwortbereich);
        final Stichwortbereich saved = stichwortbereichRepository.insert(stichwortbereich);
        return stichwortbereichMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StichwortbereichResponseDTO updateStichwortbereich(final StichwortbereichUpdateDTO stichwortbereichUpdateDTO, final String bereich) {
        final Stichwortbereich foundStichwortbereich = ServiceUtils.getEntityOrThrowNotFoundException(bereich, stichwortbereichRepository,
                Stichwortbereich.class);
        final Stichwortbereich stichwortbereich = stichwortbereichMapper.toEntity(stichwortbereichUpdateDTO);
        stichwortbereichMapper.update(stichwortbereich, foundStichwortbereich);
        log.debug("Update Stichwortbereich {}", foundStichwortbereich);
        final Stichwortbereich saved = stichwortbereichRepository.update(foundStichwortbereich);
        return stichwortbereichMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteStichwortbereich(final String bereich) {
        log.debug("Delete Stichwortbereich with ID {}", bereich);
        ServiceUtils.getEntityOrThrowNotFoundException(bereich, stichwortbereichRepository, Stichwortbereich.class);
        stichwortbereichRepository.deleteById(bereich);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByBereich(final String bereich) {
        ServiceUtils.checkExistsOrThrowNotFoundException(bereich, stichwortbereichRepository, Stichwortbereich.class);
    }
}
