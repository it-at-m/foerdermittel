package de.muenchen.oss.foerdermittel.backend.bauprogramm.dto;

import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm_;
import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class BauprogrammMapper {

    @Mapping(source = Bauprogramm_.BAUPROGRAMM, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Bauprogramm_.BAUPROGRAMM, target = "bauprogramm")
    public abstract BauprogrammResponseDTO toDTO(Bauprogramm bauprogramm);

    public abstract Bauprogramm toEntity(BauprogrammCreateDTO bauprogrammCreateDTO);

    @Mapping(target = Bauprogramm_.BAUPROGRAMM, ignore = true)
    public abstract Bauprogramm toEntity(BauprogrammUpdateDTO bauprogrammUpdateDTO);

    @Mapping(target = Bauprogramm_.BAUPROGRAMM, ignore = true)
    public abstract void update(Bauprogramm source, @MappingTarget Bauprogramm target);

    public abstract List<BauprogrammFormContextDTO> toFormContext(List<Bauprogramm> bauprogrammList);

}
