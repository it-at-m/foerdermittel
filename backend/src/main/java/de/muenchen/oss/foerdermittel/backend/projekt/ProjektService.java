package de.muenchen.oss.foerdermittel.backend.projekt;

import de.muenchen.oss.foerdermittel.backend.bauleitung.BauleitungService;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.BauprogrammService;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.FoerderbereichService;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.KrankenhausService;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.KurzbezeichnungService;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektCreateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektKrisofpFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektResponseDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.SiedlungsgebietService;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.StadtbezirkService;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.UnterabschnittService;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class ProjektService {

    private final ProjektRepository projektRepository;
    private final ProjektMapper projektMapper;
    private final FoerderbereichService foerderbereichService;
    private final StadtbezirkService stadtbezirkService;
    private final UnterabschnittService unterabschnittService;
    private final KurzbezeichnungService kurzbezeichnungService;
    private final BauprogrammService bauprogrammService;
    private final SiedlungsgebietService siedlungsgebietService;
    private final KrankenhausService krankenhausService;
    private final BauleitungService bauleitungService;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Projekt getProjekt(final String projekt) {
        log.info("Get Projekt {}", projekt);
        return ServiceUtils.getEntityOrThrowNotFoundException(projekt, projektRepository, Projekt.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Projekt> getProjekte(
            final ProjektFilter filter,
            final Pageable pageable) {
        return projektRepository.findAll(
                ProjektSpecifications.filter(filter),
                pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public ProjektFormContext getProjektFormContext() {
        log.info("Get Projekt form context");

        return new ProjektFormContext(
                projektMapper.toFormContext(projektRepository.findAll()),
                foerderbereichService.getFoerderbereichFormContextDTOs(),
                stadtbezirkService.getStadtbezirkFormContextDTOs(),
                unterabschnittService.getUnterabschnittFormContextDTOs(),
                kurzbezeichnungService.getKurzbezeichnungFormContextDTOs(),
                bauprogrammService.getBauprogrammFormContextDTOs(),
                siedlungsgebietService.getSiedlungsgebietFormContextDTOs(),
                krankenhausService.getKrankenhausFormContextDTOs(),
                bauleitungService.getBauleitungFormContextDTOs());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public ProjektResponseDTO createProjekt(final ProjektCreateDTO projektCreateDTO) {
        final Projekt projekt = projektMapper.toEntity(projektCreateDTO);
        final String projnr = buildProjnr(projektCreateDTO);

        if (projektRepository.existsById(projnr)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ein Projekt mit der Projektnummer " + projnr + " existiert bereits.");
        }

        projekt.setProjnr(projnr);

        log.debug("Create Projekt {}", projekt);

        final Projekt saved = projektRepository.insert(projekt, true);
        return projektMapper.toDTO(saved);
    }

    private String buildProjnr(final ProjektCreateDTO projektCreateDTO) {
        return projektCreateDTO.uasUa()
                + "%02d".formatted(projektCreateDTO.jahr())
                + projektCreateDTO.lfdnr1()
                + "%02d".formatted(projektCreateDTO.lfdnr2());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public ProjektResponseDTO updateProjekt(final ProjektUpdateDTO projektUpdateDTO, final String projektId) {
        final Projekt foundProjekt = ServiceUtils.getEntityOrThrowNotFoundException(
                projektId, projektRepository, Projekt.class);
        final Projekt projekt = projektMapper.toEntity(projektUpdateDTO);
        projektMapper.update(projekt, foundProjekt);
        log.debug("Update Projekt {}", foundProjekt);
        final Projekt saved = projektRepository.update(foundProjekt, true); // Immediate flushing required to return populated auditable fields
        return projektMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteProjekt(final String projektId) {
        log.debug("Delete Projekt with ID {}", projektId);
        ServiceUtils.getEntityOrThrowNotFoundException(projektId, projektRepository, Projekt.class);
        projektRepository.deleteById(projektId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ProjektFormContextDTO> getProjektFormContextDTOs() {
        return projektMapper.toFormContext(projektRepository.findAll());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ProjektBasicFormContextDTO> getProjektBasicFormContextDTOs() {
        return projektMapper.toBasicFormContext(projektRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ProjektKrisofpFormContextDTO> getProjektKrisofpFormContextDTOs() {
        return projektMapper.toKrisofpFormContext(projektRepository.findAllKrisofp());
    }

}
