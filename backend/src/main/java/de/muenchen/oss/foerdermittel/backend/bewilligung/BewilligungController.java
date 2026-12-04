
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungMapper;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.configuration.OpenAPIDocumentationConfiguration;
import de.muenchen.oss.foerdermittel.backend.util.ControllerUtils;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(
        value = "/bewilligungen",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@SecurityRequirement(
        name = OpenAPIDocumentationConfiguration.SECURITY_SCHEME_NAME
)
public class BewilligungController {

    private final BewilligungService bewilligungService;
    private final BewilligungMapper bewilligungMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<BewilligungResponseDTO> getBewilligung(
            @ParameterObject
            @PageableDefault(
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            final Pageable pageable) {

        final Page<Bewilligung> pageWithBewilligungen =
                bewilligungService.getBewilligungen(pageable);

        log.info(
                "Bewilligungen gefunden: {}, Seite: {}, Seitengröße: {}",
                pageWithBewilligungen.getTotalElements(),
                pageWithBewilligungen.getNumber(),
                pageWithBewilligungen.getSize()
        );

        final List<BewilligungResponseDTO> bewilligungResponseDTOList =
                pageWithBewilligungen.getContent().stream()
                        .map(bewilligungMapper::toDTO)
                        .toList();

        return new PageImpl<>(
                bewilligungResponseDTOList,
                pageWithBewilligungen.getPageable(),
                pageWithBewilligungen.getTotalElements()
        );
    }

    @GetMapping("/form-context")
    @ResponseStatus(HttpStatus.OK)
    public BewilligungFormContext getBewilligungFormContext() {
        return bewilligungService.getBewilligungFormContext();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BewilligungResponseDTO createBewilligung(
            @Valid @RequestBody final BewilligungCreateDTO bewilligungCreateDTO) {

        final Bewilligung bewilligung =
                bewilligungMapper.toEntity(bewilligungCreateDTO);

        return bewilligungMapper.toDTO(
                bewilligungService.createBewilligung(
                        bewilligung,
                        bewilligungCreateDTO.projnr(),
                        bewilligungCreateDTO.antId()
                )
        );
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public BewilligungResponseDTO updateBewilligung(
            @Valid @RequestBody final BewilligungUpdateDTO bewilligungUpdateDTO,
            @PathVariable("id") final String bewilligungID) {

        final Bewilligung bewilligung =
                bewilligungMapper.toEntity(bewilligungUpdateDTO);

        return bewilligungMapper.toDTO(
                bewilligungService.updateBewilligung(
                        bewilligung,
                        ControllerUtils.convertStringToLong(bewilligungID)
                )
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteBewilligung(
            @PathVariable("id") final String bewilligungID) {

        bewilligungService.deleteBewilligung(
                ControllerUtils.convertStringToLong(bewilligungID)
        );
    }
}
