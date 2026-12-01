package de.muenchen.oss.foerdermittel.backend.archiv;

import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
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
public class ArchivService {

    private final ArchivRepository archivRepository;
    private final ProjektService projektService;
    private final ArchivMapper archivMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Archiv> getArchive(final Pageable pageable) {
        log.info("Get Archive with Pageable {}", pageable);
        return archivRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public ArchivFormContext getArchivFormContext() {
        log.info("Get Archiv form context");

        return new ArchivFormContext(
                archivRepository.findAllWithProjekt(),
                projektService.getProjektFormContextDTOs());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public Archiv createArchiv(final Archiv archiv, final String projnr) {
        final Projekt projekt = projektService.getProjekt(projnr);
        archiv.setProjekt(projekt);

        log.debug("Create Archiv {}", archiv);
        return archivRepository.insert(archiv);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public Archiv updateArchiv(final Archiv archiv, final Long archivId) {
        final Archiv foundArchiv = ServiceUtils.getEntityOrThrowNotFoundException(archivId, archivRepository, Archiv.class);

        archivMapper.update(archiv, foundArchiv);

        log.debug("Update Archiv {}", foundArchiv);
        return archivRepository.update(foundArchiv);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteArchiv(final Long archivID) {
        log.debug("Delete Archiv with ID {}", archivID);
        final Archiv archiv = ServiceUtils.getEntityOrThrowNotFoundException(archivID, archivRepository, Archiv.class);
        archivRepository.delete(archiv);
    }

}
