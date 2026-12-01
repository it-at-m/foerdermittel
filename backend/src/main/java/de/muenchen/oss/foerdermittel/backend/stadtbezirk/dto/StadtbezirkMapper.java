package de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class StadtbezirkMapper {

    @Mapping(source = "stadtbezirk", target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = "stadtbezirk", target = "stadtbezirk")
    public abstract StadtbezirkResponseDTO toDTO(Stadtbezirk stadtbezirk);

    @Mapping(target = "stadtbezirkslisten", ignore = true)
    public abstract Stadtbezirk toEntity(StadtbezirkCreateDTO stadtbezirkCreateDTO);

    @Mapping(target = "stadtbezirk", ignore = true)
    @Mapping(target = "stadtbezirkslisten", ignore = true)
    public abstract Stadtbezirk toEntity(StadtbezirkUpdateDTO stadtbezirkUpdateDTO);

    @Mapping(target = "stadtbezirk", ignore = true)
    @Mapping(target = "stadtbezirkslisten", ignore = true)
    public abstract void update(Stadtbezirk source, @MappingTarget Stadtbezirk target);

    public abstract List<StadtbezirkFormContextDTO> toFormContext(List<Stadtbezirk> stadtbezirkList);

}
