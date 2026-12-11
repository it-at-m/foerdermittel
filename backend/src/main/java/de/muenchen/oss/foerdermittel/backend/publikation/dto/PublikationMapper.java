package de.muenchen.oss.foerdermittel.backend.publikation.dto;

import de.muenchen.oss.foerdermittel.backend.publikation.Publikation;
import de.muenchen.oss.foerdermittel.backend.publikation.Publikation_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class PublikationMapper {

    @Mapping(source = Publikation_.KURZFORM, target = "id")
    @Mapping(source = Publikation_.KURZFORM, target = "kurzform")
    public abstract PublikationResponseDTO toDTO(Publikation publikation);

    public abstract Publikation toEntity(PublikationCreateDTO publikationCreateDTO);

    @Mapping(target = Publikation_.KURZFORM, ignore = true)
    public abstract Publikation toEntity(PublikationUpdateDTO publikationUpdateDTO);

    @Mapping(target = Publikation_.KURZFORM, ignore = true)
    public abstract void update(Publikation source, @MappingTarget Publikation target);

    public abstract List<PublikationFormContextDTO> toFormContext(List<Publikation> publikationList);

}
