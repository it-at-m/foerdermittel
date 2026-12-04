package de.muenchen.oss.foerdermittel.backend.benutzerhinweis;

import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisCreateDTO;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisMapper;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisResponseDTO;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class BenutzerhinweisService {

    private final BenutzerhinweisRepository benutzerhinweisRepository;
    private final BenutzerhinweisMapper benutzerhinweisMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Benutzerhinweis getBenutzerhinweis(final String viewId) {
        log.info("Get Benutzerhinweis with ID {}", viewId);
        return ServiceUtils.getEntityOrThrowNotFoundException(viewId, benutzerhinweisRepository, Benutzerhinweis.class);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BenutzerhinweisResponseDTO createBenutzerhinweis(final BenutzerhinweisCreateDTO benutzerhinweisCreateDTO) {
        final Benutzerhinweis benutzerhinweis = benutzerhinweisMapper.toEntity(benutzerhinweisCreateDTO);
        log.debug("Create Benutzerhinweis {}", benutzerhinweis);
        final Benutzerhinweis saved = benutzerhinweisRepository.insert(benutzerhinweis);
        return benutzerhinweisMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public BenutzerhinweisResponseDTO updateBenutzerhinweis(final BenutzerhinweisUpdateDTO benutzerhinweisUpdateDTO, final String viewId) {
        final Benutzerhinweis foundBenutzerhinweis = ServiceUtils.getEntityOrThrowNotFoundException(viewId, benutzerhinweisRepository, Benutzerhinweis.class);
        final Benutzerhinweis benutzerhinweis = benutzerhinweisMapper.toEntity(benutzerhinweisUpdateDTO);
        benutzerhinweisMapper.update(benutzerhinweis, foundBenutzerhinweis);
        log.debug("Update Benutzerhinweis {}", foundBenutzerhinweis);
        final Benutzerhinweis saved = benutzerhinweisRepository.update(foundBenutzerhinweis);
        return benutzerhinweisMapper.toDTO(saved);
    }

}
