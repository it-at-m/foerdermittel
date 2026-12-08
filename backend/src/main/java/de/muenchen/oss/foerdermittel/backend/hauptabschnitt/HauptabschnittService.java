package de.muenchen.oss.foerdermittel.backend.hauptabschnitt;

import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittCreateDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittMapper;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittResponseDTO;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto.HauptabschnittUpdateDTO;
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
public class HauptabschnittService {

    private final HauptabschnittRepository hauptabschnittRepository;
    private final HauptabschnittMapper hauptabschnittMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Hauptabschnitt getHauptabschnitt(final String ha) {
        log.info("Get Hauptabschnitt with ha {}", ha);
        return ServiceUtils.getEntityOrThrowNotFoundException(ha, hauptabschnittRepository, Hauptabschnitt.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<HauptabschnittFormContextDTO> getHauptabschnittFormContextDTOs() {
        return hauptabschnittMapper.toFormContext(hauptabschnittRepository.findAll());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Hauptabschnitt> getHauptabschnitte(final Pageable pageable) {
        log.info("Get Hauptabschnitte with Pageable {}", pageable);
        return hauptabschnittRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public HauptabschnittFormContext getHauptabschnittFormContext() {
        log.info("Get Hauptabschnitt form context");
        return new HauptabschnittFormContext(hauptabschnittRepository.findAllHas());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public HauptabschnittResponseDTO createHauptabschnitt(final HauptabschnittCreateDTO hauptabschnittCreateDTO) {
        final Hauptabschnitt hauptabschnitt = hauptabschnittMapper.toEntity(hauptabschnittCreateDTO);
        log.debug("Create Hauptabschnitt {}", hauptabschnitt);
        final Hauptabschnitt saved = hauptabschnittRepository.insert(hauptabschnitt);
        return hauptabschnittMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public HauptabschnittResponseDTO updateHauptabschnitt(final HauptabschnittUpdateDTO hauptabschnittUpdateDTO, final String ha) {
        final Hauptabschnitt foundHauptabschnitt = ServiceUtils.getEntityOrThrowNotFoundException(ha, hauptabschnittRepository, Hauptabschnitt.class);
        final Hauptabschnitt hauptabschnitt = hauptabschnittMapper.toEntity(hauptabschnittUpdateDTO);
        hauptabschnittMapper.update(hauptabschnitt, foundHauptabschnitt);
        log.debug("Update Hauptabschnitt {}", foundHauptabschnitt);
        final Hauptabschnitt saved = hauptabschnittRepository.update(foundHauptabschnitt);
        return hauptabschnittMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteHauptabschnitt(final String ha) {
        log.debug("Delete Hauptabschnitt with ID {}", ha);
        ServiceUtils.getEntityOrThrowNotFoundException(ha, hauptabschnittRepository, Hauptabschnitt.class);
        hauptabschnittRepository.deleteById(ha);
    }
}
