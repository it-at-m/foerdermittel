package de.muenchen.oss.foerdermittel.backend.stadtbezirk.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class StadtbezirkMapper {

    @Mapping(source = Stadtbezirk_.STADTBEZIRK, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Stadtbezirk_.STADTBEZIRK, target = "stadtbezirk")
    public abstract StadtbezirkResponseDTO toDTO(Stadtbezirk stadtbezirk);

    public abstract Stadtbezirk toEntity(StadtbezirkCreateDTO stadtbezirkCreateDTO);

    @Mapping(target = Stadtbezirk_.STADTBEZIRK, ignore = true)
    public abstract Stadtbezirk toEntity(StadtbezirkUpdateDTO stadtbezirkUpdateDTO);

    @Mapping(target = Stadtbezirk_.STADTBEZIRK, ignore = true)
    public abstract void update(Stadtbezirk source, @MappingTarget Stadtbezirk target);

    public abstract List<StadtbezirkFormContextDTO> toFormContext(List<Stadtbezirk> stadtbezirkList);

}
