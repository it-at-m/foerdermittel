package de.muenchen.oss.foerdermittel.backend.bauleitung;

import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungMapper;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungUpdateDTO;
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
public class BauleitungService {

    private final BauleitungRepository bauleitungRepository;
    private final BauleitungMapper bauleitungMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Bauleitung> getBauleitungen(final Pageable pageable) {
        log.info("Get Bauleitungen with Pageable {}", pageable);
        return bauleitungRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public BauleitungFormContext getBauleitungFormContext() {
        log.info("Get Bauleitung form context");
        return new BauleitungFormContext(bauleitungRepository.findAllBauleitungen());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BauleitungResponseDTO createBauleitung(final BauleitungCreateDTO bauleitungCreateDTO) {
        final Bauleitung bauleitung = bauleitungMapper.toEntity(bauleitungCreateDTO);
        log.debug("Create Bauleitung {}", bauleitung);
        final Bauleitung saved = bauleitungRepository.insert(bauleitung);
        return bauleitungMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BauleitungResponseDTO updateBauleitung(final BauleitungUpdateDTO bauleitungUpdateDTO, final String bauleitungId) {
        final Bauleitung foundBauleitung = ServiceUtils.getEntityOrThrowNotFoundException(bauleitungId, bauleitungRepository, Bauleitung.class);
        final Bauleitung bauleitung = bauleitungMapper.toEntity(bauleitungUpdateDTO);
        bauleitungMapper.update(bauleitung, foundBauleitung);
        log.debug("Update Bauleitung {}", foundBauleitung);
        final Bauleitung saved = bauleitungRepository.update(foundBauleitung);
        return bauleitungMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteBauleitung(final String bauleitungId) {
        log.debug("Delete Bauleitung with ID {}", bauleitungId);
        ServiceUtils.getEntityOrThrowNotFoundException(bauleitungId, bauleitungRepository, Bauleitung.class);
        bauleitungRepository.deleteById(bauleitungId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<BauleitungFormContextDTO> getBauleitungFormContextDTOs() {
        return bauleitungMapper.toFormContext(bauleitungRepository.findAllByOrderByBauleitungAsc());
    }

}
