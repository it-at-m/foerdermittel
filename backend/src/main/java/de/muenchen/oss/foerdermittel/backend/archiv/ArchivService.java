package de.muenchen.oss.foerdermittel.backend.archiv;

import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivCreateDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivMapper;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivResponseDTO;
import de.muenchen.oss.foerdermittel.backend.archiv.dto.ArchivUpdateDTO;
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
    public ArchivResponseDTO createArchiv(final ArchivCreateDTO archivCreateDTO) {
        final Archiv archiv = archivMapper.toEntity(archivCreateDTO);
        log.debug("Create Archiv {}", archiv);
        final Archiv saved = archivRepository.insert(archiv);
        return archivMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public ArchivResponseDTO updateArchiv(final ArchivUpdateDTO archivUpdateDTO, final Long archivId) {
        final Archiv foundArchiv = ServiceUtils.getEntityOrThrowNotFoundException(archivId, archivRepository, Archiv.class);
        final Archiv archiv = archivMapper.toEntity(archivUpdateDTO);
        archivMapper.update(archiv, foundArchiv);
        log.debug("Update Archiv {}", foundArchiv);
        final Archiv saved = archivRepository.update(foundArchiv);
        return archivMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteArchiv(final Long archivID) {
        log.debug("Delete Archiv with ID {}", archivID);
        final Archiv archiv = ServiceUtils.getEntityOrThrowNotFoundException(archivID, archivRepository, Archiv.class);
        archivRepository.delete(archiv);
    }

}
