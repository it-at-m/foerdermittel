package de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto;

import de.muenchen.oss.foerdermittel.backend.stichwortbereich.Stichwortbereich;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class StichwortbereichMapper {

    @Mapping(source = "bereich", target = "id")
    @Mapping(source = "bereich", target = "bereich")
    public abstract StichwortbereichResponseDTO toDTO(Stichwortbereich stichwortbereich);

    public abstract Stichwortbereich toEntity(StichwortbereichCreateDTO stichwortbereichCreateDTO);

    @Mapping(target = "bereich", ignore = true)
    public abstract Stichwortbereich toEntity(StichwortbereichUpdateDTO stichwortbereichUpdateDTO);

    @Mapping(target = "bereich", ignore = true)
    public abstract void update(Stichwortbereich source, @MappingTarget Stichwortbereich target);

    public abstract List<StichwortbereichFormContextDTO> toFormContext(List<Stichwortbereich> stichwortbereichList);

}
