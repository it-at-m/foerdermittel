
package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.configuration.OpenAPIDocumentationConfiguration;
import de.muenchen.oss.foerdermittel.backend.util.ControllerUtils;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.RequestParam;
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

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<BewilligungResponseDTO> getBewilligungen(
            @ParameterObject @PageableDefault(sort = Bewilligung_.ID) final Pageable pageable) {

        return bewilligungService.getBewilligungen(pageable);
    }

    @GetMapping("/form-context")
    @ResponseStatus(HttpStatus.OK)
    public BewilligungFormContext getBewilligungFormContext(
            @RequestParam(required = false) final Long antId) {

        return bewilligungService.getBewilligungFormContext(antId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BewilligungResponseDTO createBewilligung(
            @Valid @RequestBody final BewilligungCreateDTO bewilligungCreateDTO) {

        return bewilligungService.createBewilligung(bewilligungCreateDTO);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public BewilligungResponseDTO updateBewilligung(
            @Valid @RequestBody final BewilligungUpdateDTO bewilligungUpdateDTO,
            @PathVariable("id") final String bewilligungID) {

        return bewilligungService.updateBewilligung(
                bewilligungUpdateDTO,
                ControllerUtils.convertStringToLong(bewilligungID));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteBewilligung(@PathVariable("id") final String bewilligungID) {

        bewilligungService.deleteBewilligung(
                ControllerUtils.convertStringToLong(bewilligungID));
    }
}
