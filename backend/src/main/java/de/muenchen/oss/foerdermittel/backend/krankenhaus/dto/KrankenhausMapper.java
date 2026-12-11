package de.muenchen.oss.foerdermittel.backend.krankenhaus.dto;

import de.muenchen.oss.foerdermittel.backend.krankenhaus.Krankenhaus;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.Krankenhaus_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class KrankenhausMapper {

    @Mapping(source = Krankenhaus_.KRHNAME, target = "id")
    @Mapping(source = Krankenhaus_.KRHNAME, target = "krhname")
    public abstract KrankenhausResponseDTO toDTO(Krankenhaus krankenhaus);

    public abstract Krankenhaus toEntity(KrankenhausCreateDTO krankenhausCreateDTO);

    @Mapping(target = Krankenhaus_.KRHNAME, ignore = true)
    public abstract Krankenhaus toEntity(KrankenhausUpdateDTO krankenhausUpdateDTO);

    @Mapping(target = Krankenhaus_.KRHNAME, ignore = true)
    public abstract void update(Krankenhaus source, @MappingTarget Krankenhaus target);

    public abstract List<KrankenhausFormContextDTO> toFormContext(List<Krankenhaus> krankenhausList);

}
