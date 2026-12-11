package de.muenchen.oss.foerdermittel.backend.referat.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.referat.Referat;
import de.muenchen.oss.foerdermittel.backend.referat.Referat_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class ReferatMapper {

    @Mapping(source = Referat_.REFNR, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Referat_.REFNR, target = "refnr")
    public abstract ReferatResponseDTO toDTO(Referat referat);

    public abstract Referat toEntity(ReferatCreateDTO referatCreateDTO);

    @Mapping(target = Referat_.REFNR, ignore = true)
    public abstract Referat toEntity(ReferatUpdateDTO referatUpdateDTO);

    @Mapping(target = Referat_.REFNR, ignore = true)
    public abstract void update(Referat source, @MappingTarget Referat target);

    public abstract List<ReferatFormContextDTO> toFormContext(List<Referat> referatList);

}
