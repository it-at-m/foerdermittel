package de.muenchen.oss.foerdermittel.backend.istkosten;

import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenCreateDTO;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenMapper;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenResponseDTO;
import de.muenchen.oss.foerdermittel.backend.istkosten.dto.IstkostenUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import java.util.stream.Collectors;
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
public class IstkostenService {

    private final IstkostenRepository istkostenRepository;
    private final ProjektService projektService;
    private final IstkostenMapper istkostenMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Istkosten> getIstkostenEintraege(final Pageable pageable) {
        log.info("Get Istkosteneintrag with Pageable {}", pageable);
        return istkostenRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public IstkostenFormContext getIstkostenFormContext() {
        log.info("Get Istkosten form context");

        return new IstkostenFormContext(
                istkostenRepository.findAllIstkostenIds().stream()
                        .map(IstkostenPrimaryKey::toString)
                        .collect(Collectors.toList()),
                projektService.getProjektFormContextDTOs());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public IstkostenResponseDTO createIstkosten(final IstkostenCreateDTO istkostenCreateDTO) {
        final Istkosten istkosten = istkostenMapper.toEntity(istkostenCreateDTO);
        log.debug("Create Istkosteneintrag {}", istkosten);
        final Istkosten saved = istkostenRepository.insert(istkosten);
        return istkostenMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public IstkostenResponseDTO updateIstkosten(final IstkostenUpdateDTO istkostenUpdateDTO, final IstkostenPrimaryKey istkostenId) {
        final Istkosten foundIstkosten = ServiceUtils.getEntityOrThrowNotFoundException(istkostenId, istkostenRepository, Istkosten.class);
        final Istkosten istkosten = istkostenMapper.toEntity(istkostenUpdateDTO);
        istkostenMapper.update(istkosten, foundIstkosten);
        log.debug("Update Istkosteneintrag {}", foundIstkosten);
        final Istkosten saved = istkostenRepository.update(foundIstkosten);
        return istkostenMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteIstkosten(final IstkostenPrimaryKey istkostenID) {
        log.debug("Delete Istkosten with ID {}", istkostenID);
        final Istkosten istkosten = ServiceUtils.getEntityOrThrowNotFoundException(istkostenID, istkostenRepository, Istkosten.class);
        istkostenRepository.delete(istkosten);
    }

}
