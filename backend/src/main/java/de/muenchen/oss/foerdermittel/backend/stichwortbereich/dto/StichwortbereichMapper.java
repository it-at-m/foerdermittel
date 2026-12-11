package de.muenchen.oss.foerdermittel.backend.stichwortbereich.dto;

import de.muenchen.oss.foerdermittel.backend.stichwortbereich.Stichwortbereich;
import de.muenchen.oss.foerdermittel.backend.stichwortbereich.Stichwortbereich_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class StichwortbereichMapper {

    @Mapping(source = Stichwortbereich_.BEREICH, target = "id")
    @Mapping(source = Stichwortbereich_.BEREICH, target = "bereich")
    public abstract StichwortbereichResponseDTO toDTO(Stichwortbereich stichwortbereich);

    public abstract Stichwortbereich toEntity(StichwortbereichCreateDTO stichwortbereichCreateDTO);

    @Mapping(target = Stichwortbereich_.BEREICH, ignore = true)
    public abstract Stichwortbereich toEntity(StichwortbereichUpdateDTO stichwortbereichUpdateDTO);

    @Mapping(target = Stichwortbereich_.BEREICH, ignore = true)
    public abstract void update(Stichwortbereich source, @MappingTarget Stichwortbereich target);

    public abstract List<StichwortbereichFormContextDTO> toFormContext(List<Stichwortbereich> stichwortbereichList);

}
