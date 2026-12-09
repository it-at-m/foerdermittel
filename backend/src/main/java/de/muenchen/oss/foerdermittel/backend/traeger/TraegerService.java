package de.muenchen.oss.foerdermittel.backend.traeger;

import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerCreateDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerMapper;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerResponseDTO;
import de.muenchen.oss.foerdermittel.backend.traeger.dto.TraegerUpdateDTO;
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
public class TraegerService {

    private final TraegerRepository traegerRepository;
    private final TraegerMapper traegerMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Traeger> getTraeger(final Pageable pageable) {
        log.info("Get Traeger with Pageable {}", pageable);
        return traegerRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public TraegerFormContext getTraegerFormContext() {
        log.info("Get Traeger form context");
        return new TraegerFormContext(traegerRepository.findAllKurzformen());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public TraegerResponseDTO createTraeger(final TraegerCreateDTO traegerCreateDTO) {
        final Traeger traeger = traegerMapper.toEntity(traegerCreateDTO);
        log.debug("Create Traeger {}", traeger);
        final Traeger saved = traegerRepository.insert(traeger);
        return traegerMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public TraegerResponseDTO updateTraeger(final TraegerUpdateDTO traegerUpdateDTO, final BigDecimal traegerId) {
        final Traeger foundTraeger = ServiceUtils.getEntityOrThrowNotFoundException(
                traegerId, traegerRepository, Traeger.class);
        final Traeger traeger = traegerMapper.toEntity(traegerUpdateDTO);
        traegerMapper.update(traeger, foundTraeger);
        log.debug("Update Traeger {}", foundTraeger);
        final Traeger saved = traegerRepository.update(foundTraeger);
        return traegerMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteTraeger(final BigDecimal traegerId) {
        log.debug("Delete Traeger with ID {}", traegerId);
        ServiceUtils.getEntityOrThrowNotFoundException(traegerId, traegerRepository, Traeger.class);
        traegerRepository.deleteById(traegerId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<TraegerFormContextDTO> getTraegerFormContextDTOs() {
        return traegerMapper.toFormContext(traegerRepository.findAllByOrderByKurzformAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByTraeger(final BigDecimal traeger) {
        ServiceUtils.checkExistsOrThrowNotFoundException(traeger, traegerRepository, Traeger.class);
    }

}
