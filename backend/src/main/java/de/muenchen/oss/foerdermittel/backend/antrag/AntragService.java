package de.muenchen.oss.foerdermittel.backend.antrag;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragCreateDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragMapper;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragResponseDTO;
import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Bewilligung;
import de.muenchen.oss.foerdermittel.backend.bewilligung.BewilligungRepository;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungAntragFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.common.ConflictException;
import de.muenchen.oss.foerdermittel.backend.common.DeleteNotAllowedException;
import de.muenchen.oss.foerdermittel.backend.projekt.ProjektService;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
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
public class AntragService {

    /// Antragstypen that may exist only once per Projekt.
    private static final Set<Antragstyp> UNIQUE_ANTRAGSTYPEN = Set.of(Antragstyp.E, Antragstyp.U);

    private final AntragRepository antragRepository;
    private final AntragMapper antragMapper;
    private final ProjektService projektService;
    private final BewilligungRepository bewilligungRepository;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Antrag getAntrag(final Long antrag) {
        log.info("Get Antrag {}", antrag);
        return ServiceUtils.getEntityOrThrowNotFoundException(antrag, antragRepository, Antrag.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Antrag> getAntraege(final Pageable pageable) {
        log.info("Get Antraege with Pageable: {}", pageable);
        return antragRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public AntragFormContext getAntragFormContext() {
        log.info("Get Antrag form context");

        // single query for all Projekte instead of one per Projekt
        final Map<String, Map<Antragstyp, Long>> uniqueAntraegeByProjnr = antragRepository.findUniqueAntraege(UNIQUE_ANTRAGSTYPEN).stream()
                .collect(Collectors.groupingBy(UniqueAntrag::getProjnr,
                        Collectors.toMap(UniqueAntrag::getAntragstyp, UniqueAntrag::getId, (first, duplicate) -> first)));

        return new AntragFormContext(projektService.getProjektFormContextDTOs().stream()
                .map(projekt -> {
                    final Map<Antragstyp, Long> uniqueAntraege = uniqueAntraegeByProjnr.getOrDefault(projekt.projnr(), Map.of());
                    return new AntragProjektFormContextDTO(
                            projekt.projnr(),
                            projekt.pname(),
                            projekt.pstrasse(),
                            projekt.fobFb(),
                            uniqueAntraege.get(Antragstyp.E),
                            uniqueAntraege.get(Antragstyp.U));
                })
                .toList());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public AntragResponseDTO createAntrag(final AntragCreateDTO antragCreateDTO) {
        final Antrag antrag = antragMapper.toEntity(antragCreateDTO);
        checkAntragstypUnique(antrag.getProjekt().getProjnr(), antrag.getAntragstyp(), null);
        log.debug("Create Antrag: {}", antrag);
        final Antrag saved = antragRepository.insert(antrag, true); // Immediate flushing required to return populated auditable fields
        return antragMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public AntragResponseDTO updateAntrag(final AntragUpdateDTO antragUpdateDTO, final Long antragID) {
        final Antrag foundAntrag = ServiceUtils.getEntityOrThrowNotFoundException(antragID, antragRepository, Antrag.class);
        final Antrag antrag = antragMapper.toEntity(antragUpdateDTO);
        checkAntragstypUnique(foundAntrag.getProjekt().getProjnr(), antrag.getAntragstyp(), antragID);
        antragMapper.update(antrag, foundAntrag);
        log.debug("Update Antrag: {}", foundAntrag);
        final Antrag saved = antragRepository.update(foundAntrag, true); // Immediate flushing required to return populated auditable fields
        return antragMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    public void deleteAntrag(final Long antragID) {
        log.debug("Delete Antrag: {}", antragID);
        final Antrag antrag = ServiceUtils.getEntityOrThrowNotFoundException(antragID, antragRepository, Antrag.class);

        if (bewilligungRepository.existsByAntragId(antragID)) {
            throw new DeleteNotAllowedException(Antrag.class, Bewilligung.class);
        }

        antragRepository.delete(antrag);
    }

    private void checkAntragstypUnique(final String projnr, final Antragstyp antragstyp, final Long antragID) {
        if (UNIQUE_ANTRAGSTYPEN.contains(antragstyp) && antragRepository.existsOtherAntrag(projnr, antragstyp, antragID)) {
            throw new ConflictException(String.format("Projekt %s already has an Antrag of type %s", projnr, antragstyp));
        }
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<BewilligungAntragFormContextDTO> getBewilligungAntragFormContextDTOs() {
        return antragRepository.findAll().stream()
                .map(antragMapper::toBewilligungAntragFormContextDTO)
                .toList();
    }

}
