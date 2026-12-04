package de.muenchen.oss.foerdermittel.backend.bauprogramm;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammMapper;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.dto.BauprogrammUpdateDTO;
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
public class BauprogrammService {

    private final BauprogrammRepository bauprogrammRepository;
    private final BauprogrammMapper bauprogrammMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Bauprogramm getBauprogramm(final BigDecimal bauprogramm) {
        log.info("Get Bauprogramm with bauprogramm {}", bauprogramm);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                bauprogramm, bauprogrammRepository, Bauprogramm.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Bauprogramm> getBauprogramme(final Pageable pageable) {
        log.info("Get Bauprogramme with Pageable {}", pageable);
        return bauprogrammRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public BauprogrammFormContext getBauprogrammFormContext() {
        log.info("Get Bauprogramm form context");
        return new BauprogrammFormContext(bauprogrammRepository.findAllBauprogramme());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BauprogrammResponseDTO createBauprogramm(final BauprogrammCreateDTO bauprogrammCreateDTO) {
        final Bauprogramm bauprogramm = bauprogrammMapper.toEntity(bauprogrammCreateDTO);
        log.debug("Create Bauprogramm {}", bauprogramm);
        final Bauprogramm saved = bauprogrammRepository.insert(bauprogramm);
        return bauprogrammMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BauprogrammResponseDTO updateBauprogramm(final BauprogrammUpdateDTO bauprogrammUpdateDTO, final BigDecimal bauprogrammId) {
        final Bauprogramm foundBauprogramm = ServiceUtils.getEntityOrThrowNotFoundException(bauprogrammId, bauprogrammRepository, Bauprogramm.class);
        final Bauprogramm bauprogramm = bauprogrammMapper.toEntity(bauprogrammUpdateDTO);
        bauprogrammMapper.update(bauprogramm, foundBauprogramm);
        log.debug("Update Bauprogramm {}", foundBauprogramm);
        final Bauprogramm saved = bauprogrammRepository.update(foundBauprogramm);
        return bauprogrammMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteBauprogramm(final BigDecimal bauprogrammId) {
        log.debug("Delete Bauprogramm with ID {}", bauprogrammId);
        ServiceUtils.getEntityOrThrowNotFoundException(bauprogrammId, bauprogrammRepository, Bauprogramm.class);
        bauprogrammRepository.deleteById(bauprogrammId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<BauprogrammFormContextDTO> getBauprogrammFormContextDTOs() {
        return bauprogrammMapper.toFormContext(bauprogrammRepository.findAllByOrderByBauprogrammAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByBauprogramm(final BigDecimal bauprogrammId) {
        ServiceUtils.checkExistsOrThrowNotFoundException(bauprogrammId, bauprogrammRepository, Bauprogramm.class);
    }

}
