package de.muenchen.oss.foerdermittel.backend.foerderbereich.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
public abstract class FoerderbereichMapper {

    @Mapping(source = "fb", target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = "fb", target = "fb")
    public abstract FoerderbereichResponseDTO toDTO(Foerderbereich foerderbereich);

    public abstract Foerderbereich toEntity(FoerderbereichCreateDTO foerderbereichCreateDTO);

    @Mapping(target = "fb", ignore = true)
    public abstract Foerderbereich toEntity(FoerderbereichUpdateDTO foerderbereichUpdateDTO);

    @Mapping(target = "fb", ignore = true)
    public abstract void update(Foerderbereich source, @MappingTarget Foerderbereich target);

    public abstract List<FoerderbereichFormContextDTO> toFormContext(List<Foerderbereich> foerderbereichList);

}
