package de.muenchen.oss.foerdermittel.backend.bauleitung.dto;

import de.muenchen.oss.foerdermittel.backend.bauleitung.Bauleitung;
import de.muenchen.oss.foerdermittel.backend.bauleitung.Bauleitung_;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class BauleitungMapper {

    @Mapping(source = Bauleitung_.BAULEITUNG, target = "id")
    @Mapping(source = Bauleitung_.BAULEITUNG, target = "bauleitung")
    public abstract BauleitungResponseDTO toDTO(Bauleitung bauleitung);

    public abstract Bauleitung toEntity(BauleitungCreateDTO bauleitungCreateDTO);

    @Mapping(target = Bauleitung_.BAULEITUNG, ignore = true)
    public abstract Bauleitung toEntity(BauleitungUpdateDTO bauleitungUpdateDTO);

    @Mapping(target = Bauleitung_.BAULEITUNG, ignore = true)
    public abstract void update(Bauleitung source, @MappingTarget Bauleitung target);

}
