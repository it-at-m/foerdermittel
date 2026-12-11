package de.muenchen.oss.foerdermittel.backend.traeger.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.traeger.Traeger;
import de.muenchen.oss.foerdermittel.backend.traeger.Traeger_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class TraegerMapper {

    @Mapping(source = Traeger_.KURZFORM, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Traeger_.KURZFORM, target = "kurzform")
    public abstract TraegerResponseDTO toDTO(Traeger traeger);

    public abstract Traeger toEntity(TraegerCreateDTO traegerCreateDTO);

    @Mapping(target = Traeger_.KURZFORM, ignore = true)
    public abstract Traeger toEntity(TraegerUpdateDTO traegerUpdateDTO);

    @Mapping(target = Traeger_.KURZFORM, ignore = true)
    public abstract void update(Traeger source, @MappingTarget Traeger target);

    public abstract List<TraegerFormContextDTO> toFormContext(List<Traeger> traegerList);

}
