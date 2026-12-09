package de.muenchen.oss.foerdermittel.backend.referat;

import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatCreateDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatMapper;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatResponseDTO;
import de.muenchen.oss.foerdermittel.backend.referat.dto.ReferatUpdateDTO;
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
public class ReferatService {

    private final ReferatRepository referatRepository;
    private final ReferatMapper referatMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Referat> getReferate(final Pageable pageable) {
        log.info("Get Referate with Pageable {}", pageable);
        return referatRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public ReferatFormContext getReferatFormContext() {
        log.info("Get Referat form context");
        return new ReferatFormContext(referatRepository.findAllRefNr());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public ReferatResponseDTO createReferat(final ReferatCreateDTO referatCreateDTO) {
        final Referat referat = referatMapper.toEntity(referatCreateDTO);
        log.debug("Create Referat {}", referat);
        final Referat saved = referatRepository.insert(referat);
        return referatMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public ReferatResponseDTO updateReferat(final ReferatUpdateDTO referatUpdateDTO, final BigDecimal referatId) {
        final Referat foundReferat = ServiceUtils.getEntityOrThrowNotFoundException(referatId, referatRepository, Referat.class);
        final Referat referat = referatMapper.toEntity(referatUpdateDTO);
        referatMapper.update(referat, foundReferat);
        log.debug("Update Referat {}", foundReferat);
        final Referat saved = referatRepository.update(foundReferat);
        return referatMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteReferat(final BigDecimal referatId) {
        log.debug("Delete Referat with ID {}", referatId);
        ServiceUtils.getEntityOrThrowNotFoundException(referatId, referatRepository, Referat.class);
        referatRepository.deleteById(referatId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReferatFormContextDTO> getReferatFormContextDTOs() {
        return referatMapper.toFormContext(referatRepository.findAllByOrderByRefnrAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByReferat(final BigDecimal refId) {
        ServiceUtils.checkExistsOrThrowNotFoundException(refId, referatRepository, Referat.class);
    }

}
