package de.muenchen.oss.foerdermittel.backend.bauprogramm.dto;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class BauprogrammMapper {

    @Mapping(source = "bauprogramm", target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = "bauprogramm", target = "bauprogramm")
    public abstract BauprogrammResponseDTO toDTO(Bauprogramm bauprogramm);

    public abstract Bauprogramm toEntity(BauprogrammCreateDTO bauprogrammCreateDTO);

    @Mapping(target = "bauprogramm", ignore = true)
    public abstract Bauprogramm toEntity(BauprogrammUpdateDTO bauprogrammUpdateDTO);

    @Mapping(target = "bauprogramm", ignore = true)
    public abstract void update(Bauprogramm source, @MappingTarget Bauprogramm target);

    public abstract List<BauprogrammFormContextDTO> toFormContext(List<Bauprogramm> bauprogrammList);

}
