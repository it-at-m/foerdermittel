
package de.muenchen.oss.foerdermittel.backend.hhjahr.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.hhjahr.Hhjahr;
import de.muenchen.oss.foerdermittel.backend.hhplan.dto.HhplanMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        uses = {
                NumberMapper.class,
                HhplanMapper.class
        }
)
public abstract class HhjahrMapper {

    @Mapping(source = "hhjahr", target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = "hhjahr", target = "hhjahr")
    @Mapping(source = "hhplanlisten", target = "assignedProProjnr")
    public abstract HhjahrResponseDTO toDTO(Hhjahr hhjahr);

}
