package de.muenchen.oss.foerdermittel.backend.projekt;

import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektCreateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ProjektUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAnnahmeAnordnungSapFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungAntragFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungArchivFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungBewilligungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportAuswertungVerwendungsnachweisFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportBewilligungAuszahlungProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.dto.ReportProjektuebersichtFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.projekt.tabs.allgemein.ProjektAllgemeinService;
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
public class ProjektService {

    private final ProjektRepository projektRepository;
    private final ProjektAllgemeinService projektAllgemeinService;
    private final ProjektMapper projektMapper;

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
        return projektAllgemeinService.getProjektFormContext();
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ProjektFormContextDTO> getProjektFormContextDTOs() {
        return projektAllgemeinService.getProjektFormContextDTOs();
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportProjektuebersichtFormContextDTO> getReportProjektuebersichtFormContextDTOs() {
        return projektMapper.toReportProjektuebersichtFormContext(projektRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public Projekt createProjekt(final ProjektCreateDTO projektCreateDTO) {
        log.debug("Create Projekt {}", projektCreateDTO);
        return projektRepository.insert(projektAllgemeinService.createProjekt(projektCreateDTO));
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public Projekt updateProjekt(final ProjektUpdateDTO projektUpdateDTO, final String ha) {
        final Projekt foundProjekt = ServiceUtils.getEntityOrThrowNotFoundException(
                ha, projektRepository, Projekt.class);

        projektAllgemeinService.updateProjekt(foundProjekt, projektUpdateDTO);

        log.debug("Update Projekt {}", foundProjekt);
        return projektRepository.update(foundProjekt);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteProjekt(final String ha) {
        log.debug("Delete Projekt with ID {}", ha);
        ServiceUtils.getEntityOrThrowNotFoundException(ha, projektRepository, Projekt.class);
        projektRepository.deleteById(ha);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAuswertungProjektFormContextDTO> getReportAuswertungProjektFormContextDTOs() {
        return projektMapper.toReportAuswertungProjektFormContext(projektRepository.findAllAuswertungProjekte());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportBewilligungAuszahlungProjektFormContextDTO> getReportBewilligungAuszahlungProjektFormContextDTOs() {
        return projektMapper.toReportBewilligungAuszahlungProjektFormContext(projektRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAnnahmeAnordnungSapFormContextDTO> getReportAnnahmeAnordnungSapFormContextDTOs() {
        return projektMapper.toReportAnnahmeAnordnungSapFormContext(projektRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAuswertungAntragFormContextDTO> getReportAuswertungAntragFormContextDTOs() {
        return projektMapper.toReportAuswertungAntragFormContext(projektRepository.findAllBasic());

    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAuswertungArchivFormContextDTO> getReportAuswertungArchivFormContextDTOs() {
        return projektMapper.toReportAuswertungArchivFormContext(projektRepository.findAllBasic());

    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAuswertungBewilligungFormContextDTO> getReportAuswertungBewilligungFormContextDTOs() {
        return projektMapper.toReportAuswertungBewilligungFormContext(projektRepository.findAllBasic());

    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ProjektBasicFormContextDTO> getProjektBasicFormContextDTOs() {
        return projektMapper.toBasicFormContext(projektRepository.findAllBasic());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<ReportAuswertungVerwendungsnachweisFormContextDTO> getReportAuswertungVerwendungsnachweisFormContextDTOs() {
        return projektMapper.toReportAuswertungVerwendungsnachweisFormContext(projektRepository.findAllBasic());

    }
}
