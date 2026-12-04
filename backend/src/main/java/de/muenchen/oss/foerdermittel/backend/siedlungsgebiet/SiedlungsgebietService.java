package de.muenchen.oss.foerdermittel.backend.siedlungsgebiet;

import de.muenchen.oss.foerdermittel.backend.security.Authorities;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietCreateDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietMapper;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietResponseDTO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto.SiedlungsgebietUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.util.ServiceUtils;
import java.math.BigDecimal;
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
public class SiedlungsgebietService {

    private final SiedlungsgebietRepository siedlungsgebietRepository;
    private final SiedlungsgebietMapper siedlungsgebietMapper;

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Siedlungsgebiet getSiedlungsgebiet(final BigDecimal siedlungsgebiet) {
        log.info("Get Siedlungsgebiet with siedlungsgebiet {}", siedlungsgebiet);
        return ServiceUtils.getEntityOrThrowNotFoundException(
                siedlungsgebiet, siedlungsgebietRepository, Siedlungsgebiet.class);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public Page<Siedlungsgebiet> getSiedlungsgebiete(final Pageable pageable) {
        log.info("Get Siedlungsgebiete with Pageable {}", pageable);
        return siedlungsgebietRepository.findAll(pageable);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    @Transactional(readOnly = true)
    public SiedlungsgebietFormContext getSiedlungsgebietFormContext() {
        log.info("Get Siedlungsgebiet form context");
        return new SiedlungsgebietFormContext(siedlungsgebietRepository.findAllSiedlungsgebiete());
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public SiedlungsgebietResponseDTO createSiedlungsgebiet(final SiedlungsgebietCreateDTO siedlungsgebietCreateDTO) {
        final Siedlungsgebiet siedlungsgebiet = siedlungsgebietMapper.toEntity(siedlungsgebietCreateDTO);
        log.debug("Create Siedlungsgebiet {}", siedlungsgebiet);
        final Siedlungsgebiet saved = siedlungsgebietRepository.insert(siedlungsgebiet);
        return siedlungsgebietMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public SiedlungsgebietResponseDTO updateSiedlungsgebiet(final SiedlungsgebietUpdateDTO siedlungsgebietUpdateDTO, final BigDecimal siedlungsgebietId) {
        final Siedlungsgebiet foundSiedlungsgebiet = ServiceUtils.getEntityOrThrowNotFoundException(
                siedlungsgebietId, siedlungsgebietRepository, Siedlungsgebiet.class);
        final Siedlungsgebiet siedlungsgebiet = siedlungsgebietMapper.toEntity(siedlungsgebietUpdateDTO);
        siedlungsgebietMapper.update(siedlungsgebiet, foundSiedlungsgebiet);
        log.debug("Update Siedlungsgebiet {}", foundSiedlungsgebiet);
        final Siedlungsgebiet saved = siedlungsgebietRepository.update(foundSiedlungsgebiet);
        return siedlungsgebietMapper.toDTO(saved);
    }

    @PreAuthorize(Authorities.HAS_ROLE_ADMIN)
    public void deleteSiedlungsgebiet(final BigDecimal siedlungsgebietId) {
        log.debug("Delete Siedlungsgebiet with ID {}", siedlungsgebietId);
        ServiceUtils.getEntityOrThrowNotFoundException(siedlungsgebietId, siedlungsgebietRepository, Siedlungsgebiet.class);
        siedlungsgebietRepository.deleteById(siedlungsgebietId);
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public List<SiedlungsgebietFormContextDTO> getSiedlungsgebietFormContextDTOs() {
        return siedlungsgebietMapper.toFormContext(siedlungsgebietRepository.findAllByOrderBySiedlungsgebietAsc());
    }

    @PreAuthorize(Authorities.HAS_ANY_ROLE)
    @Transactional(readOnly = true)
    public void checkExistsBySiedlungsgebiet(final BigDecimal sgtId) {
        ServiceUtils.checkExistsOrThrowNotFoundException(sgtId, siedlungsgebietRepository, Siedlungsgebiet.class);
    }

}
