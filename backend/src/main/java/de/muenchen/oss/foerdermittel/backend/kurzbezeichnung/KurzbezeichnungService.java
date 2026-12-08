package de.muenchen.oss.foerdermittel.backend.kurzbezeichnung;

import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungMapper;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto.KurzbezeichnungUpdateDTO;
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
public class KurzbezeichnungService {

    private final KurzbezeichnungRepository kurzbezeichnungRepository;
    private final KurzbezeichnungMapper kurzbezeichnungMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Kurzbezeichnung getKurzbezeichnung(final String kurzbez) {
        log.info("Get Kurzbezeichnung with kurzbez {}", kurzbez);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                kurzbez, kurzbezeichnungRepository, Kurzbezeichnung.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Kurzbezeichnung> getKurzbezeichnungen(final Pageable pageable) {
        log.info("Get Kurzbezeichnungen with Pageable {}", pageable);
        return kurzbezeichnungRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public KurzbezeichnungFormContext getKurzbezeichnungFormContext() {
        log.info("Get Kurzbezeichnung form context");
        return new KurzbezeichnungFormContext(kurzbezeichnungRepository.findAllKurzbezeichnungen());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public KurzbezeichnungResponseDTO createKurzbezeichnung(final KurzbezeichnungCreateDTO kurzbezeichnungCreateDTO) {
        final Kurzbezeichnung kurzbezeichnung = kurzbezeichnungMapper.toEntity(kurzbezeichnungCreateDTO);
        log.debug("Create Kurzbezeichnung {}", kurzbezeichnung);
        final Kurzbezeichnung saved = kurzbezeichnungRepository.insert(kurzbezeichnung);
        return kurzbezeichnungMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public KurzbezeichnungResponseDTO updateKurzbezeichnung(final KurzbezeichnungUpdateDTO kurzbezeichnungUpdateDTO, final String kurzBez) {
        final Kurzbezeichnung foundKurzbezeichnung = ServiceUtils.getEntityOrThrowNotFoundException(kurzBez, kurzbezeichnungRepository, Kurzbezeichnung.class);
        final Kurzbezeichnung kurzbezeichnung = kurzbezeichnungMapper.toEntity(kurzbezeichnungUpdateDTO);
        kurzbezeichnungMapper.update(kurzbezeichnung, foundKurzbezeichnung);
        log.debug("Update Kurzbezeichnung {}", foundKurzbezeichnung);
        final Kurzbezeichnung saved = kurzbezeichnungRepository.update(foundKurzbezeichnung);
        return kurzbezeichnungMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteKurzbezeichnung(final String kurzBez) {
        log.debug("Delete Kurzbezeichnung with ID {}", kurzBez);
        ServiceUtils.getEntityOrThrowNotFoundException(kurzBez, kurzbezeichnungRepository, Kurzbezeichnung.class);
        kurzbezeichnungRepository.deleteById(kurzBez);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<KurzbezeichnungFormContextDTO> getKurzbezeichnungFormContextDTOs() {
        return kurzbezeichnungMapper.toFormContext(kurzbezeichnungRepository.findAllByOrderByKurzbezAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByKurzbezeichnung(final String kurzId) {
        ServiceUtils.checkExistsOrThrowNotFoundException(kurzId, kurzbezeichnungRepository, Kurzbezeichnung.class);
    }

}
