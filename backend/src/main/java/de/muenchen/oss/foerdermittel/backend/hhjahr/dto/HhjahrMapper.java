
package de.muenchen.oss.foerdermittel.backend.hhjahr.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.hhjahr.Hhjahr;
import de.muenchen.oss.foerdermittel.backend.hhjahr.Hhjahr_;
import de.muenchen.oss.foerdermittel.backend.hhplan.dto.HhplanMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = { NumberMapper.class, HhplanMapper.class })
public abstract class HhjahrMapper {

    @Mapping(source = Hhjahr_.HHJAHR, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Hhjahr_.HHPLANLISTEN, target = "assignedProProjnr")
    public abstract HhjahrResponseDTO toDTO(Hhjahr hhjahr);

}
