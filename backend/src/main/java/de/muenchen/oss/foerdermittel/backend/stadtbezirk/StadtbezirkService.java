package de.muenchen.oss.foerdermittel.backend.stadtbezirk;

import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto.StadtbezirkUpdateDTO;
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
public class StadtbezirkService {

    private final StadtbezirkRepository stadtbezirkRepository;
    private final StadtbezirkMapper stadtbezirkMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Stadtbezirk getStadtbezirk(final BigDecimal stadtbezirk) {
        log.info("Get Stadtbezirk with stadtbezirk {}", stadtbezirk);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                stadtbezirk, stadtbezirkRepository, Stadtbezirk.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Stadtbezirk> getStadtbezirke(final Pageable pageable) {
        log.info("Get Stadtbezirke with Pageable {}", pageable);
        return stadtbezirkRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<StadtbezirkFormContextDTO> getStadtbezirkFormContextDTOs() {
        return stadtbezirkMapper.toFormContext(stadtbezirkRepository.findAllByOrderByStadtbezirkAsc());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public StadtbezirkFormContext getStadtbezirkFormContext() {
        log.info("Get Stadtbezirk form context");
        return new StadtbezirkFormContext(stadtbezirkRepository.findAllStadtbezirke());

    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StadtbezirkResponseDTO createStadtbezirk(final StadtbezirkCreateDTO stadtbezirkCreateDTO) {
        final Stadtbezirk stadtbezirk = stadtbezirkMapper.toEntity(stadtbezirkCreateDTO);
        log.debug("Create Stadtbezirk {}", stadtbezirk);
        final Stadtbezirk saved = stadtbezirkRepository.insert(stadtbezirk);
        return stadtbezirkMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StadtbezirkResponseDTO updateStadtbezirk(final StadtbezirkUpdateDTO stadtbezirkUpdateDTO, final BigDecimal stadtbezirkId) {
        final Stadtbezirk foundStadtbezirk = ServiceUtils.getEntityOrThrowNotFoundException(
                stadtbezirkId, stadtbezirkRepository, Stadtbezirk.class);
        final Stadtbezirk stadtbezirk = stadtbezirkMapper.toEntity(stadtbezirkUpdateDTO);
        stadtbezirkMapper.update(stadtbezirk, foundStadtbezirk);
        log.debug("Update Stadtbezirk {}", foundStadtbezirk);
        final Stadtbezirk saved = stadtbezirkRepository.update(foundStadtbezirk);
        return stadtbezirkMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteStadtbezirk(final BigDecimal stadtbezirkId) {
        log.debug("Delete Stadtbezirk with ID {}", stadtbezirkId);
        ServiceUtils.getEntityOrThrowNotFoundException(stadtbezirkId, stadtbezirkRepository, Stadtbezirk.class);
        stadtbezirkRepository.deleteById(stadtbezirkId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByStadtbezirk(final BigDecimal bez) {
        ServiceUtils.checkExistsOrThrowNotFoundException(bez, stadtbezirkRepository, Stadtbezirk.class);
    }

}
