package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste;

import de.muenchen.oss.foerdermittel.backend.common.DeleteNotAllowedException;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteResponseDTO;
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
public class ListennameStadtbezirkslisteService {

    private final ListennameRepository listennameRepository;
    private final StadtbezirkslisteRepository stadtbezirkslisteRepository;
    private final ListennameStadtbezirkslisteMapper listennameStadtbezirkslisteMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Listenname> getListennamen(final Pageable pageable) {
        log.info("Get all Listennamen with Pageable {}", pageable);
        return listennameRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public StadtbezirkslisteFormContext getStadtbezirksListeFormContext() {
        log.info("Get Stadtbezirk form context");
        return new StadtbezirkslisteFormContext(listennameRepository.findAllKurzBezn());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StadtbezirkslisteResponseDTO createListenname(final ListennameCreateDTO listennameCreateDTO) {
        final Listenname listenname = listennameStadtbezirkslisteMapper.toEntity(listennameCreateDTO);
        listenname.getStadtbezirkslisten().forEach(assignment -> {
            assignment.setListenName(listenname);
            assignment.setId(new StadtbezirkslistePrimaryKey(
                    listenname.getKurzbez(),
                    assignment.getStadtbezirk().getStadtbezirk()));
        });
        log.debug("Create Listenname with ID {}", listenname.getKurzbez());
        final Listenname saved = listennameRepository.insert(listenname);
        return listennameStadtbezirkslisteMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public StadtbezirkslisteResponseDTO updateListenname(final ListennameUpdateDTO listennameUpdateDTO, final String kurzBez) {
        final Listenname foundListenname = ServiceUtils.getEntityOrThrowNotFoundException(
                kurzBez, listennameRepository, Listenname.class);
        final Listenname listenname = listennameStadtbezirkslisteMapper.toEntity(listennameUpdateDTO);
        listennameStadtbezirkslisteMapper.update(listenname, foundListenname);
        final Listenname saved = listennameRepository.update(foundListenname);
        return listennameStadtbezirkslisteMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteListenname(final String kurzBez) {
        if (stadtbezirkslisteRepository.existsByListenNameKurzbez(kurzBez)) {
            throw new DeleteNotAllowedException(
                    Listenname.class, Stadtbezirk.class);
        }
        final Listenname listenname = ServiceUtils.getEntityOrThrowNotFoundException(
                kurzBez,
                listennameRepository, Listenname.class);
        log.debug("Delete Listenname with ID {}", kurzBez);
        listennameRepository.delete(listenname);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ListennameStadtbezirkslisteFormContextDTO> getlistennameStadtbezirkslisteFormContextDTOs() {
        return listennameStadtbezirkslisteMapper.toFormContext(listennameRepository.findAllByOrderByKurzbezAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsByListenname(final String listenname) {
        ServiceUtils.checkExistsOrThrowNotFoundException(listenname, listennameRepository, Listenname.class);
    }

}
