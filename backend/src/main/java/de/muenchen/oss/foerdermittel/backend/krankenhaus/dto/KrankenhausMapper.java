package de.muenchen.oss.foerdermittel.backend.krankenhaus.dto;

import de.muenchen.oss.foerdermittel.backend.krankenhaus.Krankenhaus;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class KrankenhausMapper {

    @Mapping(source = "krhname", target = "id")
    @Mapping(source = "krhname", target = "krhname")
    public abstract KrankenhausResponseDTO toDTO(Krankenhaus krankenhaus);

    public abstract Krankenhaus toEntity(KrankenhausCreateDTO krankenhausCreateDTO);

    @Mapping(target = "krhname", ignore = true)
    public abstract Krankenhaus toEntity(KrankenhausUpdateDTO krankenhausUpdateDTO);

    public abstract KrankenhausFormContextDTO toFormContext(Krankenhaus krankenhaus);

    public abstract List<KrankenhausFormContextDTO> toFormContext(List<Krankenhaus> krankenhausList);

}
