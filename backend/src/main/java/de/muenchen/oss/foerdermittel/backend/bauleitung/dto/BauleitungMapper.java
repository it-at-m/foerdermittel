package de.muenchen.oss.foerdermittel.backend.bauleitung.dto;

import de.muenchen.oss.foerdermittel.backend.bauleitung.Bauleitung;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class BauleitungMapper {

    @Mapping(source = "bauleitung", target = "id")
    @Mapping(source = "bauleitung", target = "bauleitung")
    public abstract BauleitungResponseDTO toDTO(Bauleitung bauleitung);

    public abstract Bauleitung toEntity(BauleitungCreateDTO bauleitungCreateDTO);

    @Mapping(target = "bauleitung", ignore = true)
    public abstract Bauleitung toEntity(BauleitungUpdateDTO bauleitungUpdateDTO);

    @Mapping(target = "bauleitung", ignore = true)
    public abstract void update(Bauleitung source, @MappingTarget Bauleitung target);

}
