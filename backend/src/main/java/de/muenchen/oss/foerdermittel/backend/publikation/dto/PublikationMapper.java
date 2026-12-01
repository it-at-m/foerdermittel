package de.muenchen.oss.foerdermittel.backend.publikation.dto;

import de.muenchen.oss.foerdermittel.backend.publikation.Publikation;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class PublikationMapper {

    @Mapping(source = "kurzform", target = "id")
    @Mapping(source = "kurzform", target = "kurzform")
    public abstract PublikationResponseDTO toDTO(Publikation publikation);

    public abstract Publikation toEntity(PublikationCreateDTO publikationCreateDTO);

    @Mapping(target = "kurzform", ignore = true)
    public abstract Publikation toEntity(PublikationUpdateDTO publikationUpdateDTO);

    public abstract PublikationFormContextDTO toFormContext(Publikation publikation);

    public abstract List<PublikationFormContextDTO> toFormContext(List<Publikation> publikationList);

}
