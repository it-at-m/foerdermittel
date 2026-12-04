package de.muenchen.oss.foerdermittel.backend.krankenhaus;

import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausCreateDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausMapper;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausResponseDTO;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.dto.KrankenhausUpdateDTO;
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
public class KrankenhausService {

    private final KrankenhausRepository krankenhausRepository;
    private final KrankenhausMapper krankenhausMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Krankenhaus getKrankenhaus(final String krhname) {
        log.info("Get Krankenhaus with krhname {}", krhname);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                krhname, krankenhausRepository, Krankenhaus.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Krankenhaus> getKrankenhaeuser(final Pageable pageable) {
        log.info("Get Krankenhaeuser with Pageable {}", pageable);
        return krankenhausRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public KrankenhausFormContext getKrankenhausFormContext() {
        log.info("Get Krankenhaus form context");
        return new KrankenhausFormContext(krankenhausRepository.findAllKrhNamen());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public KrankenhausResponseDTO createKrankenhaus(final KrankenhausCreateDTO krankenhausCreateDTO) {
        final Krankenhaus krankenhaus = krankenhausMapper.toEntity(krankenhausCreateDTO);
        log.debug("Create Krankenhaus {}", krankenhaus);
        final Krankenhaus saved = krankenhausRepository.insert(krankenhaus);
        return krankenhausMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public KrankenhausResponseDTO updateKrankenhaus(final KrankenhausUpdateDTO krankenhausUpdateDTO, final String krhName) {
        final Krankenhaus foundKrankenhaus = ServiceUtils.getEntityOrThrowNotFoundException(krhName, krankenhausRepository, Krankenhaus.class);
        final Krankenhaus krankenhaus = krankenhausMapper.toEntity(krankenhausUpdateDTO);
        krankenhausMapper.update(krankenhaus, foundKrankenhaus);
        log.debug("Update Krankenhaus {}", foundKrankenhaus);
        final Krankenhaus saved = krankenhausRepository.update(foundKrankenhaus);
        return krankenhausMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteKrankenhaus(final String krhName) {
        log.debug("Delete Krankenhaus with ID {}", krhName);
        ServiceUtils.getEntityOrThrowNotFoundException(krhName, krankenhausRepository, Krankenhaus.class);
        krankenhausRepository.deleteById(krhName);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<KrankenhausFormContextDTO> getKrankenhausFormContextDTOs() {
        return krankenhausMapper.toFormContext(krankenhausRepository.findAllByOrderByKrhnameAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByKrankenhaus(final String bereich) {
        ServiceUtils.checkExistsOrThrowNotFoundException(bereich, krankenhausRepository, Krankenhaus.class);
    }
}
