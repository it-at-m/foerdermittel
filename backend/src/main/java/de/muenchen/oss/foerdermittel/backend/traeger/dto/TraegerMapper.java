package de.muenchen.oss.foerdermittel.backend.traeger.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.traeger.Traeger;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class TraegerMapper {

    @Mapping(source = "kurzform", target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = "kurzform", target = "kurzform")
    public abstract TraegerResponseDTO toDTO(Traeger traeger);

    public abstract Traeger toEntity(TraegerCreateDTO traegerCreateDTO);

    @Mapping(target = "kurzform", ignore = true)
    public abstract Traeger toEntity(TraegerUpdateDTO traegerUpdateDTO);

    public abstract TraegerFormContextDTO toFormContext(Traeger traeger);

    public abstract List<TraegerFormContextDTO> toFormContext(List<Traeger> traegerList);

}
